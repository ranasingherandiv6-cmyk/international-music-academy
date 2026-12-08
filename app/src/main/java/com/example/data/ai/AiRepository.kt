package com.example.data.ai

import com.example.core.i18n.AppLanguage
import kotlinx.coroutines.delay

data class AiTutorResponse(
    val replyText: String,
    val suggestedPracticeDrill: String,
    val isSampleNoticeRequired: Boolean = true
)

data class AiPracticalAssessment(
    val notesAccuracy: Int,
    val rhythm: Int,
    val timing: Int,
    val technique: Int,
    val expression: Int,
    val feedbackEn: String,
    val feedbackSi: String,
    val mistakesDetected: String,
    val isSampleNoticeRequired: Boolean = true
)

interface AiRepository {
    suspend fun askRoboMusicAi(
        question: String,
        language: AppLanguage,
        studentGrade: Int,
        instrument: String,
        personaInstruction: String
    ): AiTutorResponse

    suspend fun evaluatePracticalPerformance(
        boardName: String,
        grade: Int,
        pieceTitle: String,
        videoLabel: String,
        language: AppLanguage
    ): AiPracticalAssessment
}

/**
 * Placeholder AI Repository used when Firebase setup was declined.
 * Clearly labels every output as a local sample response and prompts the user
 * that Firebase AI Logic is required for live Gemini tutoring & multimodal analysis.
 */
class SamplePlaceholderAiRepository : AiRepository {

    override suspend fun askRoboMusicAi(
        question: String,
        language: AppLanguage,
        studentGrade: Int,
        instrument: String,
        personaInstruction: String
    ): AiTutorResponse {
        delay(350)
        val q = question.lowercase()
        val isSi = language == AppLanguage.SINHALA

        val topicReply = when {
            "scale" in q || "ස්කේල්" in q || "major" in q || "minor" in q -> {
                if (isSi) {
                    "[නියැදි AI ප්‍රතිචාරය — Firebase අවශ්‍යයි]\n\n" +
                        "Grade $studentGrade ($instrument) සඳහා Scales පුහුණුව:\n" +
                        "• Major Scale සූත්‍රය: T - T - S - T - T - T - S.\n" +
                        "• දකුණු අත ඇඟිලි රටාව (C, G, D, A, E Major): 1-2-3-1-2-3-4-5.\n" +
                        "• Metronome එක 72 BPM සිට ආරම්භ කර සෑම ස්වරයක්ම සමාන බරකින් වාදනය කරන්න."
                } else {
                    "[Sample AI Response — Firebase Required]\n\n" +
                        "Scale Guide for Grade $studentGrade ($instrument):\n" +
                        "• Major Scale Pattern: Whole – Whole – Half – Whole – Whole – Whole – Half.\n" +
                        "• Standard RH Fingering (C, G, D, A, E Major): 1-2-3 (thumb tuck) 1-2-3-4-5.\n" +
                        "• Start hands separately at 72 BPM, keeping wrists relaxed and finger tips curved."
                }
            }
            "chord" in q || "triad" in q || "කෝඩ්" in q || "guitar" in q || "ගිටාර්" in q -> {
                if (isSi) {
                    "[නියැදි AI ප්‍රතිචාරය — Firebase අවශ්‍යයි]\n\n" +
                        "Chords සහ Triads පැහැදිලි කිරීම:\n" +
                        "• Major Triad = Root + Major 3rd (4 semitones) + Perfect 5th (7 semitones).\n" +
                        "• Minor Triad = Root + Minor 3rd (3 semitones) + Perfect 5th.\n" +
                        "• උදාහරණ: C Major (C–E–G), A Minor (A–C–E), G7 (G–B–D–F)."
                } else {
                    "[Sample AI Response — Firebase Required]\n\n" +
                        "Chord & Harmony Coach (Grade $studentGrade):\n" +
                        "• Major Triad: Root + 4 semitones + 3 semitones (e.g., C–E–G).\n" +
                        "• Minor Triad: Root + 3 semitones + 4 semitones (e.g., A–C–E).\n" +
                        "• Practice I–IV–V–I cadences across C, G, and F Major in the Piano Lab."
                }
            }
            "abrsm" in q || "trinity" in q || "rsl" in q || "exam" in q || "විභාග" in q -> {
                if (isSi) {
                    "[නියැදි AI ප්‍රතිචාරය — Firebase අවශ්‍යයි]\n\n" +
                        "Grade $studentGrade ජාත්‍යන්තර විභාග සූදානම (ABRSM / Trinity / RSL):\n" +
                        "1. List A, B, C කෘති 3 සඳහා metronome පාලනය තහවුරු කරන්න.\n" +
                        "2. Sight-Reading සඳහා Key signature, Time signature සහ අවම/උපරිම ස්වර පළමුව බලන්න.\n" +
                        "3. ප්‍රායෝගික වීඩියෝව Exam Studio හරහා යොමු කර ගුරු/පරීක්ෂක අනුමැතිය ලබා ගන්න."
                } else {
                    "[Sample AI Response — Firebase Required]\n\n" +
                        "Grade $studentGrade Exam Readiness Checklist (ABRSM / Trinity / RSL):\n" +
                        "1. Polish Lists A, B, and C with clear dynamic contrast (p, mp, mf, f).\n" +
                        "2. Sight-Reading Drill: scan key signature, time signature, and starting hand position for 30s.\n" +
                        "3. Upload your take in Exam Studio for AI pre-check and Teacher/Examiner official review."
                }
            }
            "sing" in q || "voice" in q || "ear" in q || "ගායන" in q || "සිංදු" in q || "song" in q -> {
                if (isSi) {
                    "[නියැදි AI ප්‍රතිචාරය — Firebase අවශ්‍යයි]\n\n" +
                        "ගායන හා ශ්‍රවණ පුහුණු උපදෙස් (Grade $studentGrade):\n" +
                        "• ප්‍රාචීර ශ්වාස පාලනය (Diaphragmatic breathing) සමඟ 'Mah-Meh-Mee-Moh-Moo' ව්‍යායාමය කරන්න.\n" +
                        "• World Songs පුස්තකාලයේ ඇති 'දන්නෝ බුදුන්ගේ' හෝ 'Ode to Joy' Piano Demo අසමින් ගායනා කරන්න."
                } else {
                    "[Sample AI Response — Firebase Required]\n\n" +
                        "Vocal & Ear Training Coaching (Grade $studentGrade):\n" +
                        "• Warm up with 5-note legato lip trills and diaphragmatic breath support.\n" +
                        "• Ear Training: sing Major 3rds ('Oh When the Saints') and Perfect 5ths ('Twinkle Twinkle') against Piano Lab."
                }
            }
            else -> {
                if (isSi) {
                    "[නියැදි AI ප්‍රතිචාරය — Firebase අවශ්‍යයි]\n\n" +
                        "ආයුබෝවන්! මම ROBO MUSIC AI (Grade $studentGrade • $instrument).\n" +
                        "ඔබ ඇසූ \"$question\" සඳහා පුහුණු මාර්ගෝපදේශය:\n" +
                        "• පියානෝ විද්‍යාගාරයේ (Piano Lab) Musical Staff සහ 88-key යතුරුපුවරුව භාවිතයෙන් ස්වර හඳුනාගන්න.\n" +
                        "• Digital Music Books වෙතින් ඔබේ ශ්‍රේණියේ න්‍යාය පාඩම් කියවන්න."
                } else {
                    "[Sample AI Response — Firebase Required]\n\n" +
                        "Hello! I'm ROBO MUSIC AI tuned to Grade $studentGrade ($instrument).\n" +
                        "Guidance for \"$question\":\n" +
                        "• Break tricky measures into 2-bar hands-separate loops at 70% tempo.\n" +
                        "• Use the 88-Key Piano Lab & Staff Display to verify pitch accuracy and chord voicings."
                }
            }
        }

        val drill = if (isSi) {
            "පුහුණු අභ්‍යාසය: C Major & G Major 2-octave scales 80 BPM වේගයෙන් වාදනය කරන්න."
        } else {
            "Suggested Drill: Play C Major & G Major 2-octave scales hands together at 80 BPM."
        }

        return AiTutorResponse(
            replyText = topicReply,
            suggestedPracticeDrill = drill,
            isSampleNoticeRequired = true
        )
    }

