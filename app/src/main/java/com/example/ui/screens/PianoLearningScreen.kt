package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.PianoAudioEngine
import com.example.audio.PianoKeySpec
import com.example.audio.PianoTimbre
import com.example.core.i18n.AppLanguage
import com.example.ui.components.MusicalStaffCanvas
import com.example.ui.theme.*

private data class ScalePreset(val name: String, val notes: String, val level: String)
private data class ChordPreset(val name: String, val midis: List<Int>, val notesText: String)
private data class PianoExercise(val title: String, val level: String, val bpm: Int, val notes: String, val focus: String)

@Composable
fun PianoLearningScreen(
    language: AppLanguage,
    activeKey: PianoKeySpec?,
    selectedTimbre: PianoTimbre,
    midiSupported: Boolean,
    connectedMidiDevices: List<String>,
    onSelectTimbre: (PianoTimbre) -> Unit,
    onPlayKey: (PianoKeySpec) -> Unit,
    onPlayChord: (List<Int>, Int) -> Unit,
    onPlaySequence: (String, Int) -> Unit,
    onRefreshMidi: () -> Unit,
    onAskAiPiano: (String) -> Unit
) {
    val isSi = language == AppLanguage.SINHALA
    val whiteKeys = remember { PianoAudioEngine.ALL_88_KEYS.filter { !it.isBlack } }
    val allKeys = remember { PianoAudioEngine.ALL_88_KEYS }
    val pianoScrollState = rememberScrollState(initial = 880) // Start centered near Middle C4

    var practiceTab by remember { mutableIntStateOf(0) }
    var quizTargetMidi by remember { mutableIntStateOf(64) } // E4
    var quizScore by remember { mutableIntStateOf(0) }
    var quizStatus by remember { mutableStateOf("") }

    val scales = remember {
        listOf(
            ScalePreset("C Major (1 Oct)", "C4 D4 E4 F4 G4 A4 B4 C5", "Grade 1"),
            ScalePreset("G Major (1 Oct)", "G4 A4 B4 C5 D5 E5 F#5 G5", "Grade 1"),
            ScalePreset("F Major (1 Oct)", "F4 G4 A4 Bb4 C5 D5 E5 F5", "Grade 2"),
            ScalePreset("D Major (1 Oct)", "D4 E4 F#4 G4 A4 B4 C#5 D5", "Grade 2"),
            ScalePreset("A Harmonic Minor", "A4 B4 C5 D5 E5 F5 G#5 A5", "Grade 3"),
            ScalePreset("E Natural Minor", "E4 F#4 G4 A4 B4 C5 D5 E5", "Grade 4")
        )
    }

    val chords = remember {
        listOf(
            ChordPreset("C Major", listOf(60, 64, 67), "C4 - E4 - G4"),
            ChordPreset("A Minor", listOf(57, 60, 64), "A3 - C4 - E4"),
            ChordPreset("F Major", listOf(65, 69, 72), "F4 - A4 - C5"),
            ChordPreset("G7 (Dom 7)", listOf(55, 59, 62, 65), "G3 - B3 - D4 - F4"),
            ChordPreset("D Minor", listOf(62, 65, 69), "D4 - F4 - A4"),
            ChordPreset("Cmaj7", listOf(60, 64, 67, 71), "C4 - E4 - G4 - B4")
        )
    }

    val exercises = remember {
        listOf(
            PianoExercise("Hanon No. 1 (Five-Finger Independence)", "Beginner", 96, "C4 E4 F4 G4 A4 G4 F4 E4 D4 F4 G4 A4 B4 A4 G4 F4", "Even finger strength"),
            PianoExercise("Grade 2 Sight-Reading Pattern (G Major)", "Beginner", 84, "G4 B4 D5 B4 C5 A4 F#4 G4", "3rds and leading-tone resolution"),
            PianoExercise("Alberti Bass Accompaniment", "Intermediate", 104, "C4 G4 E4 G4 C4 G4 E4 G4 B3 G4 D4 G4 C4", "Classical LH wrist rotation"),
            PianoExercise("Chromatic Velocity Study", "Advanced", 120, "C4 C#4 D4 D#4 E4 F4 F#4 G4 G#4 A4 A#4 B4 C5", "1-3-1-3 chromatic fingering")
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isSi) "88-Key අන්තර්ක්‍රියාකාරී පියානෝ විද්‍යාගාරය" else "88-Key Interactive Piano Lab",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (midiSupported) {
                            if (connectedMidiDevices.isEmpty()) "MIDI Ready (Connect USB/BLE keyboard)"
                            else "MIDI Connected: ${connectedMidiDevices.joinToString()}"
                        } else {
                            "Synthesized Polyphonic Audio Engine (A0–C8)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (midiSupported) {
                    IconButton(onClick = onRefreshMidi) {
                        Icon(Icons.Filled.Usb, contentDescription = "Refresh MIDI Devices")
                    }
                }
            }
        }

        // Timbre Switcher
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PianoTimbre.entries) { timbre ->
                    FilterChip(
                        selected = selectedTimbre == timbre,
                        onClick = { onSelectTimbre(timbre) },
                        label = { Text(if (isSi) timbre.labelSi else timbre.labelEn) }
                    )
                }
            }
        }

        // Live Musical Staff
        item {
            MusicalStaffCanvas(activeKey = activeKey)
        }

        // 88-Key Keyboard with Quick Octave Jumpers
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isSi) "88-Key සම්පූර්ණ යතුරුපුවරුව (A0–C8)" else "Full 88-Key Piano (A0–C8)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Swipe horizontally ↔",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Interactive Keyboard Canvas/Row
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .horizontalScroll(pianoScrollState)
                            .background(MidnightNavy, RoundedCornerShape(10.dp))
                            .padding(6.dp)
                    ) {
                        val whiteKeyWidth = 42.dp
                        Row(modifier = Modifier.fillMaxHeight()) {
                            whiteKeys.forEach { key ->
                                val isActive = activeKey?.midiNumber == key.midiNumber
                                Box(
                                    modifier = Modifier
                                        .width(whiteKeyWidth)
                                        .fillMaxHeight()
                                        .padding(horizontal = 1.dp)
                                        .clip(RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                                        .background(if (isActive) SoftGoldContainer else CrispWhite)
                                        .border(
                                            1.dp,
                                            if (isActive) ConcertGold else HairlineBorder,
                                            RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp)
                                        )
                                        .testTag("piano_key_${key.fullName}")
                                        .clickable {
                                            onPlayKey(key)
                                            if (practiceTab == 0) {
                                                if (key.midiNumber == quizTargetMidi) {
                                                    quizScore++
                                                    quizStatus = "Correct! ${key.fullName}"
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    Text(
                                        text = if (key.noteName == "C" || isActive) key.fullName else key.noteName,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (key.noteName == "C") FontWeight.Bold else FontWeight.Normal,
                                        color = if (key.noteName == "C") MidnightNavy else SlateMuted,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                }
                            }
                        }

                        // Overlay Black Keys positioned accurately above white key boundaries
                        var whiteIndex = 0
                        allKeys.forEach { key ->
                            if (!key.isBlack) {
                                whiteIndex++
                            } else {
                                val xOffset = whiteKeyWidth * whiteIndex - 14.dp
                                val isActive = activeKey?.midiNumber == key.midiNumber
                                Box(
                                    modifier = Modifier
                                        .offset(x = xOffset)
                                        .width(28.dp)
                                        .height(102.dp)
                                        .clip(RoundedCornerShape(bottomStart = 5.dp, bottomEnd = 5.dp))
                                        .background(if (isActive) ConcertGold else ObsidianInk)
                                        .border(1.dp, Color.Black, RoundedCornerShape(bottomStart = 5.dp, bottomEnd = 5.dp))
                                        .clickable { onPlayKey(key) },
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    if (isActive) {
                                        Text(
                                            text = key.noteName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MidnightNavy,
                                            modifier = Modifier.padding(bottom = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Practice Tabs: Note Quiz | Scales | Chords | Sight-Reading & Exercises
        item {
            val modeTabs = listOf(
                if (isSi) "ස්වර හඳුනාගැනීම" else "Note Quiz",
                if (isSi) "Scales" else "Scales",
                if (isSi) "Chords" else "Chords",
                if (isSi) "ව්‍යායාම" else "Sight-Reading"
            )
            ScrollableTabRow(selectedTabIndex = practiceTab, edgePadding = 0.dp) {
                modeTabs.forEachIndexed { idx, label ->
                    Tab(selected = practiceTab == idx, onClick = { practiceTab = idx }, text = { Text(label) })
                }
            }
        }

        when (practiceTab) {
            0 -> item {
                val targetKey = PianoAudioEngine.keyForMidi(quizTargetMidi)
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isSi) "සජීවී ස්වර හඳුනාගැනීමේ පරීක්ෂණය" else "Musical Note Identification Challenge",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Play note: ${targetKey?.fullName ?: "E4"} on the 88-key piano above! Score: $quizScore",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (quizStatus.isNotBlank()) {
                            Text(quizStatus, style = MaterialTheme.typography.labelMedium, color = EmeraldPass)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                targetKey?.let(onPlayKey)
                            }) {
                                Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Hear Reference")
                            }
                            OutlinedButton(onClick = {
                                val candidates = listOf(60, 62, 64, 65, 67, 69, 71, 72)
                                quizTargetMidi = candidates.random()
                                quizStatus = ""
                                PianoAudioEngine.keyForMidi(quizTargetMidi)?.let(onPlayKey)
                            }) {
                                Text("Next Note")
                            }
                        }
                    }
                }
            }

            1 -> items(scales) { scale ->
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${scale.name} (${scale.level})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(scale.notes, style = MaterialTheme.typography.bodySmall, fontFamily = JetBrainsMonoFontFamily)
                        }
                        Button(onClick = { onPlaySequence(scale.notes, 96) }) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Play")
                        }
                    }
                }
            }

            2 -> items(chords) { chord ->
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(chord.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(chord.notesText, style = MaterialTheme.typography.bodySmall, fontFamily = JetBrainsMonoFontFamily)
                        }
                        Button(onClick = { onPlayChord(chord.midis, chord.midis.first()) }) {
                            Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Strum")
                        }
                    }
                }
            }

            3 -> items(exercises) { ex ->
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(ex.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            AssistChip(onClick = {}, label = { Text("${ex.level} • ${ex.bpm} BPM") })
                        }
                        Text("Focus: ${ex.focus}", style = MaterialTheme.typography.bodySmall)
                        Text(ex.notes, style = MaterialTheme.typography.labelSmall, fontFamily = JetBrainsMonoFontFamily)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onPlaySequence(ex.notes, ex.bpm) }) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Play Exercise")
                            }
                            OutlinedButton(onClick = { onAskAiPiano("How do I practice ${ex.title}?") }) {
                                Text("Ask ROBO AI")
                            }
                        }
                    }
                }
            }
        }
    }
}
