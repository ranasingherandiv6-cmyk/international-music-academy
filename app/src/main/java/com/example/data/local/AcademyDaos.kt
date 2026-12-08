package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserAccountDao {
    @Query("SELECT * FROM user_accounts ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserAccountEntity>>

    @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
    fun observeUserById(id: Long): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserAccountEntity): Long

    @Update
    suspend fun updateUser(user: UserAccountEntity)

    @Query("DELETE FROM user_accounts WHERE id = :id")
    suspend fun deleteUserById(id: Long)

    @Query("SELECT COUNT(*) FROM user_accounts")
    suspend fun countUsers(): Int
}

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY id ASC")
    fun observeAllCourses(): Flow<List<CourseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity): Long

    @Update
    suspend fun updateCourse(course: CourseEntity)

    @Query("DELETE FROM courses WHERE id = :id")
    suspend fun deleteCourse(id: Long)

    @Query("SELECT * FROM enrollments WHERE userId = :userId")
    fun observeEnrollmentsForUser(userId: Long): Flow<List<EnrollmentEntity>>

    @Query("SELECT * FROM enrollments")
    fun observeAllEnrollments(): Flow<List<EnrollmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnrollment(enrollment: EnrollmentEntity): Long

    @Query("UPDATE enrollments SET progressPercent = :progress, completedLessons = :lessons WHERE id = :id")
    suspend fun updateEnrollmentProgress(id: Long, progress: Int, lessons: Int)
}

@Dao
interface ExamBoardDao {
    @Query("SELECT * FROM exam_boards ORDER BY id ASC")
    fun observeAllBoards(): Flow<List<ExamBoardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBoard(board: ExamBoardEntity): Long

    @Update
    suspend fun updateBoard(board: ExamBoardEntity)

    @Query("DELETE FROM exam_boards WHERE id = :id")
    suspend fun deleteBoard(id: Long)
}

@Dao
interface ExamRegistrationDao {
    @Query("SELECT * FROM exam_registrations ORDER BY createdAt DESC")
    fun observeAllRegistrations(): Flow<List<ExamRegistrationEntity>>

    @Query("SELECT * FROM exam_registrations WHERE studentId = :studentId ORDER BY createdAt DESC")
    fun observeRegistrationsForStudent(studentId: Long): Flow<List<ExamRegistrationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegistration(reg: ExamRegistrationEntity): Long

    @Update
    suspend fun updateRegistration(reg: ExamRegistrationEntity)

    @Query("UPDATE exam_registrations SET paymentStatus = :paymentStatus, status = :status WHERE id = :id")
    suspend fun updatePaymentAndStatus(id: Long, paymentStatus: String, status: String)
}

@Dao
interface PracticalSubmissionDao {
    @Query("SELECT * FROM practical_submissions ORDER BY submittedAt DESC")
    fun observeAllSubmissions(): Flow<List<PracticalSubmissionEntity>>

    @Query("SELECT * FROM practical_submissions WHERE studentId = :studentId ORDER BY submittedAt DESC")
    fun observeSubmissionsForStudent(studentId: Long): Flow<List<PracticalSubmissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmission(submission: PracticalSubmissionEntity): Long

    @Update
    suspend fun updateSubmission(submission: PracticalSubmissionEntity)
}

@Dao
interface ZoomSessionDao {
    @Query("SELECT * FROM zoom_sessions ORDER BY id DESC")
    fun observeAllSessions(): Flow<List<ZoomSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ZoomSessionEntity): Long

    @Update
    suspend fun updateSession(session: ZoomSessionEntity)

    @Query("DELETE FROM zoom_sessions WHERE id = :id")
    suspend fun deleteSession(id: Long)
}

@Dao
interface SongDao {
    @Query("SELECT * FROM songs ORDER BY id ASC")
    fun observeAllSongs(): Flow<List<SongEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSong(song: SongEntity): Long

    @Update
    suspend fun updateSong(song: SongEntity)

    @Query("DELETE FROM songs WHERE id = :id")
    suspend fun deleteSong(id: Long)
}

@Dao
interface MusicBookDao {
    @Query("SELECT * FROM music_books ORDER BY updatedAt DESC")
    fun observeAllBooks(): Flow<List<MusicBookEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: MusicBookEntity): Long

    @Update
    suspend fun updateBook(book: MusicBookEntity)

    @Query("DELETE FROM music_books WHERE id = :id")
    suspend fun deleteBook(id: Long)
}

@Dao
interface AcademyMessageDao {
    @Query("SELECT * FROM academy_messages ORDER BY createdAt DESC")
    fun observeAllMessages(): Flow<List<AcademyMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: AcademyMessageEntity): Long

    @Query("UPDATE academy_messages SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Long)
}

@Dao
interface AcademySettingsDao {
    @Query("SELECT * FROM academy_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<AcademySettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AcademySettingsEntity)
}