    override suspend fun evaluatePracticalPerformance(
        boardName: String,
        grade: Int,
        pieceTitle: String,
        videoLabel: String,
        language: AppLanguage
    ): AiPracticalAssessment {
        delay(600)
        // Deterministic sample rubric scores (20 marks each = 100 total)
        val seed = (pieceTitle.length + grade * 3 + boardName.length) % 4
        val notes = (16 + seed).coerceIn(12, 19)
        val rhythm = (15 + (seed + 1) % 4).coerceIn(12, 19)
        val timing = (16 + (seed + 2) % 3).coerceIn(12, 19)
        val technique = (15 + seed).coerceIn(12, 19)
        val expression = (14 + (seed + 1) % 4).coerceIn(12, 19)

        return AiPracticalAssessment(
            notesAccuracy = notes,
            rhythm = rhythm,
            timing = timing,
            technique = technique,
            expression = expression,
            feedbackEn = "[Sample AI Preliminary Marking — Firebase Required]\n" +
                "Piece: $pieceTitle ($boardName Grade $grade | Video: $videoLabel).\n" +
                "Preliminary observations: Good melodic shape and finger independence. Focus on steady pulse across cadence transitions and softer left-hand balance. Awaiting Teacher & Examiner approval for official Academy marks.",
            feedbackSi = "[නියැදි AI මූලික ඇගයීම — Firebase අවශ්‍යයි]\n" +
                "කෘතිය: $pieceTitle ($boardName $grade ශ්‍රේණිය).\n" +
                "මූලික නිරීක්ෂණ: ස්වර පැහැදිලි බව හොඳයි. තාල ස්ථාවරත්වය සහ වම් අතේ හඬ පාලනය වැඩි දියුණු කරන්න. නිල ඇකඩමි ලකුණු සඳහා ගුරු හා පරීක්ෂක අනුමැතිය අවශ්‍ය වේ.",
            mistakesDetected = "Sample Diagnostics: Beat 3 hesitation in bar 6; slight dynamics drop in phrase 2; pedaling blur at final cadence.",
            isSampleNoticeRequired = true
        )
    }
}
