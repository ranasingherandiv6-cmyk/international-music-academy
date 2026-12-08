package com.example.data.repository

import android.content.Context
import com.example.data.local.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AcademyRepository(private val db: AcademyDatabase) {
    val allUsers: Flow<List<UserAccountEntity>> = db.userAccountDao().observeAllUsers()
    val allCourses: Flow<List<CourseEntity>> = db.courseDao().observeAllCourses()
    val allEnrollments: Flow<List<EnrollmentEntity>> = db.courseDao().observeAllEnrollments()
    val allBoards: Flow<List<ExamBoardEntity>> = db.examBoardDao().observeAllBoards()
    val allRegistrations: Flow<List<ExamRegistrationEntity>> = db.examRegistrationDao().observeAllRegistrations()
    val allSubmissions: Flow<List<PracticalSubmissionEntity>> = db.practicalSubmissionDao().observeAllSubmissions()
    val allZoomSessions: Flow<List<ZoomSessionEntity>> = db.zoomSessionDao().observeAllSessions()
    val allSongs: Flow<List<SongEntity>> = db.songDao().observeAllSongs()
    val allBooks: Flow<List<MusicBookEntity>> = db.musicBookDao().observeAllBooks()
    val allMessages: Flow<List<AcademyMessageEntity>> = db.academyMessageDao().observeAllMessages()
    val settings: Flow<AcademySettingsEntity?> = db.academySettingsDao().observeSettings()

    fun observeUser(userId: Long): Flow<UserAccountEntity?> = db.userAccountDao().observeUserById(userId)

    suspend fun authenticate(email: String, password: String): Result<UserAccountEntity> =
        withContext(Dispatchers.IO) {
            val user = db.userAccountDao().getUserByEmail(email.trim().lowercase())
                ?: return@withContext Result.failure(IllegalArgumentException("Account not found for $email"))
            val expectedHash = AcademyDatabase.hashPassword(password)
            if (user.passwordHash != expectedHash) {
                return@withContext Result.failure(IllegalArgumentException("Invalid password"))
            }
            if (!user.isActive) {
                return@withContext Result.failure(IllegalStateException("Account has been deactivated by Administrator"))
            }
            Result.success(user)
        }

    suspend fun registerUser(
        fullName: String,
        email: String,
        password: String,
        role: UserRole,
        gradeLevel: Int,
        instrument: String,
        qualifications: String
    ): Result<UserAccountEntity> = withContext(Dispatchers.IO) {
        val normalized = email.trim().lowercase()
        if (fullName.isBlank() || normalized.isBlank() || password.length < 4) {
            return@withContext Result.failure(IllegalArgumentException("Name, valid email, and password (4+ chars) are required."))
        }
        val existing = db.userAccountDao().getUserByEmail(normalized)
        if (existing != null) {
            return@withContext Result.failure(IllegalStateException("An account with this email already exists."))
        }
        val entity = UserAccountEntity(
            fullName = fullName.trim(),
            email = normalized,
            passwordHash = AcademyDatabase.hashPassword(password),
            role = role,
            gradeLevel = gradeLevel.coerceIn(1, 8),
            instrument = instrument.ifBlank { "Piano" },
            qualifications = qualifications
        )
        val id = db.userAccountDao().insertUser(entity)
        Result.success(entity.copy(id = id))
    }

    suspend fun addUserByAdmin(user: UserAccountEntity): Long = db.userAccountDao().insertUser(user)
    suspend fun updateUser(user: UserAccountEntity) = db.userAccountDao().updateUser(user)
    suspend fun deleteUser(id: Long) = db.userAccountDao().deleteUserById(id)

    suspend fun enrollInCourse(userId: Long, courseId: Long) {
        db.courseDao().insertEnrollment(EnrollmentEntity(userId = userId, courseId = courseId))
    }

    suspend fun advanceCourseProgress(enrollment: EnrollmentEntity, maxLessons: Int) {
        val nextLessons = (enrollment.completedLessons + 1).coerceAtMost(maxLessons)
        val pct = ((nextLessons.toFloat() / maxLessons.coerceAtLeast(1)) * 100).toInt().coerceIn(0, 100)
        db.courseDao().updateEnrollmentProgress(enrollment.id, pct, nextLessons)
    }

    suspend fun upsertCourse(course: CourseEntity) = db.courseDao().insertCourse(course)
    suspend fun deleteCourse(id: Long) = db.courseDao().deleteCourse(id)

    suspend fun upsertExamBoard(board: ExamBoardEntity) = db.examBoardDao().insertBoard(board)
    suspend fun deleteExamBoard(id: Long) = db.examBoardDao().deleteBoard(id)

    suspend fun registerForExam(reg: ExamRegistrationEntity): Long = db.examRegistrationDao().insertRegistration(reg)
    suspend fun updateRegistration(reg: ExamRegistrationEntity) = db.examRegistrationDao().updateRegistration(reg)
    suspend fun markExamPaid(id: Long) = db.examRegistrationDao().updatePaymentAndStatus(id, "Paid", "Confirmed")

    suspend fun submitPracticalExam(submission: PracticalSubmissionEntity): Long =
        db.practicalSubmissionDao().insertSubmission(submission)

    suspend fun updatePracticalSubmission(submission: PracticalSubmissionEntity) =
        db.practicalSubmissionDao().updateSubmission(submission)

    suspend fun upsertZoomSession(session: ZoomSessionEntity): Long = db.zoomSessionDao().insertSession(session)
    suspend fun deleteZoomSession(id: Long) = db.zoomSessionDao().deleteSession(id)

    suspend fun upsertSong(song: SongEntity): Long = db.songDao().insertSong(song)
    suspend fun deleteSong(id: Long) = db.songDao().deleteSong(id)

    suspend fun upsertBook(book: MusicBookEntity): Long = db.musicBookDao().insertBook(book.copy(updatedAt = System.currentTimeMillis()))
    suspend fun deleteBook(id: Long) = db.musicBookDao().deleteBook(id)

    suspend fun sendMessage(message: AcademyMessageEntity) = db.academyMessageDao().insertMessage(message)
    suspend fun markMessageRead(id: Long) = db.academyMessageDao().markAsRead(id)

    suspend fun updateSettings(settings: AcademySettingsEntity) = db.academySettingsDao().upsertSettings(settings)

    suspend fun createDatabaseBackupJson(
        context: Context,
        users: List<UserAccountEntity>,
        courses: List<CourseEntity>,
        submissions: List<PracticalSubmissionEntity>,
        books: List<MusicBookEntity>,
        songs: List<SongEntity>
    ): File = withContext(Dispatchers.IO) {
        val root = JSONObject().apply {
            put("exportedAt", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()))
            put("usersCount", users.size)
            put("coursesCount", courses.size)
            put("submissionsCount", submissions.size)
            put("booksCount", books.size)
            put("songsCount", songs.size)
            put("books", JSONArray().apply {
                books.forEach { b ->
                    put(JSONObject().apply {
                        put("title", b.title)
                        put("author", b.author)
                        put("pageSize", b.pageSize)
                    })
                }
            })
        }
        val dir = File(context.filesDir, "backups").apply { mkdirs() }
        val out = File(dir, "academy_backup_${System.currentTimeMillis()}.json")
        out.writeText(root.toString(2))
        out
    }
}
