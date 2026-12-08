package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.core.i18n.AcademyStrings
import com.example.core.i18n.AppLanguage
import com.example.data.local.*
import com.example.pdf.AcademyPdfEngine
import com.example.ui.components.AiFirebaseNoticeBanner
import com.example.ui.components.RubricScoreBar
import com.example.ui.theme.*
import java.io.File

@Composable
fun VideoPracticalExamTab(
    language: AppLanguage,
    currentUser: UserAccountEntity?,
    boards: List<ExamBoardEntity>,
    submissions: List<PracticalSubmissionEntity>,
    isGradingVideo: Boolean,
    onSubmitPracticalVideo: (String, Int, String, Uri?, String) -> Unit,
    onTeacherMark: (PracticalSubmissionEntity, Int, String) -> Unit,
    onExaminerApprove: (PracticalSubmissionEntity, Int, String) -> Unit,
    onExportCertificatePdf: (PracticalSubmissionEntity, (File) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val isSi = language == AppLanguage.SINHALA

    val boardNames = remember(boards) {
        if (boards.isEmpty()) listOf("ABRSM", "Trinity College London", "RSL Awards", "Academy Custom Exam")
        else boards.map { it.code }
    }
    var selectedBoard by remember { mutableStateOf(boardNames.first()) }
    var selectedGrade by remember { mutableIntStateOf(currentUser?.gradeLevel ?: 4) }
    var pieceTitle by remember { mutableStateOf("Sonatina in C Major, Op. 36 No. 1 (Clementi)") }
    var selectedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var selectedVideoLabel by remember { mutableStateOf("") }
    var pendingCaptureUri by remember { mutableStateOf<Uri?>(null) }

    // Zero-permission Photo Picker for video upload (Play Policy compliant)
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedVideoUri = uri
            selectedVideoLabel = "Selected Performance Video (${uri.lastPathSegment ?: "take.mp4"})"
        }
    }

    // System Camera CaptureVideo intent (zero broad storage permission)
    val captureVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        if (success && pendingCaptureUri != null) {
            selectedVideoUri = pendingCaptureUri
            selectedVideoLabel = "Recorded Piano Take (${System.currentTimeMillis() % 10000})"
        }
    }

    var teacherReviewTarget by remember { mutableStateOf<PracticalSubmissionEntity?>(null) }
    var examinerReviewTarget by remember { mutableStateOf<PracticalSubmissionEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AiFirebaseNoticeBanner(language = language)
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = AcademyStrings.aiPrelimDisclaimer.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isSi) "පියානෝ ප්‍රායෝගික වීඩියෝ විභාග ඉදිරිපත් කිරීම" else "Submit Piano Practical Video Examination",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isSi) {
                            "උපදෙස්: පියානෝ යතුරුපුවරුව සහ අත් දෙකම පැහැදිලිව පෙනෙන ලෙස වීඩියෝ ගත කරන්න."
                        } else {
                            "Instructions: Frame both hands and the full keyboard clearly in a single continuous unedited take."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Board selector
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        boardNames.take(4).forEach { b ->
                            FilterChip(selected = selectedBoard == b, onClick = { selectedBoard = b }, label = { Text(b) })
                        }
                    }

                    // Grade 1-8 selector
                    Text(if (isSi) "ශ්‍රේණිය (1–8):" else "Select Grade (1–8):", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..8).forEach { g ->
                            FilterChip(
                                selected = selectedGrade == g,
                                onClick = { selectedGrade = g },
                                label = { Text("G$g") }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = pieceTitle,
                        onValueChange = { pieceTitle = it },
                        label = { Text(if (isSi) "විභාග කෘතියේ නම" else "Examination Piece Title") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val dir = File(context.cacheDir, "videos").apply { mkdirs() }
                                val file = File(dir, "piano_take_${System.currentTimeMillis()}.mp4")
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                pendingCaptureUri = uri
                                runCatching { captureVideoLauncher.launch(uri) }
                            },
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isSi) "වීඩියෝ ගත කරන්න" else "Record Video")
                        }
                        OutlinedButton(
                            onClick = {
                                videoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            },
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isSi) "වීඩියෝ තෝරන්න" else "Pick Video")
                        }
                    }

                    if (selectedVideoLabel.isNotBlank()) {
                        Text("Attached: $selectedVideoLabel", style = MaterialTheme.typography.labelMedium, color = EmeraldPass)
                    }

                    Button(
                        onClick = {
                            onSubmitPracticalVideo(
                                selectedBoard,
                                selectedGrade,
                                pieceTitle,
                                selectedVideoUri,
                                selectedVideoLabel.ifBlank { "Academy Practice Recording (Self-Check)" }
                            )
                        },
                        enabled = !isGradingVideo && pieceTitle.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().testTag("submit_practical_video_btn").minimumInteractiveComponentSize()
                    ) {
                        if (isGradingVideo) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Evaluating 100-Mark Rubric...")
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isSi) "වීඩියෝව යොමු කර AI මූලික ඇගයීම ලබාගන්න" else "Submit Video for AI Preliminary Assessment")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = if (isSi) "ප්‍රායෝගික විභාග ඉතිහාසය සහ ප්‍රතිඵල" else "Examination History, Rubric & Certificates",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(submissions, key = { it.id }) { sub ->
            val aiTotal = sub.aiNotesScore + sub.aiRhythmScore + sub.aiTimingScore + sub.aiTechniqueScore + sub.aiExpressionScore
            val statusColor = when (sub.approvalStatus) {
                "EXAMINER_APPROVED" -> EmeraldPass
                "TEACHER_MARKED" -> RoyalBlue
                else -> AmberPrelim
            }
            val statusBg = when (sub.approvalStatus) {
                "EXAMINER_APPROVED" -> EmeraldContainer
                "TEACHER_MARKED" -> SoftGoldContainer
                else -> AmberContainer
            }

            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${sub.boardName} • Grade ${sub.grade}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(sub.pieceTitle, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("Student: ${sub.studentName} • ${sub.videoLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(color = statusBg, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = when (sub.approvalStatus) {
                                    "EXAMINER_APPROVED" -> "Official Approved"
                                    "TEACHER_MARKED" -> "Teacher Reviewed"
                                    else -> "AI Prelim Only"
                                },
                                color = statusColor,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    HorizontalDivider()
                    Text(
                        text = "${AcademyStrings.totalOutOf100.get(language)} (AI Prelim): $aiTotal / 100",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    RubricScoreBar(AcademyStrings.rubricNotes.get(language), sub.aiNotesScore)
                    RubricScoreBar(AcademyStrings.rubricRhythm.get(language), sub.aiRhythmScore)
                    RubricScoreBar(AcademyStrings.rubricTiming.get(language), sub.aiTimingScore)
                    RubricScoreBar(AcademyStrings.rubricTechnique.get(language), sub.aiTechniqueScore)
                    RubricScoreBar(AcademyStrings.rubricExpression.get(language), sub.aiExpressionScore)

                    Text(
                        text = if (isSi) sub.aiFeedbackSi else sub.aiFeedbackEn,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Mistakes Identified: ${sub.aiMistakesDetected}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CrimsonAlert
                    )

                    if (sub.teacherScore != null) {
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Teacher Mark: ${sub.teacherScore}/100", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text(sub.teacherFeedback, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    if (sub.examinerFinalScore != null) {
                        Surface(color = EmeraldContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Examiner Final Approved Mark: ${sub.examinerFinalScore}/100", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = EmeraldPass)
                                Text("Certificate ID: ${sub.certificateCode}", style = MaterialTheme.typography.labelSmall, color = EmeraldPass)
                                Text(sub.examinerComments, style = MaterialTheme.typography.bodySmall, color = ObsidianInk)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (currentUser?.role == UserRole.TEACHER || currentUser?.role == UserRole.ADMIN) {
                            OutlinedButton(
                                onClick = { teacherReviewTarget = sub },
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                            ) {
                                Text("Teacher Mark")
                            }
                        }
                        if (currentUser?.role == UserRole.EXAMINER || currentUser?.role == UserRole.ADMIN) {
                            Button(
                                onClick = { examinerReviewTarget = sub },
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                            ) {
                                Text("Examiner Approve")
                            }
                        }
                        if (sub.approvalStatus == "EXAMINER_APPROVED") {
                            Button(
                                onClick = {
                                    onExportCertificatePdf(sub) { file ->
                                        AcademyPdfEngine.printPdfFile(context, file, "Academy Certificate")
                                    }
                                },
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Certificate PDF")
                            }
                        }
                    }
                }
            }
        }
    }

    teacherReviewTarget?.let { sub ->
        var tScore by remember { mutableStateOf((sub.aiNotesScore + sub.aiRhythmScore + sub.aiTimingScore + sub.aiTechniqueScore + sub.aiExpressionScore).toString()) }
        var tNote by remember { mutableStateOf("Well prepared performance. Keep steady rhythm in bar 12.") }
        AlertDialog(
            onDismissRequest = { teacherReviewTarget = null },
            title = { Text("Teacher Marking: ${sub.studentName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = tScore, onValueChange = { tScore = it }, label = { Text("Teacher Score (0–100)") })
                    OutlinedTextField(value = tNote, onValueChange = { tNote = it }, label = { Text("Teacher Feedback") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onTeacherMark(sub, tScore.toIntOrNull() ?: 75, tNote)
                    teacherReviewTarget = null
                }) { Text("Save Mark") }
            },
            dismissButton = { TextButton(onClick = { teacherReviewTarget = null }) { Text("Cancel") } }
        )
    }

    examinerReviewTarget?.let { sub ->
        var eScore by remember { mutableStateOf((sub.teacherScore ?: 80).toString()) }
        var eNote by remember { mutableStateOf("Approved for official Academy Grade ${sub.grade} certification.") }
        AlertDialog(
            onDismissRequest = { examinerReviewTarget = null },
            title = { Text("Examiner Final Approval") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = eScore, onValueChange = { eScore = it }, label = { Text("Final Score (0–100)") })
                    OutlinedTextField(value = eNote, onValueChange = { eNote = it }, label = { Text("Examiner Comments") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onExaminerApprove(sub, eScore.toIntOrNull() ?: 80, eNote)
                    examinerReviewTarget = null
                }) { Text("Approve & Issue Certificate") }
            },
            dismissButton = { TextButton(onClick = { examinerReviewTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun ZoomExamTab(
    language: AppLanguage,
    currentUser: UserAccountEntity?,
    zoomSessions: List<ZoomSessionEntity>,
    onCreateZoomSession: (String, String, Int, String, String, String, String, Boolean) -> Unit,
    onBookZoomSession: (ZoomSessionEntity) -> Unit,
    onMarkZoomSession: (ZoomSessionEntity, String, Int) -> Unit
) {
    val context = LocalContext.current
    val isSi = language == AppLanguage.SINHALA
    var showCreateDialog by remember { mutableStateOf(false) }
    var consentChecked by remember { mutableStateOf(true) }
    var markTarget by remember { mutableStateOf<ZoomSessionEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isSi) "සජීවී Zoom විභාග සහ පන්ති කාමර" else "Live Zoom Examination & Lesson Rooms",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isSi) "කැමැත්ත ඇතිව වීඩියෝ පටිගත කිරීම සහ පරීක්ෂක ලකුණු පත්‍රිකා" else "Live practical & online theory rooms with recording consent",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (currentUser?.role in listOf(UserRole.TEACHER, UserRole.EXAMINER, UserRole.ADMIN)) {
                    Button(onClick = { showCreateDialog = true }) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("New Room")
                    }
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = consentChecked, onCheckedChange = { consentChecked = it })
                Text(
                    text = if (isSi) {
                        "විභාග අධීක්ෂණය සඳහා මෙම Zoom සැසිය පටිගත කිරීමට මාගේ කැමැත්ත ලබා දෙමි."
                    } else {
                        "I consent to live Zoom examination recording for Academy moderation & verification."
                    },
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        items(zoomSessions, key = { it.id }) { session ->
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssistChip(onClick = {}, label = { Text("${session.sessionType} • G${session.grade}") })
                        Text(session.scheduledTime, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(session.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Host: ${session.hostTeacherName} • ID: ${session.meetingId} • Passcode: ${session.passcode}", style = MaterialTheme.typography.bodySmall)
                    if (session.bookedStudentNames.isNotBlank()) {
                        Text("Booked Students: ${session.bookedStudentNames}", style = MaterialTheme.typography.labelSmall, color = EmeraldPass)
                    }
                    if (session.markingTotal != null) {
                        Surface(color = EmeraldContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Examiner Sheet Score: ${session.markingTotal}/100", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = EmeraldPass)
                                Text(session.examinerComments, style = MaterialTheme.typography.bodySmall, color = ObsidianInk)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onBookZoomSession(session) },
                            enabled = consentChecked,
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                        ) {
                            Text(if (isSi) "වෙන්කරවා ගන්න" else "Book Slot")
                        }
                        Button(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(session.zoomUrl)))
                                }
                            },
                            enabled = consentChecked,
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isSi) "Zoom පිවිසෙන්න" else "Join Zoom")
                        }
                    }

                    if (currentUser?.role in listOf(UserRole.TEACHER, UserRole.EXAMINER, UserRole.ADMIN)) {
                        TextButton(onClick = { markTarget = session }) {
                            Text("Open Examiner Marking Sheet")
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("Live Piano Practical Assessment") }
        var type by remember { mutableStateOf("Live Piano Practical Exam") }
        var grade by remember { mutableIntStateOf(3) }
        var meetingId by remember { mutableStateOf("912 4401 7820") }
        var passcode by remember { mutableStateOf("MUSIC3") }
        var schedule by remember { mutableStateOf("Fri 04:00 PM UTC+5:30") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Zoom Exam Room") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Session Title") })
                    OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Type (Lesson / Practical / Theory)") })
                    OutlinedTextField(value = meetingId, onValueChange = { meetingId = it }, label = { Text("Zoom Meeting ID") })
                    OutlinedTextField(value = passcode, onValueChange = { passcode = it }, label = { Text("Passcode") })
                    OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Schedule") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onCreateZoomSession(title, type, grade, "", meetingId, passcode, schedule, true)
                    showCreateDialog = false
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") } }
        )
    }

    markTarget?.let { s ->
        var mark by remember { mutableStateOf("82") }
        var comments by remember { mutableStateOf("Strong rhythmic control, clear scales, good sight-reading response.") }
        AlertDialog(
            onDismissRequest = { markTarget = null },
            title = { Text("Zoom Examiner Sheet") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = mark, onValueChange = { mark = it }, label = { Text("Total Mark (0–100)") })
                    OutlinedTextField(value = comments, onValueChange = { comments = it }, label = { Text("Examiner Comments") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onMarkZoomSession(s, comments, mark.toIntOrNull() ?: 80)
                    markTarget = null
                }) { Text("Save Sheet") }
            },
            dismissButton = { TextButton(onClick = { markTarget = null }) { Text("Cancel") } }
        )
    }
}
