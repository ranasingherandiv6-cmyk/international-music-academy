package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.security.MessageDigest

class AcademyTypeConverters {
    @TypeConverter
    fun fromUserRole(role: UserRole): String = role.name

    @TypeConverter
    fun toUserRole(value: String): UserRole =
        UserRole.entries.firstOrNull { it.name == value } ?: UserRole.STUDENT
}

@Database(
    entities = [
        UserAccountEntity::class,
        CourseEntity::class,
        EnrollmentEntity::class,
        ExamBoardEntity::class,
        ExamRegistrationEntity::class,
        PracticalSubmissionEntity::class,
        ZoomSessionEntity::class,
        SongEntity::class,
        MusicBookEntity::class,
        AcademyMessageEntity::class,
        AcademySettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(AcademyTypeConverters::class)
abstract class AcademyDatabase : RoomDatabase() {
    abstract fun userAccountDao(): UserAccountDao
    abstract fun courseDao(): CourseDao
    abstract fun examBoardDao(): ExamBoardDao
    abstract fun examRegistrationDao(): ExamRegistrationDao
    abstract fun practicalSubmissionDao(): PracticalSubmissionDao
    abstract fun zoomSessionDao(): ZoomSessionDao
    abstract fun songDao(): SongDao
    abstract fun musicBookDao(): MusicBookDao
    abstract fun academyMessageDao(): AcademyMessageDao
    abstract fun academySettingsDao(): AcademySettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AcademyDatabase? = null

        fun hashPassword(raw: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
            val bytes = digest.digest(("academy_salt_2026:$raw").toByteArray())
            return bytes.joinToString("") { "%02x".format(it) }
        }

        fun getInstance(context: Context): AcademyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AcademyDatabase::class.java,
                    "international_music_academy.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.let { seedInitialData(it) }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun seedInitialData(db: AcademyDatabase) {
            val userDao = db.userAccountDao()
            if (userDao.countUsers() > 0) return

            val demoPass = hashPassword("Academy@2026")
            val studentId = userDao.insertUser(
                UserAccountEntity(
                    fullName = "Kavindi Perera",
                    email = "student@academy.edu",
                    passwordHash = demoPass,
                    role = UserRole.STUDENT,
                    gradeLevel = 4,
                    instrument = "Piano",
                    qualifications = "Grade 3 Merit (ABRSM)",
                    preferredLanguage = "en"
                )
            )
            userDao.insertUser(
                UserAccountEntity(
                    fullName = "Dr. Ruwan Fernando",
                    email = "teacher@academy.edu",
                    passwordHash = demoPass,
                    role = UserRole.TEACHER,
                    gradeLevel = 8,
                    instrument = "Piano & Theory",
                    qualifications = "LRSM, DipABRSM, BMus (Hons)",
                    preferredLanguage = "en"
                )
            )
            userDao.insertUser(
                UserAccountEntity(
                    fullName = "Prof. Eleanor Vance",
                    email = "examiner@academy.edu",
                    passwordHash = demoPass,
                    role = UserRole.EXAMINER,
                    gradeLevel = 8,
                    instrument = "Piano & Classical",
                    qualifications = "FRSM, Senior Adjudicator",
                    preferredLanguage = "en"
                )
            )
            userDao.insertUser(
                UserAccountEntity(
                    fullName = "Nimal Perera",
                    email = "parent@academy.edu",
                    passwordHash = demoPass,
                    role = UserRole.PARENT,
                    gradeLevel = 4,
                    instrument = "Parent Guardian",
                    qualifications = "Guardian of Kavindi Perera",
                    preferredLanguage = "si"
                )
            )
            userDao.insertUser(
                UserAccountEntity(
                    fullName = "Academy Registrar",
                    email = "admin@academy.edu",
                    passwordHash = demoPass,
                    role = UserRole.ADMIN,
                    gradeLevel = 8,
                    instrument = "Administration",
                    qualifications = "International Academy Director",
                    preferredLanguage = "en"
                )
            )

            // Courses covering all 8 subjects + Beginner/Intermediate/Advanced
            val courseDao = db.courseDao()
            val c1 = courseDao.insertCourse(
                CourseEntity(
                    titleEn = "Classical Piano Foundations (Grades 1–3)",
                    titleSi = "සම්භාව්‍ය පියානෝ මූලික පාඨමාලාව (1–3 ශ්‍රේණි)",
                    category = "Piano",
                    level = "Beginner",
                    instructorName = "Dr. Ruwan Fernando",
                    syllabusBoard = "ABRSM / Trinity",
                    gradeRange = "Grade 1–3",
                    lessonsCount = 24,
                    descriptionEn = "Hand posture, grand staff reading, major/minor scales, C/G/F major pieces, and Grade 1–3 practical readiness.",
                    descriptionSi = "අත් තබාගැනීමේ නිවැරදි ක්‍රමය, ස්වර ප්‍රස්තාර කියවීම, Scales සහ 1–3 ශ්‍රේණි ප්‍රායෝගික පුහුණුව.",
                    tuitionFeeUsd = 39.0
                )
            )
            val c2 = courseDao.insertCourse(
                CourseEntity(
                    titleEn = "Concert Piano Mastery (Grades 4–8)",
                    titleSi = "උසස් පියානෝ ශිල්පය (4–8 ශ්‍රේණි)",
                    category = "Piano",
                    level = "Advanced",
                    instructorName = "Prof. Eleanor Vance",
                    syllabusBoard = "ABRSM",
                    gradeRange = "Grade 4–8",
                    lessonsCount = 36,
                    descriptionEn = "Baroque counterpoint, Classical sonatas, Romantic phrasing, pedaling, sight-reading, and Grade 8 diploma readiness.",
                    descriptionSi = "Baroque, Classical සහ Romantic පියානෝ කෘති, Pedal භාවිතය සහ 8 වන ශ්‍රේණිය දක්වා විභාග සූදානම.",
                    tuitionFeeUsd = 59.0
                )
            )
            courseDao.insertCourse(
                CourseEntity(
                    titleEn = "Electronic Keyboard & Pop Accompaniment",
                    titleSi = "ඩිජිටල් කීබෝඩ් සහ වාදන සහාය",
                    category = "Keyboard",
                    level = "Beginner",
                    instructorName = "Kasun Jayasinghe",
                    syllabusBoard = "Trinity / RSL",
                    gradeRange = "Grade 1–5",
                    lessonsCount = 20,
                    descriptionEn = "Chord inversions, auto-accompaniment rhythms, synth voicing, and modern stage performance.",
                    descriptionSi = "Chords, රිද්ම රටා සහ නවීන කීබෝඩ් වාදන ක්‍රම.",
                    tuitionFeeUsd = 34.0
                )
            )
            courseDao.insertCourse(
                CourseEntity(
                    titleEn = "Acoustic & Classical Guitar Technique",
                    titleSi = "ගිටාර් වාදන පාඨමාලාව (Acoustic & Classical)",
                    category = "Guitar",
                    level = "Intermediate",
                    instructorName = "Dinesh Silva",
                    syllabusBoard = "RSL Awards",
                    gradeRange = "Grade 1–6",
                    lessonsCount = 22,
                    descriptionEn = "Fingerstyle arpeggios, barre chords, TAB & standard notation reading, and contemporary repertoire.",
                    descriptionSi = "Fingerstyle, Barre Chords සහ ගිටාර් ස්වර ප්‍රස්තාර කියවීම.",
                    tuitionFeeUsd = 36.0
                )
            )
            val c5 = courseDao.insertCourse(
                CourseEntity(
                    titleEn = "Complete Western Music Theory (Grades 1–8)",
                    titleSi = "බටහිර සංගීත න්‍යාය (1–8 ශ්‍රේණි)",
                    category = "Music Theory",
                    level = "Intermediate",
                    instructorName = "Dr. Ruwan Fernando",
                    syllabusBoard = "ABRSM",
                    gradeRange = "Grade 1–8",
                    lessonsCount = 32,
                    descriptionEn = "Key signatures, intervals, triads, inversions, four-part harmony, cadences, and transposition.",
                    descriptionSi = "Key signatures, Intervals, Chords, Harmony සහ විභාග ආදර්ශ ප්‍රශ්න පත්‍ර.",
                    tuitionFeeUsd = 29.0
                )
            )
            courseDao.insertCourse(
                CourseEntity(
                    titleEn = "Vocal Arts & Classical Singing",
                    titleSi = "ගායන කලාව සහ හඬ පුහුණුව",
                    category = "Singing",
                    level = "Beginner",
                    instructorName = "Amaya Wickramasinghe",
                    syllabusBoard = "Trinity College London",
                    gradeRange = "Grade 1–6",
                    lessonsCount = 18,
                    descriptionEn = "Diaphragmatic breath support, pitch control, diction, vocal warm-ups, and classical/contemporary repertoire.",
                    descriptionSi = "ශ්වාස පාලනය, ස්වර නිරවද්‍යතාව සහ ගායන අභ්‍යාස.",
                    tuitionFeeUsd = 35.0
                )
            )
            courseDao.insertCourse(
                CourseEntity(
                    titleEn = "Western Classical History & Repertoire",
                    titleSi = "බටහිර සම්භාව්‍ය සංගීත ඉතිහාසය",
                    category = "Western Classical",
                    level = "Advanced",
                    instructorName = "Prof. Eleanor Vance",
                    syllabusBoard = "Academy Honors",
                    gradeRange = "Grade 5–8",
                    lessonsCount = 16,
                    descriptionEn = "From Bach and Mozart to Beethoven, Chopin, and Debussy: form analysis and score reading.",
                    descriptionSi = "බැක්, මෝසාර්ට්, බීතෝවන් සහ චොපින්ගේ සංගීත රචනා විශ්ලේෂණය.",
                    tuitionFeeUsd = 42.0
                )
            )
            courseDao.insertCourse(
                CourseEntity(
                    titleEn = "Sight-Reading & Music Notation Lab",
                    titleSi = "ස්වර ප්‍රස්තාර කියවීම (Sight-Reading)",
                    category = "Music Reading",
                    level = "Beginner",
                    instructorName = "Dr. Ruwan Fernando",
                    syllabusBoard = "ABRSM / Trinity",
                    gradeRange = "Grade 1–8",
                    lessonsCount = 20,
                    descriptionEn = "Fluent treble & bass clef recognition, rhythm clapping, ledger lines, and real-time reading drills.",
                    descriptionSi = "Treble සහ Bass Clef ක්ෂණිකව කියවීමේ සහ තාල ගැසීමේ පුහුණුව.",
                    tuitionFeeUsd = 25.0
                )
            )
            courseDao.insertCourse(
                CourseEntity(
                    titleEn = "Aural & Ear Training Studio",
                    titleSi = "ශ්‍රවණ පුහුණුව (Ear Training)",
                    category = "Ear Training",
                    level = "Intermediate",
                    instructorName = "Amaya Wickramasinghe",
                    syllabusBoard = "ABRSM / Trinity",
                    gradeRange = "Grade 1–8",
                    lessonsCount = 20,
                    descriptionEn = "Interval recognition, chord quality (major/minor/dim/aug), cadence detection, and melodic echo.",
                    descriptionSi = "Intervals, Chords සහ ස්වර හඳුනාගැනීමේ ශ්‍රවණ පුහුණුව.",
                    tuitionFeeUsd = 27.0
                )
            )

            courseDao.insertEnrollment(
                EnrollmentEntity(userId = studentId, courseId = c1, progressPercent = 65, completedLessons = 15)
            )
            courseDao.insertEnrollment(
                EnrollmentEntity(userId = studentId, courseId = c5, progressPercent = 40, completedLessons = 12)
            )

            // International Music Examination Boards
            val boardDao = db.examBoardDao()
            boardDao.insertBoard(
                ExamBoardEntity(
                    name = "ABRSM (Associated Board of the Royal Schools of Music)",
                    code = "ABRSM",
                    overviewEn = "World-leading UK music examination board assessing Grades 1–8 in Practical, Performance, and Music Theory.",
                    overviewSi = "ලොව පිළිගත් එක්සත් රාජධානි සංගීත විභාග මණ්ඩලය — ප්‍රායෝගික හා න්‍යාය 1–8 ශ්‍රේණි.",
                    gradesSummary = "Initial Grade & Grades 1–8 | Pass: 100/150, Merit: 120/150, Distinction: 130/150",
                    practicalDetails = "3 repertoire pieces (Lists A, B, C), scales & arpeggios, sight-reading, and aural tests.",
                    theoryDetails = "Grades 1–5 online theory prerequisite for Grade 6–8 practical exams; Grades 6–8 advanced harmony & composition.",
                    pastPapersInfo = "Official ABRSM Music Theory Past Papers & Practice Papers are published directly by ABRSM Publishing.",
                    modelPaperSample = "Grade 1 Model Question: Add the missing bar-lines in 3/4 time; identify key signature of G Major (F#) and D Major (F#, C#).",
                    officialUrl = "https://www.abrsm.org"
                )
            )
            boardDao.insertBoard(
                ExamBoardEntity(
                    name = "Trinity College London",
                    code = "TRINITY",
                    overviewEn = "International exam board offering flexible Classical & Jazz Piano, Rock & Pop, and Music Theory Grades 1–8.",
                    overviewSi = "සම්භාව්‍ය, ජෑස්, රොක් සහ පොප් 1–8 ශ්‍රේණි විභාග පවත්වන ජාත්‍යන්තර මණ්ඩලය.",
                    gradesSummary = "Initial & Grades 1–8 | Pass: 60/100, Merit: 75/100, Distinction: 87/100",
                    practicalDetails = "3 pieces + technical work + choice of supporting tests (sight-reading, aural, or improvisation).",
                    theoryDetails = "Written & digital theory grades covering rhythm, pitch, scales, chords, and musical analysis.",
                    pastPapersInfo = "Sample theory specimen papers and syllabus PDFs are available on Trinity College London's official portal.",
                    modelPaperSample = "Grade 3 Specimen Task: Write a 4-bar rhythmic ostinato in 6/8 compound duple time and label relative minor of Bb Major (G Minor).",
                    officialUrl = "https://www.trinitycollege.com"
                )
            )
            boardDao.insertBoard(
                ExamBoardEntity(
                    name = "RSL Awards (Rockschool)",
                    code = "RSL",
                    overviewEn = "Leading contemporary music qualifications for Piano, Keys, Acoustic/Electric Guitar, Vocals, and Music Production.",
                    overviewSi = "නවීන පියානෝ, කීබෝඩ්, ගිටාර් සහ ගායන සඳහා ජාත්‍යන්තර RSL විභාග.",
                    gradesSummary = "Debut & Grades 1–8 | Pass: 60%, Merit: 75%, Distinction: 90%",
                    practicalDetails = "3 performance pieces with backing tracks, technical exercises, quick study / sight-reading, and ear tests.",
                    theoryDetails = "Popular Music Theory Grades 1–8 covering chord symbols, harmonic functions, and contemporary notation.",
                    pastPapersInfo = "RSL sample guides and syllabus specifications are accessible through RSL Awards official resources.",
                    modelPaperSample = "RSL Grade 4 Theory Sample: Identify chord progression I–V–vi–IV in C Major (C – G – Am – F) and write a passing-tone melody.",
                    officialUrl = "https://www.rslawards.com"
                )
            )
            boardDao.insertBoard(
                ExamBoardEntity(
                    name = "London College of Music (LCM) & Victoria College",
                    code = "LCM",
                    overviewEn = "Established UK awarding organizations offering graded practical, recital, and diploma pathways.",
                    overviewSi = "ප්‍රායෝගික හා ඩිප්ලෝමා විභාග පිරිනමන එක්සත් රාජධානි විභාග මණ්ඩල.",
                    gradesSummary = "Steps & Grades 1–8 + DipLCM / ALCM / LLCM",
                    practicalDetails = "Performance repertoire, technical studies, viva voce discussion, and sight-reading.",
                    theoryDetails = "Traditional music theory grades and harmony examinations.",
                    pastPapersInfo = "Authorized syllabus handbooks and specimen tests published via LCM Examinations.",
                    modelPaperSample = "LCM Grade 2 Sample: Transpose a 4-bar melody in C Major up a major 2nd into D Major.",
                    officialUrl = "https://lcme.uwl.ac.uk"
                )
            )
            boardDao.insertBoard(
                ExamBoardEntity(
                    name = "International Music Academy Custom Examinations",
                    code = "ACADEMY",
                    overviewEn = "Our Academy's bilingual Grade 1–8 practical video, live Zoom, and theory assessments with AI pre-check + Examiner certification.",
                    overviewSi = "අප ඇකඩමියේ සිංහල/ඉංග්‍රීසි 1–8 ශ්‍රේණි වීඩියෝ, Zoom සහ න්‍යාය විභාග.",
                    gradesSummary = "Academy Grades 1–8 | Pass: 60/100, Merit: 75/100, Distinction: 88/100",
                    practicalDetails = "Evaluated across 5 rubrics (20 marks each): Notes Accuracy, Rhythm, Timing, Technique, Expression.",
                    theoryDetails = "Interactive online theory assessment in English or Sinhala with Academy Examiner review.",
                    pastPapersInfo = "Full Academy Model Papers included in our Digital Music Books & Exam Prep library.",
                    modelPaperSample = "Academy Grade 1 Model Paper: Name treble clef notes C4–G5, play C Major 1-octave scale, and clap 4/4 dotted rhythms.",
                    officialUrl = "https://academy.local/syllabus"
                )
            )

            // Sample Zoom Sessions
            val zoomDao = db.zoomSessionDao()
            zoomDao.insertSession(
                ZoomSessionEntity(
                    title = "Grade 4 ABRSM Piano Practical Workshop",
                    hostTeacherName = "Dr. Ruwan Fernando",
                    sessionType = "Live Lesson",
                    grade = 4,
                    zoomUrl = "https://zoom.us/j/94820194821",
                    meetingId = "948 2019 4821",
                    passcode = "PIANO4",
                    scheduledTime = "Sat 10:00 AM UTC+5:30",
                    recordingConsentRequired = true,
                    bookedStudentNames = "Kavindi Perera"
                )
            )
            zoomDao.insertSession(
                ZoomSessionEntity(
                    title = "Live Zoom Practical Exam Room — Studio A",
                    hostTeacherName = "Prof. Eleanor Vance",
                    sessionType = "Live Piano Practical Exam",
                    grade = 4,
                    zoomUrl = "https://zoom.us/j/88412039411",
                    meetingId = "884 1203 9411",
                    passcode = "EXAM26",
                    scheduledTime = "Sun 02:30 PM UTC+5:30",
                    recordingConsentRequired = true
                )
            )
            zoomDao.insertSession(
                ZoomSessionEntity(
                    title = "Online Theory Examination Hall (Grades 1–5)",
                    hostTeacherName = "Dr. Ruwan Fernando",
                    sessionType = "Online Theory Exam",
                    grade = 5,
                    zoomUrl = "https://zoom.us/j/77319022104",
                    meetingId = "773 1902 2104",
                    passcode = "THEORY5",
                    scheduledTime = "Wed 05:00 PM UTC+5:30",
                    recordingConsentRequired = true
                )
            )

            // World Songs Library (Public domain, traditional, and original Academy teaching arrangements)
            val songDao = db.songDao()
            songDao.insertSong(
                SongEntity(
                    title = "Ode to Joy (9th Symphony Theme)",
                    artistOrComposer = "Ludwig van Beethoven (Public Domain)",
                    category = "Classical",
                    difficulty = "Beginner",
                    keySignature = "C Major",
                    tempoBpm = 108,
                    lyrics = "Joyful, joyful, we adore Thee, God of glory, Lord of love...",
                    pianoNotes = "E4 E4 F4 G4 | G4 F4 E4 D4 | C4 C4 D4 E4 | E4 D4 D4",
                    chords = "C - G - C - G | C - F - C - G7 - C",
                    sheetNotation = "4/4 | E4 q E4 q F4 q G4 q | G4 q F4 q E4 q D4 q | C4 q C4 q D4 q E4 q | E4 q. D4 e D4 h",
                    practiceLessonTip = "Keep RH fingers 1-5 anchored on C4-G4 position; play LH root fifths (C3-G3).",
                    licenseStatus = "Public Domain"
                )
            )
            songDao.insertSong(
                SongEntity(
                    title = "Danno Budunge (දන්නෝ බුදුන්ගේ)",
                    artistOrComposer = "Traditional Sri Lankan Heritage Melody",
                    category = "Sinhala",
                    difficulty = "Beginner",
                    keySignature = "C Major",
                    tempoBpm = 84,
                    lyrics = "දන්නෝ බුදුන්ගේ ශ්‍රී ධර්මස්කන්ධා\nපේවී රකිති සොඳ සීලේ නිබන්දා...",
                    pianoNotes = "E4 G4 A4 G4 | E4 D4 C4 D4 | E4 G4 C5 B4 | A4 G4 E4",
                    chords = "C - Am - F - G | C - G7 - C",
                    sheetNotation = "4/4 | E4 q G4 q A4 q G4 q | E4 q D4 q C4 q D4 q | E4 q G4 q C5 q B4 q | A4 q G4 q E4 h",
                    practiceLessonTip = "Play legato with warm sostenuto phrasing; emphasize gentle 3-note swells in the right hand.",
                    licenseStatus = "Traditional Heritage"
                )
            )
            songDao.insertSong(
                SongEntity(
                    title = "Sanda Hiru Tharu (සඳ හිරු තරු) — Academy Teaching Etude",
                    artistOrComposer = "Academy Sinhala Piano Series",
                    category = "Sinhala",
                    difficulty = "Intermediate",
                    keySignature = "G Major",
                    tempoBpm = 92,
                    lyrics = "සඳ හිරු තරු පවතින තුරු අපි යළි හමුවෙමු\nමිහිරි ස්වරයෙන් ලොව සනසා ගීත ගයමු...",
                    pianoNotes = "D4 G4 A4 B4 | B4 A4 G4 F#4 | E4 G4 B4 D5 | C5 B4 A4 G4",
                    chords = "G - Em - C - D7 | G - D - G",
                    sheetNotation = "3/4 | D4 q G4 q A4 q | B4 h A4 q | G4 q F#4 q E4 q | D4 h.",
                    practiceLessonTip = "Remember F# in G Major! Use broken waltz chords (G3-B3-D4) in the left hand.",
                    licenseStatus = "Academy Original"
                )
            )
            songDao.insertSong(
                SongEntity(
                    title = "Minuet in G Major (BWV Anh. 114)",
                    artistOrComposer = "Christian Petzold / J.S. Bach Notebook",
                    category = "Piano",
                    difficulty = "Intermediate",
                    keySignature = "G Major",
                    tempoBpm = 112,
                    lyrics = "(Instrumental Baroque Keyboard Piece — ABRSM Grade 2/3 Classic)",
                    pianoNotes = "D5 G4 A4 B4 C5 | D5 G4 G4 | E5 C5 D5 E5 F#5 | G5 G4 G4",
                    chords = "G - C - D7 - G",
                    sheetNotation = "3/4 | D5 q G4 e A4 e B4 e C5 e | D5 q G4 q G4 q | E5 q C5 e D5 e E5 e F#5 e | G5 q G4 q G4 q",
                    practiceLessonTip = "Articulate eighth notes crisply without pedal; balance independent left-hand counterpoint.",
                    licenseStatus = "Public Domain"
                )
            )
            songDao.insertSong(
                SongEntity(
                    title = "Twinkle, Twinkle, Little Star (Mozart Variations Intro)",
                    artistOrComposer = "Traditional / W.A. Mozart (Public Domain)",
                    category = "Children",
                    difficulty = "Beginner",
                    keySignature = "C Major",
                    tempoBpm = 100,
                    lyrics = "Twinkle, twinkle, little star, how I wonder what you are!",
                    pianoNotes = "C4 C4 G4 G4 | A4 A4 G4 | F4 F4 E4 E4 | D4 D4 C4",
                    chords = "C - F - C - G7 - C",
                    sheetNotation = "4/4 | C4 q C4 q G4 q G4 q | A4 q A4 q G4 h | F4 q F4 q E4 q E4 q | D4 q D4 q C4 h",
                    practiceLessonTip = "Ideal for children's first five-finger C position and steady quarter-note pulse.",
                    licenseStatus = "Public Domain"
                )
            )
            songDao.insertSong(
                SongEntity(
                    title = "Autumn Leaves (Jazz Voicing Etude)",
                    artistOrComposer = "Academy Jazz Standards Study",
                    category = "Jazz",
                    difficulty = "Advanced",
                    keySignature = "G Major / E Minor",
                    tempoBpm = 120,
                    lyrics = "Practice chord-melody ii-V-I jazz progression in E minor / G major.",
                    pianoNotes = "E4 F#4 G4 C5 | D4 E4 F#4 B4 | C4 D4 E4 A4 | B3 C#4 D#4 G4",
                    chords = "Am7 - D7 - Gmaj7 - Cmaj7 | F#m7b5 - B7 - Em7",
                    sheetNotation = "4/4 | E4 q F#4 q G4 q C5 h. | D4 q E4 q F#4 q B4 h.",
                    practiceLessonTip = "Use shell voicings (3rd + 7th) in the left hand and swing eighth notes gently.",
                    licenseStatus = "Academy Original"
                )
            )
            songDao.insertSong(
                SongEntity(
                    title = "Sunrise Over Colombo (Modern Pop Ballad)",
                    artistOrComposer = "Academy Pop & Film Studio",
                    category = "Pop",
                    difficulty = "Intermediate",
                    keySignature = "F Major",
                    tempoBpm = 78,
                    lyrics = "Golden waves along the shore, melodies we play once more...",
                    pianoNotes = "A4 C5 D5 C5 | A4 G4 F4 G4 | A4 C5 F5 E5 | D5 C5 A4",
                    chords = "F - C/E - Dm7 - Bb | F - C - F",
                    sheetNotation = "4/4 | A4 q C5 q D5 q C5 q | A4 q G4 q F4 h",
                    practiceLessonTip = "Remember Bb in F Major; use damper pedal cleanly on every chord change.",
                    licenseStatus = "Academy Original"
                )
            )
            songDao.insertSong(
                SongEntity(
                    title = "Golden Horizon (Cinematic Film Theme)",
                    artistOrComposer = "Academy Film Scoring Unit",
                    category = "Film",
                    difficulty = "Intermediate",
                    keySignature = "D Minor",
                    tempoBpm = 88,
                    lyrics = "(Expressive Cinematic Piano & Strings Arrangement)",
                    pianoNotes = "D4 A4 G4 F4 | E4 F4 G4 A4 | D5 C5 Bb4 A4 | G4 F4 E4 D4",
                    chords = "Dm - Bb - Gm - A7 | Dm - C - Bb - A",
                    sheetNotation = "4/4 | D4 h A4 q G4 q | F4 q E4 q F4 q G4 q | A4 w",
                    practiceLessonTip = "Build dynamic crescendo from piano (p) to forte (f) on the D5 apex.",
                    licenseStatus = "Academy Original"
                )
            )
            songDao.insertSong(
                SongEntity(
                    title = "Greensleeves",
                    artistOrComposer = "16th Century English Traditional",
                    category = "Traditional",
                    difficulty = "Beginner",
                    keySignature = "A Minor",
                    tempoBpm = 90,
                    lyrics = "Alas, my love, you do me wrong, to cast me off discourteously...",
                    pianoNotes = "A4 C5 D5 E5 F5 E5 | D5 B4 G4 A4 B4 C5 | A4 A4 G#4 A4 B4 G#4 | E4",
                    chords = "Am - G - F - E7 | Am - G - Em - Am",
                    sheetNotation = "6/8 | A4 e C5 q D5 e E5 q. F5 e E5 e | D5 q B4 e G4 q. A4 e B4 e",
                    practiceLessonTip = "Feel the lilting 6/8 compound duple pulse (ONE-two-three FOUR-five-six).",
                    licenseStatus = "Public Domain"
                )
            )
            songDao.insertSong(
                SongEntity(
                    title = "Amazing Grace (English Hymn Arrangement)",
                    artistOrComposer = "John Newton / Traditional (Public Domain)",
                    category = "English",
                    difficulty = "Beginner",
                    keySignature = "G Major",
                    tempoBpm = 72,
                    lyrics = "Amazing grace, how sweet the sound, that saved a wretch like me...",
                    pianoNotes = "D4 G4 B4 G4 B4 | A4 G4 E4 D4 | D4 G4 B4 G4 B4 | A4 D5",
                    chords = "G - G7 - C - G | G - Em - D7 - G",
                    sheetNotation = "3/4 | D4 q | G4 h B4 e G4 e | B4 h A4 q | G4 h E4 q | D4 h",
                    practiceLessonTip = "Start on beat 3 (anacrusis) and hold dotted half notes full value.",
                    licenseStatus = "Public Domain"
                )
            )

            // Digital Music Books
            val bookDao = db.musicBookDao()
            bookDao.insertBook(
                MusicBookEntity(
                    title = "Complete Piano Method — Grade 1 to Grade 3",
                    author = "Dr. Ruwan Fernando (LRSM)",
                    language = "EN/SI",
                    pageSize = "A4",
                    category = "Piano Method",
                    tableOfContents = "Ch 1: Keyboard Posture & Middle C\nCh 2: Grand Staff & Time Signatures\nCh 3: Major & Minor Scales\nCh 4: Grade 1–3 Model Papers",
                    chaptersContent = "Chapter 1: Sitting at the Piano & Curved Fingers.\nKeep wrists level with the keyboard, shoulders relaxed, and fingers gently curved.\n\nChapter 2 (සිංහල): Treble සහ Bass Clef ස්වර ප්‍රස්තාර කියවීම.\nFACE සහ Every Good Boy Does Fine මතක තබා ගැනීමේ ක්‍රම.",
                    notationSnippet = "C Major Scale RH: C4(1) D4(2) E4(3) F4(1) G4(2) A4(3) B4(4) C5(5)",
                    exercisesAndTheory = "Exercise 1: Five-finger Hanon Warmup in C Major.\nTheory Drill: Draw Treble Clef and label middle C, G4, and F3.",
                    qaAndModelPapers = "Q1: How many sharps are in D Major? Ans: Two (F# and C#).\nQ2: What does 'Andante' mean? Ans: At a walking pace.",
                    isPublished = true
                )
            )
            bookDao.insertBook(
                MusicBookEntity(
                    title = "බටහිර සංගීත න්‍යාය අත්පොත (Grade 1–5 Theory)",
                    author = "International Music Academy Press",
                    language = "SI",
                    pageSize = "A5",
                    category = "Music Theory",
                    tableOfContents = "1. ස්වර හා කාල මිනුම්\n2. Key Signatures & Scales\n3. Intervals & Triads\n4. ආදර්ශ ප්‍රශ්න පත්‍ර",
                    chaptersContent = "1 වන පරිච්ඡේදය: සංගීත ස්වර (Semibreve, Minim, Crotchet, Quaver) සහ ඒවායේ කාල අගයන්.\n2 වන පරිච්ඡේදය: Major Scales සෑදීමේ Tone-Tone-Semitone-Tone-Tone-Tone-Semitone සූත්‍රය.",
                    notationSnippet = "Major Scale Formula: W - W - H - W - W - W - H (T - T - S - T - T - T - S)",
                    exercisesAndTheory = "පුහුණු අභ්‍යාසය: G Major සහ F Major Scales Key Signatures සමඟ ලියන්න.",
                    qaAndModelPapers = "ප්‍රශ්නය: 3/4 තාලයේ එක් bar එකක ඇති Crotchet ගණන කීයද? පිළිතුර: 3 කි.",
                    isPublished = true
                )
            )

            // Sample Practical Submission (Explicitly marked AI_PRELIM_ONLY pending Examiner)
            val regDao = db.examRegistrationDao()
            val regId = regDao.insertRegistration(
                ExamRegistrationEntity(
                    studentId = studentId,
                    studentName = "Kavindi Perera",
                    boardName = "Academy Custom Exam",
                    examType = "Practical Video",
                    grade = 4,
                    pieceTitle = "Minuet in G Major (BWV Anh. 114)",
                    status = "AI Prelim Ready",
                    feeUsd = 45.0,
                    paymentStatus = "Paid"
                )
            )
            db.practicalSubmissionDao().insertSubmission(
                PracticalSubmissionEntity(
                    registrationId = regId,
                    studentId = studentId,
                    studentName = "Kavindi Perera",
                    boardName = "Academy Custom Exam",
                    grade = 4,
                    pieceTitle = "Minuet in G Major (BWV Anh. 114)",
                    videoUri = "sample://academy/minuet_g_grade4.mp4",
                    videoLabel = "Minuet in G — Grade 4 Practice Take",
                    aiNotesScore = 17,
                    aiRhythmScore = 16,
                    aiTimingScore = 16,
                    aiTechniqueScore = 17,
                    aiExpressionScore = 15,
                    aiFeedbackEn = "[AI Preliminary Assessment] Clear right-hand articulation and accurate F# accidentals. Watch bar 12 tempo rush and soften left-hand accompaniment slightly.",
                    aiFeedbackSi = "[AI මූලික ඇගයීම] දකුණු අතේ ස්වර හා F# නිරවද්‍යතාව ඉතා හොඳයි. 12 වන bar හි වේගය වැඩි වීම පාලනය කරන්න.",
                    aiMistakesDetected = "Bar 8: F# held slightly short; Bar 12: +6 BPM rush; Bar 16: Abrupt cadence release.",
                    approvalStatus = "AI_PRELIM_ONLY"
                )
            )

            // Messages & Announcements
            val msgDao = db.academyMessageDao()
            msgDao.insertMessage(
                AcademyMessageEntity(
                    senderName = "Academy Registrar",
                    senderRole = "ADMIN",
                    recipientScope = "ALL",
                    messageType = "Announcement",
                    subject = "2026 International Exam Session Open",
                    body = "Registrations for ABRSM, Trinity, RSL, and Academy Grade 1–8 Practical Video & Live Zoom Exams are now open in English and Sinhala."
                )
            )
            msgDao.insertMessage(
                AcademyMessageEntity(
                    senderName = "Dr. Ruwan Fernando",
                    senderRole = "TEACHER",
                    recipientScope = "STUDENT",
                    messageType = "Assignment",
                    subject = "Grade 4 Scales & Sight-Reading Practice",
                    body = "Please practice E Harmonic Minor and Bb Major scales at 88 BPM in the Piano Lab and upload your take before Friday."
                )
            )
            msgDao.insertMessage(
                AcademyMessageEntity(
                    senderName = "Zoom Exam Desk",
                    senderRole = "EXAMINER",
                    recipientScope = "STUDENT",
                    messageType = "Exam Reminder",
                    subject = "Live Zoom Examination Room Check",
                    body = "Ensure your camera captures both hands and keyboard clearly 10 minutes before your scheduled Zoom session."
                )
            )

            // Admin Editable Settings
            db.academySettingsDao().upsertSettings(
                AcademySettingsEntity(
                    id = 1,
                    bannerTitleEn = "International Music Academy & Robo Music AI",
                    bannerTitleSi = "ජාත්‍යන්තර සංගීත ඇකඩමිය සහ රොබෝ මියුසික් AI",
                    announcementEn = "Live Bilingual Conservatory: Grade 1–8 Western Music, Piano Studio, Books & AI Tutor.",
                    announcementSi = "සිංහල හා ඉංග්‍රීසි ද්විභාෂා සංගීත ඇකඩමිය: 1–8 ශ්‍රේණි පාඨමාලා, පියානෝ සහ AI ගුරුවරයා.",
                    aiTutorEnabled = true,
                    aiDefaultLanguage = "en",
                    aiPersonaInstruction = "Support ABRSM, Trinity, RSL, Piano, Guitar, Theory, Singing, and Sinhala/English bilingual tutoring.",
                    examBaseFeeUsd = 45.0,
                    lastBackupAt = System.currentTimeMillis()
                )
            )
        }
    }
}
