package com.example.core.i18n

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    SINHALA("si", "සිංහල")
}

data class LocalizedText(
    val en: String,
    val si: String
) {
    fun get(lang: AppLanguage): String = if (lang == AppLanguage.SINHALA) si else en
}

object AcademyStrings {
    val academyTitle = LocalizedText(
        en = "International Music Academy",
        si = "ජාත්‍යන්තර සංගීත ඇකඩමිය"
    )
    val roboAiTitle = LocalizedText(
        en = "ROBO MUSIC AI",
        si = "රොබෝ මියුසික් AI"
    )
    val navHome = LocalizedText("Home", "මුල් පිටුව")
    val navLearn = LocalizedText("Academy", "ඇකඩමිය")
    val navPiano = LocalizedText("Piano Lab", "පියානෝ")
    val navExams = LocalizedText("Exams", "විභාග")
    val navLibrary = LocalizedText("Library", "පුස්තකාලය")
    val navPortal = LocalizedText("Portal", "පිවිසුම")

    val welcomeHeadline = LocalizedText(
        en = "Master Western Music, Piano & International Grades 1–8",
        si = "බටහිර සංගීතය, පියානෝ සහ ජාත්‍යන්තර 1–8 ශ්‍රේණි ප්‍රගුණ කරන්න"
    )
    val welcomeSub = LocalizedText(
        en = "ABRSM, Trinity College London, RSL Awards & Custom Academy Pathways — Bilingual Sinhala & English.",
        si = "ABRSM, Trinity College London, RSL Awards සහ ඇකඩමි විභාග සඳහා සිංහල හා ඉංග්‍රීසි මාධ්‍යයෙන්."
    )
    val aiNoticeBanner = LocalizedText(
        en = "AI Features Notice: Firebase was declined during setup, so ROBO MUSIC AI and AI Practical Marking currently return clearly labeled local sample responses. Connect Firebase AI Logic anytime to activate live Gemini responses.",
        si = "AI දැනුම්දීම: Firebase සැකසුම ප්‍රතික්ෂේප කළ බැවින් ROBO MUSIC AI සහ AI ප්‍රායෝගික ලකුණු දැනට නියැදි ප්‍රතිචාර ලබා දෙයි. සජීවී Gemini සේවාව සඳහා Firebase AI Logic සක්‍රීය කරන්න."
    )
    val aiPrelimDisclaimer = LocalizedText(
        en = "AI marks are preliminary academy practice assessments only — NOT official ABRSM, Trinity, or RSL examination results. Teacher & Examiner approval is required for official Academy certificates.",
        si = "AI ලකුණු මූලික ඇකඩමි ඇගයීමක් පමණි. නිල ඇකඩමි සහතික සඳහා ගුරු හා පරීක්ෂක අනුමැතිය අනිවාර්ය වේ."
    )
    val rubricNotes = LocalizedText("Notes Accuracy", "ස්වර නිරවද්‍යතාව")
    val rubricRhythm = LocalizedText("Rhythm", "තාලය (Rhythm)")
    val rubricTiming = LocalizedText("Timing", "කාල නියමය (Timing)")
    val rubricTechnique = LocalizedText("Technique", "ශිල්පීය ක්‍රමය")
    val rubricExpression = LocalizedText("Expression", "භාව ප්‍රකාශනය")
    val totalOutOf100 = LocalizedText("Total Score / 100", "මුළු ලකුණු / 100")

    val signInTitle = LocalizedText("Academy Account & Role Portal", "ඇකඩමි ගිණුම සහ භූමිකාව")
    val registerNew = LocalizedText("Create Academy Account", "නව ගිණුමක් සාදන්න")
    val signIn = LocalizedText("Sign In", "පිවිසෙන්න")
    val signOut = LocalizedText("Sign Out", "පිටවන්න")

    val askRoboPlaceholder = LocalizedText(
        en = "Ask ROBO MUSIC AI about scales, ABRSM Grade 5, Sinhala songs, chords...",
        si = "ROBO MUSIC AI ගෙන් Scales, ABRSM 5 ශ්‍රේණිය, ගීත හෝ Chords ගැන අසන්න..."
    )
    val exportPdfSuccess = LocalizedText(
        en = "PDF saved and ready to print or share",
        si = "PDF ගොනුව සුරකින ලදී — මුද්‍රණය හෝ බෙදා ගැනීම සඳහා සූදානම්"
    )
    val adFreeBadge = LocalizedText(
        en = "100% Ad-Free Conservatory Environment",
        si = "100% දැන්වීම් වලින් තොර අධ්‍යාපන පරිසරය"
    )
}
