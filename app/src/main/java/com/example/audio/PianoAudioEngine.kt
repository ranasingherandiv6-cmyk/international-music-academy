package com.example.audio

import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.midi.MidiDeviceInfo
import android.media.midi.MidiManager
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

enum class PianoTimbre(val labelEn: String, val labelSi: String) {
    ACOUSTIC_GRAND("Acoustic Grand Piano", "ඇකූස්ටික් ග්‍රෑන්ඩ් පියානෝ"),
    DIGITAL_KEYBOARD("Digital Concert Keys", "ඩිජිටල් කීබෝඩ්"),
    WARM_EP("Warm Electric Piano", "ඉලෙක්ට්‍රික් පියානෝ")
}

data class PianoKeySpec(
    val midiNumber: Int,
    val noteName: String,
    val octave: Int,
    val isBlack: Boolean,
    val staffStepFromC4: Int // diatonic step offset from Middle C (0 = C4, 1 = D4, -1 = B3)
) {
    val fullName: String get() = "$noteName$octave"
}

class PianoAudioEngine(context: Context) {
    private val scope = CoroutineScope(Dispatchers.Default)
    private val sampleRate = 22050
    private var sequenceJob: Job? = null

    private val _connectedMidiDevices = MutableStateFlow<List<String>>(emptyList())
    val connectedMidiDevices: StateFlow<List<String>> = _connectedMidiDevices.asStateFlow()

    val midiSupported: Boolean =
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_MIDI)

    init {
        refreshMidiDevices(context)
    }

    fun refreshMidiDevices(context: Context) {
        if (!midiSupported) return
        val midiManager = context.getSystemService(Context.MIDI_SERVICE) as? MidiManager ?: return
        val names = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            midiManager.getDevicesForTransport(MidiManager.TRANSPORT_MIDI_BYTE_STREAM)
                .map { info ->
                    info.properties.getString(MidiDeviceInfo.PROPERTY_NAME) ?: "MIDI Keyboard"
                }
        } else {
            @Suppress("DEPRECATION")
            midiManager.devices.map { info ->
                info.properties.getString(MidiDeviceInfo.PROPERTY_NAME) ?: "MIDI Keyboard"
            }
        }
        _connectedMidiDevices.value = names
    }

    fun playNote(
        midiNumber: Int,
        timbre: PianoTimbre = PianoTimbre.ACOUSTIC_GRAND,
        durationMs: Int = 650
    ) {
        scope.launch {
            playToneBlocking(midiToFrequency(midiNumber), timbre, durationMs)
        }
    }

    fun playChord(
        midiNumbers: List<Int>,
        timbre: PianoTimbre = PianoTimbre.ACOUSTIC_GRAND,
        durationMs: Int = 900
    ) {
        scope.launch {
            val freqs = midiNumbers.map { midiToFrequency(it) }
            playChordBlocking(freqs, timbre, durationMs)
        }
    }

    fun playNoteSequence(
        notesText: String,
        tempoBpm: Int = 100,
        timbre: PianoTimbre = PianoTimbre.ACOUSTIC_GRAND,
        onActiveNoteChanged: (Int?) -> Unit = {}
    ) {
        sequenceJob?.cancel()
        val midis = parseNotesToMidi(notesText)
        if (midis.isEmpty()) return
        val beatMs = (60_000L / tempoBpm.coerceIn(40, 200)).coerceAtLeast(220L)
        sequenceJob = scope.launch {
            for (midi in midis) {
                onActiveNoteChanged(midi)
                playNote(midi, timbre, (beatMs * 0.95).toInt().coerceIn(240, 900))
                delay(beatMs)
            }
            onActiveNoteChanged(null)
        }
    }

    fun stopSequence() {
        sequenceJob?.cancel()
        sequenceJob = null
    }

    private fun playToneBlocking(freq: Double, timbre: PianoTimbre, durationMs: Int) {
        playChordBlocking(listOf(freq), timbre, durationMs)
    }

    private fun playChordBlocking(freqs: List<Double>, timbre: PianoTimbre, durationMs: Int) {
        if (freqs.isEmpty()) return
        val numSamples = (sampleRate * durationMs / 1000.0).toInt().coerceAtLeast(1024)
        val buffer = ShortArray(numSamples)
        val voiceCount = freqs.size.toDouble()

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val attack = (t / 0.012).coerceIn(0.0, 1.0)
            val decayRate = when (timbre) {
                PianoTimbre.ACOUSTIC_GRAND -> 4.2
                PianoTimbre.DIGITAL_KEYBOARD -> 2.8
                PianoTimbre.WARM_EP -> 3.4
            }
            val env = attack * exp(-decayRate * t)
            var sampleSum = 0.0
            for (f in freqs) {
                val omega = 2.0 * PI * f * t
                val wave = when (timbre) {
                    PianoTimbre.ACOUSTIC_GRAND ->
                        0.68 * sin(omega) + 0.22 * sin(2.0 * omega) + 0.08 * sin(3.0 * omega) + 0.02 * sin(4.0 * omega)
                    PianoTimbre.DIGITAL_KEYBOARD ->
                        0.75 * sin(omega) + 0.25 * sin(2.0 * omega)
                    PianoTimbre.WARM_EP ->
                        0.84 * sin(omega) + 0.12 * sin(2.0 * omega) + 0.04 * sin(3.0 * omega)
                }
                sampleSum += wave
            }
            val normalized = (sampleSum / voiceCount) * env * 0.55
            buffer[i] = (normalized.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }

        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(numSamples * 2)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(durationMs.toLong())
        } catch (_: Throwable) {
            // Audio device unavailable in headless test environments
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
        }
    }

    companion object {
        private val NOTE_NAMES = arrayOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
        private val DIATONIC_STEP_IN_OCTAVE = intArrayOf(0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6)
        private val IS_BLACK = booleanArrayOf(false, true, false, true, false, false, true, false, true, false, true, false)

        // Full 88-key Piano: MIDI 21 (A0) to MIDI 108 (C8)
        val ALL_88_KEYS: List<PianoKeySpec> = (21..108).map { midi ->
            val pitchClass = midi % 12
            val octave = (midi / 12) - 1
            val staffStep = (octave - 4) * 7 + DIATONIC_STEP_IN_OCTAVE[pitchClass]
            PianoKeySpec(
                midiNumber = midi,
                noteName = NOTE_NAMES[pitchClass],
                octave = octave,
                isBlack = IS_BLACK[pitchClass],
                staffStepFromC4 = staffStep
            )
        }

        fun midiToFrequency(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

        fun keyForMidi(midi: Int): PianoKeySpec? = ALL_88_KEYS.firstOrNull { it.midiNumber == midi }

        fun parseNotesToMidi(text: String): List<Int> {
            val regex = Regex("([A-Ga-g])([#b]?)([0-8])")
            return regex.findAll(text).mapNotNull { match ->
                val letter = match.groupValues[1].uppercase()
                val accidental = match.groupValues[2]
                val octave = match.groupValues[3].toIntOrNull() ?: 4
                val base = when (letter) {
                    "C" -> 0; "D" -> 2; "E" -> 4; "F" -> 5; "G" -> 7; "A" -> 9; "B" -> 11
                    else -> return@mapNotNull null
                }
                val offset = when (accidental) {
                    "#" -> 1; "b" -> -1; else -> 0
                }
                val midi = (octave + 1) * 12 + base + offset
                midi.takeIf { it in 21..108 }
            }.toList()
        }
    }
}
