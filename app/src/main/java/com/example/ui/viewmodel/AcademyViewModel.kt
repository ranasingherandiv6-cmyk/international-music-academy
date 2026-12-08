package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.PianoAudioEngine
import com.example.audio.PianoKeySpec
import com.example.audio.PianoTimbre
import com.example.core.i18n.AppLanguage
import com.example.data.ai.AiRepository
import com.example.data.ai.SamplePlaceholderAiRepository
import com.example.data.local.*
import com.example.data.preferences.AppPreferences
import com.example.data.repository.AcademyRepository
import com.example.pdf.AcademyPdfEngine
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File

data class AiChatMessage(
    val id: Long = System.currentTimeMillis(),
    val isUser: Boolean,
    val text: String,
    val drill: String = "",
    val showNotice: Boolean = false
)

sealed interface ActionBannerState {
    data object Idle : ActionBannerState
    data class Success(val message: String) : ActionBannerState
    data class Error(val message: String) : ActionBannerState
}

class AcademyViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AcademyDatabase.getInstance(application)
    private val repository = AcademyRepository(db)
    private val prefs = AppPreferences(application)
    private val aiRepository: AiRepository = SamplePlaceholderAiRepository()
    val audioEngine = PianoAudioEngine(application)

    val language: StateFlow<AppLanguage> = prefs.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.ENGLISH)

    val darkMode: StateFlow<Boolean> = prefs.darkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val currentUserId: StateFlow<Long> = prefs.currentUserIdFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1L)

    val allUsers: StateFlow<List<UserAccountEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUser: StateFlow<UserAccountEntity?> = combine(allUsers, currentUserId) { users, uid ->
        users.firstOrNull { it.id == uid } ?: users.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val courses: StateFlow<List<CourseEntity>> = repository.allCourses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val enrollments: StateFlow<List<EnrollmentEntity>> = repository.allEnrollments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val examBoards: StateFlow<List<ExamBoardEntity>> = repository.allBoards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val examRegistrations: StateFlow<List<ExamRegistrationEntity>> = repository.allRegistrations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val practicalSubmissions: StateFlow<List<PracticalSubmissionEntity>> = repository.allSubmissions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val zoomSessions: StateFlow<List<ZoomSessionEntity>> = repository.allZoomSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val songs: StateFlow<List<SongEntity>> = repository.allSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val books: StateFlow<List<MusicBookEntity>> = repository.allBooks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val messages: StateFlow<List<AcademyMessageEntity>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<AcademySettingsEntity?> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Piano Interactive State
    private val _selectedTimbre = MutableStateFlow(PianoTimbre.ACOUSTIC_GRAND)
    val selectedTimbre: StateFlow<PianoTimbre> = _selectedTimbre.asStateFlow()

    private val _activePianoKey = MutableStateFlow<PianoKeySpec?>(PianoAudioEngine.keyForMidi(60))
    val activePianoKey: StateFlow<PianoKeySpec?> = _activePianoKey.asStateFlow()

    // ROBO MUSIC AI Chat State
    private val _chatMessages = MutableStateFlow(
        listOf(
            AiChatMessage(
                isUser = false,
                text = "[Sample AI Welcome — Firebase Required]\nWelcome to ROBO MUSIC AI! Ask me about Piano, Guitar, Singing, Scales, Chords, Sight-Reading, Ear Training, or ABRSM / Trinity / RSL Grade 1–8 Exams in English or සිංහල.",
                drill = "Try tapping a quick prompt below or use Voice Input.",
                showNotice = true
            )
        )
    )
    val chatMessages: StateFlow<List<AiChatMessage>> = _chatMessages.asStateFlow()

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    private val _isGradingVideo = MutableStateFlow(false)
    val isGradingVideo: StateFlow<Boolean> = _isGradingVideo.asStateFlow()

    private val _bannerState = MutableStateFlow<ActionBannerState>(ActionBannerState.Idle)
    val bannerState: StateFlow<ActionBannerState> = _bannerState.asStateFlow()

    fun clearBanner() {
        _bannerState.value = ActionBannerState.Idle
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (language.value == AppLanguage.ENGLISH) AppLanguage.SINHALA else AppLanguage.ENGLISH
            prefs.setLanguage(next)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefs.setDarkMode(enabled) }
    }

    // Auth & Role Switching
    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            val res = repository.authenticate(email, password)
            res.onSuccess { user ->
                prefs.setCurrentUserId(user.id)
                _bannerState.value = ActionBannerState.Success("Signed in as ${user.fullName} (${user.role.labelEn})")
            }.onFailure { err ->
                _bannerState.value = ActionBannerState.Error(err.message ?: "Sign-in failed")
            }
        }
    }

    fun registerAccount(
        fullName: String,
        email: String,
        password: String,
        role: UserRole,
        gradeLevel: Int,
        instrument: String,
        qualifications: String
    ) {
        viewModelScope.launch {
            val res = repository.registerUser(fullName, email, password, role, gradeLevel, instrument, qualifications)
            res.onSuccess { user ->
                prefs.setCurrentUserId(user.id)
                _bannerState.value = ActionBannerState.Success("Welcome ${user.fullName}! Account created.")
            }.onFailure { err ->
                _bannerState.value = ActionBannerState.Error(err.message ?: "Registration failed")
            }
        }
    }

    fun switchDemoAccount(userId: Long) {
        viewModelScope.launch {
            prefs.setCurrentUserId(userId)
            val user = allUsers.value.firstOrNull { it.id == userId }
            if (user != null) {
                _bannerState.value = ActionBannerState.Success("Active Portal: ${user.fullName} (${user.role.labelEn})")
            }
        }
    }

    // Piano Studio Actions
    fun setTimbre(timbre: PianoTimbre) {
        _selectedTimbre.value = timbre
    }

    fun playPianoKey(key: PianoKeySpec) {
        _activePianoKey.value = key
        audioEngine.playNote(key.midiNumber, _selectedTimbre.value)
    }

    fun playChordByMidis(midis: List<Int>, labelKeyMidi: Int) {
        _activePianoKey.value = PianoAudioEngine.keyForMidi(labelKeyMidi)
        audioEngine.playChord(midis, _selectedTimbre.value)
    }

    fun playSongDemo(song: SongEntity) {
        audioEngine.playNoteSequence(song.pianoNotes, song.tempoBpm, _selectedTimbre.value) { midi ->
            if (midi != null) {
                _activePianoKey.value = PianoAudioEngine.keyForMidi(midi)
            }
        }
        _bannerState.value = ActionBannerState.Success("Playing audio demonstration: ${song.title}")
    }

    fun stopSongDemo() = audioEngine.stopSequence()

    // Courses
    fun enrollInCourse(course: CourseEntity) {
        val uid = currentUser.value?.id ?: return
        val existing = enrollments.value.any { it.userId == uid && it.courseId == course.id }
        if (existing) {
            _bannerState.value = ActionBannerState.Success("Already enrolled in ${course.titleEn}")
            return
        }
        viewModelScope.launch {
            repository.enrollInCourse(uid, course.id)
            _bannerState.value = ActionBannerState.Success("Enrolled in ${course.titleEn}")
        }
    }

    fun advanceLesson(enrollment: EnrollmentEntity, maxLessons: Int) {
        viewModelScope.launch {
            repository.advanceCourseProgress(enrollment, maxLessons)
            _bannerState.value = ActionBannerState.Success("Lesson progress saved!")
        }
    }

    // Exam Registration & Video Practical Submission
    fun registerForExam(
        boardName: String,
        examType: String,
        grade: Int,
        pieceTitle: String,
        zoomRoomLink: String = "",
        scheduledDateTime: String = "",
        consentRecorded: Boolean = true
    ) {
        val user = currentUser.value ?: return
        val baseFee = settings.value?.examBaseFeeUsd ?: 45.0
        viewModelScope.launch {
            repository.registerForExam(
                ExamRegistrationEntity(
                    studentId = user.id,
                    studentName = user.fullName,
                    boardName = boardName,
                    examType = examType,
                    grade = grade,
                    pieceTitle = pieceTitle.ifBlank { "Selected Repertoire Piece" },
                    status = "Registered",
                    feeUsd = baseFee + (grade * 5),
                    paymentStatus = "Pending",
                    zoomRoomLink = zoomRoomLink,
                    scheduledDateTime = scheduledDateTime,
                    consentRecorded = consentRecorded
                )
            )
            _bannerState.value = ActionBannerState.Success("Registered for $boardName Grade $grade ($examType)")
        }
    }

    fun markRegistrationPaid(id: Long) {
        viewModelScope.launch {
            repository.markExamPaid(id)
            _bannerState.value = ActionBannerState.Success("Exam fee recorded as Paid")
        }
    }

    fun submitPracticalVideoForAiPreCheck(
        boardName: String,
        grade: Int,
        pieceTitle: String,
        videoUri: Uri?,
        videoLabel: String
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            _isGradingVideo.value = true
            try {
                val regId = repository.registerForExam(
                    ExamRegistrationEntity(
                        studentId = user.id,
                        studentName = user.fullName,
                        boardName = boardName,
                        examType = "Practical Video",
                        grade = grade,
                        pieceTitle = pieceTitle,
                        status = "AI Prelim Ready",
                        feeUsd = (settings.value?.examBaseFeeUsd ?: 45.0) + grade * 4,
                        paymentStatus = "Paid",
                        consentRecorded = true
                    )
                )
                val assessment = aiRepository.evaluatePracticalPerformance(
                    boardName = boardName,
                    grade = grade,
                    pieceTitle = pieceTitle,
                    videoLabel = videoLabel,
                    language = language.value
                )
                repository.submitPracticalExam(
                    PracticalSubmissionEntity(
                        registrationId = regId,
                        studentId = user.id,
                        studentName = user.fullName,
                        boardName = boardName,
                        grade = grade,
                        pieceTitle = pieceTitle,
                        videoUri = videoUri?.toString() ?: "recorded://academy/take_${System.currentTimeMillis()}.mp4",
                        videoLabel = videoLabel,
                        aiNotesScore = assessment.notesAccuracy,
                        aiRhythmScore = assessment.rhythm,
                        aiTimingScore = assessment.timing,
                        aiTechniqueScore = assessment.technique,
                        aiExpressionScore = assessment.expression,
                        aiFeedbackEn = assessment.feedbackEn,
                        aiFeedbackSi = assessment.feedbackSi,
                        aiMistakesDetected = assessment.mistakesDetected,
                        approvalStatus = "AI_PRELIM_ONLY"
                    )
                )
                _bannerState.value = ActionBannerState.Success("AI Preliminary Assessment complete. Awaiting Teacher & Examiner approval.")
            } finally {
                _isGradingVideo.value = false
            }
        }
    }

    fun submitTeacherMarking(submission: PracticalSubmissionEntity, score: Int, feedback: String) {
        viewModelScope.launch {
            repository.updatePracticalSubmission(
                submission.copy(
                    teacherScore = score.coerceIn(0, 100),
                    teacherFeedback = feedback,
                    approvalStatus = if (submission.approvalStatus == "EXAMINER_APPROVED") "EXAMINER_APPROVED" else "TEACHER_MARKED"
                )
            )
            _bannerState.value = ActionBannerState.Success("Teacher marking saved for ${submission.studentName}")
        }
    }

    fun approveByExaminer(submission: PracticalSubmissionEntity, finalScore: Int, comments: String) {
        viewModelScope.launch {
            val code = submission.certificateCode.ifBlank { "IMA-G${submission.grade}-${submission.id}-2026" }
            repository.updatePracticalSubmission(
                submission.copy(
                    examinerFinalScore = finalScore.coerceIn(0, 100),
                    examinerComments = comments,
                    approvalStatus = "EXAMINER_APPROVED",
                    certificateCode = code
                )
            )
            _bannerState.value = ActionBannerState.Success("Official Academy result approved & Certificate $code unlocked.")
        }
    }

    // Zoom Sessions
    fun createZoomSession(
        title: String,
        sessionType: String,
        grade: Int,
        zoomUrl: String,
        meetingId: String,
        passcode: String,
        scheduledTime: String,
        recordingConsent: Boolean
    ) {
        val user = currentUser.value
        viewModelScope.launch {
            repository.upsertZoomSession(
                ZoomSessionEntity(
                    title = title,
                    hostTeacherName = user?.fullName ?: "Academy Teacher",
                    sessionType = sessionType,
                    grade = grade,
                    zoomUrl = zoomUrl.ifBlank { "https://zoom.us/j/${meetingId.replace(" ", "")}" },
                    meetingId = meetingId,
                    passcode = passcode,
                    scheduledTime = scheduledTime,
                    recordingConsentRequired = recordingConsent
                )
            )
            _bannerState.value = ActionBannerState.Success("Zoom session created: $title")
        }
    }

    fun bookZoomSession(session: ZoomSessionEntity) {
        val studentName = currentUser.value?.fullName ?: "Student"
        val existing = session.bookedStudentNames.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (studentName in existing) {
            _bannerState.value = ActionBannerState.Success("You are already booked for ${session.title}")
            return
        }
        val updated = (existing + studentName).joinToString(", ")
        viewModelScope.launch {
            repository.upsertZoomSession(session.copy(bookedStudentNames = updated))
            _bannerState.value = ActionBannerState.Success("Booked Zoom room: ${session.title}")
        }
    }

    fun markZoomSession(session: ZoomSessionEntity, comments: String, totalMark: Int) {
        viewModelScope.launch {
            repository.upsertZoomSession(
                session.copy(examinerComments = comments, markingTotal = totalMark.coerceIn(0, 100))
            )
            _bannerState.value = ActionBannerState.Success("Zoom exam marking sheet saved")
        }
    }

    // Digital Books & PDF Export
    fun saveBook(book: MusicBookEntity) {
        viewModelScope.launch {
            repository.upsertBook(book)
            _bannerState.value = ActionBannerState.Success("Book \"${book.title}\" saved to Academy Library")
        }
    }

    fun deleteBook(id: Long) {
        viewModelScope.launch { repository.deleteBook(id) }
    }

    fun exportBookToPdf(book: MusicBookEntity, onReady: (File) -> Unit) {
        viewModelScope.launch {
            val file = AcademyPdfEngine.exportMusicBookPdf(getApplication(), book)
            onReady(file)
        }
    }

    fun exportCertificateToPdf(submission: PracticalSubmissionEntity, onReady: (File) -> Unit) {
        if (submission.approvalStatus != "EXAMINER_APPROVED") {
            _bannerState.value = ActionBannerState.Error("Examiner approval is required before issuing a certificate.")
            return
        }
        viewModelScope.launch {
            val file = AcademyPdfEngine.exportAcademyCertificatePdf(getApplication(), submission)
            onReady(file)
        }
    }

    // Songs & Admin CRUD
    fun saveSong(song: SongEntity) {
        viewModelScope.launch {
            repository.upsertSong(song)
            _bannerState.value = ActionBannerState.Success("Song \"${song.title}\" saved")
        }
    }

    fun deleteSong(id: Long) {
        viewModelScope.launch { repository.deleteSong(id) }
    }

    fun saveCourse(course: CourseEntity) {
        viewModelScope.launch {
            repository.upsertCourse(course)
            _bannerState.value = ActionBannerState.Success("Course saved")
        }
    }

    fun deleteCourse(id: Long) {
        viewModelScope.launch { repository.deleteCourse(id) }
    }

    fun saveExamBoard(board: ExamBoardEntity) {
        viewModelScope.launch {
            repository.upsertExamBoard(board)
            _bannerState.value = ActionBannerState.Success("Examination board updated")
        }
    }

    fun toggleUserActive(user: UserAccountEntity) {
        viewModelScope.launch {
            repository.updateUser(user.copy(isActive = !user.isActive))
        }
    }

    fun deleteUser(id: Long) {
        viewModelScope.launch { repository.deleteUser(id) }
    }

    fun updateAdminSettings(updated: AcademySettingsEntity) {
        viewModelScope.launch {
            repository.updateSettings(updated)
            _bannerState.value = ActionBannerState.Success("Academy content & AI settings saved")
        }
    }

    fun createAdminBackup(onBackupReady: (File) -> Unit) {
        viewModelScope.launch {
            val file = repository.createDatabaseBackupJson(
                context = getApplication(),
                users = allUsers.value,
                courses = courses.value,
                submissions = practicalSubmissions.value,
                books = books.value,
                songs = songs.value
            )
            settings.value?.let {
                repository.updateSettings(it.copy(lastBackupAt = System.currentTimeMillis()))
            }
            onBackupReady(file)
            _bannerState.value = ActionBannerState.Success("Backup exported: ${file.name}")
        }
    }

    // Communication
    fun sendMessage(recipientScope: String, messageType: String, subject: String, body: String) {
        val user = currentUser.value
        viewModelScope.launch {
            repository.sendMessage(
                AcademyMessageEntity(
                    senderName = user?.fullName ?: "Academy Member",
                    senderRole = user?.role?.name ?: "STUDENT",
                    recipientScope = recipientScope,
                    messageType = messageType,
                    subject = subject,
                    body = body
                )
            )
            _bannerState.value = ActionBannerState.Success("$messageType dispatched to $recipientScope")
        }
    }

    fun markMessageRead(id: Long) {
        viewModelScope.launch { repository.markMessageRead(id) }
    }

    // ROBO MUSIC AI Chat
    fun askRoboMusicAi(question: String) {
        if (question.isBlank()) return
        val user = currentUser.value
        val persona = settings.value?.aiPersonaInstruction ?: ""
        _chatMessages.value = _chatMessages.value + AiChatMessage(isUser = true, text = question.trim())

        viewModelScope.launch {
            _isAiThinking.value = true
            try {
                val res = aiRepository.askRoboMusicAi(
                    question = question.trim(),
                    language = language.value,
                    studentGrade = user?.gradeLevel ?: 1,
                    instrument = user?.instrument ?: "Piano",
                    personaInstruction = persona
                )
                _chatMessages.value = _chatMessages.value + AiChatMessage(
                    isUser = false,
                    text = res.replyText,
                    drill = res.suggestedPracticeDrill,
                    showNotice = res.isSampleNoticeRequired
                )
            } finally {
                _isAiThinking.value = false
            }
        }
    }
}
