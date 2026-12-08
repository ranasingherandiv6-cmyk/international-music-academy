package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class UserRole(val labelEn: String, val labelSi: String) {
    STUDENT("Student", "ශිෂ්‍ය"),
    TEACHER("Teacher", "ගුරු"),
    PARENT("Parent", "දෙමාපිය"),
    EXAMINER("Examiner", "පරීක්ෂක"),
    ADMIN("Administrator", "පරිපාලක")
}

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val role: UserRole = UserRole.STUDENT,
    val gradeLevel: Int = 1,
    val instrument: String = "Piano",
    val qualifications: String = "",
    val preferredLanguage: String = "en",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titleEn: String,
    val titleSi: String,
    val category: String,
    val level: String,
    val instructorName: String,
    val syllabusBoard: String,
    val gradeRange: String,
    val lessonsCount: Int,
    val descriptionEn: String,
    val descriptionSi: String,
    val tuitionFeeUsd: Double
)

@Entity(tableName = "enrollments")
data class EnrollmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val courseId: Long,
    val progressPercent: Int = 0,
    val completedLessons: Int = 0,
    val enrolledAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "exam_boards")
data class ExamBoardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val code: String,
    val overviewEn: String,
    val overviewSi: String,
    val gradesSummary: String,
    val practicalDetails: String,
    val theoryDetails: String,
    val pastPapersInfo: String,
    val modelPaperSample: String,
    val officialUrl: String
)

@Entity(tableName = "exam_registrations")
data class ExamRegistrationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val boardName: String,
    val examType: String,
    val grade: Int,
    val pieceTitle: String,
    val status: String,
    val feeUsd: Double,
    val paymentStatus: String,
    val zoomRoomLink: String = "",
    val scheduledDateTime: String = "",
    val consentRecorded: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "practical_submissions")
data class PracticalSubmissionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val registrationId: Long,
    val studentId: Long,
    val studentName: String,
    val boardName: String,
    val grade: Int,
    val pieceTitle: String,
    val videoUri: String,
    val videoLabel: String,
    val aiNotesScore: Int,
    val aiRhythmScore: Int,
    val aiTimingScore: Int,
    val aiTechniqueScore: Int,
    val aiExpressionScore: Int,
    val aiFeedbackEn: String,
    val aiFeedbackSi: String,
    val aiMistakesDetected: String,
    val teacherScore: Int? = null,
    val teacherFeedback: String = "",
    val examinerFinalScore: Int? = null,
    val examinerComments: String = "",
    val approvalStatus: String = "AI_PRELIM_ONLY",
    val certificateCode: String = "",
    val submittedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "zoom_sessions")
data class ZoomSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val hostTeacherName: String,
    val sessionType: String,
    val grade: Int,
    val zoomUrl: String,
    val meetingId: String,
    val passcode: String,
    val scheduledTime: String,
    val recordingConsentRequired: Boolean = true,
    val bookedStudentNames: String = "",
    val examinerComments: String = "",
    val markingTotal: Int? = null
)

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val artistOrComposer: String,
    val category: String,
    val difficulty: String,
    val keySignature: String,
    val tempoBpm: Int,
    val lyrics: String,
    val pianoNotes: String,
    val chords: String,
    val sheetNotation: String,
    val practiceLessonTip: String,
    val licenseStatus: String,
    val externalListenUrl: String = ""
)

@Entity(tableName = "music_books")
data class MusicBookEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val author: String,
    val language: String,
    val pageSize: String = "A4",
    val category: String,
    val tableOfContents: String,
    val chaptersContent: String,
    val notationSnippet: String,
    val exercisesAndTheory: String,
    val qaAndModelPapers: String,
    val isPublished: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "academy_messages")
data class AcademyMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val senderName: String,
    val senderRole: String,
    val recipientScope: String,
    val messageType: String,
    val subject: String,
    val body: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "academy_settings")
data class AcademySettingsEntity(
    @PrimaryKey val id: Int = 1,
    val bannerTitleEn: String,
    val bannerTitleSi: String,
    val announcementEn: String,
    val announcementSi: String,
    val aiTutorEnabled: Boolean = true,
    val aiDefaultLanguage: String = "en",
    val aiPersonaInstruction: String,
    val examBaseFeeUsd: Double = 45.0,
    val lastBackupAt: Long = 0L
)
