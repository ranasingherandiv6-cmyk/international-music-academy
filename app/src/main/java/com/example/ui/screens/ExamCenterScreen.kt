package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppLanguage
import com.example.data.local.*
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPass
import java.io.File

@Composable
fun ExamCenterScreen(
    language: AppLanguage,
    currentUser: UserAccountEntity?,
    boards: List<ExamBoardEntity>,
    registrations: List<ExamRegistrationEntity>,
    submissions: List<PracticalSubmissionEntity>,
    zoomSessions: List<ZoomSessionEntity>,
    isGradingVideo: Boolean,
    onRegisterExam: (String, String, Int, String) -> Unit,
    onMarkRegistrationPaid: (Long) -> Unit,
    onSubmitPracticalVideo: (String, Int, String, Uri?, String) -> Unit,
    onTeacherMarkSubmission: (PracticalSubmissionEntity, Int, String) -> Unit,
    onExaminerApproveSubmission: (PracticalSubmissionEntity, Int, String) -> Unit,
    onExportCertificatePdf: (PracticalSubmissionEntity, (File) -> Unit) -> Unit,
    onCreateZoomSession: (String, String, Int, String, String, String, String, Boolean) -> Unit,
    onBookZoomSession: (ZoomSessionEntity) -> Unit,
    onMarkZoomSession: (ZoomSessionEntity, String, Int) -> Unit
) {
    val isSi = language == AppLanguage.SINHALA
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        if (isSi) "විභාග මණ්ඩල" else "Exam Boards",
        if (isSi) "වීඩියෝ ප්‍රායෝගික" else "Video Exam",
        if (isSi) "Zoom සජීවී විභාග" else "Zoom Exams"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = Modifier.testTag("exam_tab_$index"),
                    text = { Text(title, maxLines = 1) }
                )
            }
        }

        when (selectedTab) {
            0 -> InternationalBoardsTab(
                language = language,
                boards = boards,
                registrations = registrations,
                onRegisterExam = onRegisterExam,
                onMarkPaid = onMarkRegistrationPaid
            )
            1 -> VideoPracticalExamTab(
                language = language,
                currentUser = currentUser,
                boards = boards,
                submissions = submissions,
                isGradingVideo = isGradingVideo,
                onSubmitPracticalVideo = onSubmitPracticalVideo,
                onTeacherMark = onTeacherMarkSubmission,
                onExaminerApprove = onExaminerApproveSubmission,
                onExportCertificatePdf = onExportCertificatePdf
            )
            2 -> ZoomExamTab(
                language = language,
                currentUser = currentUser,
                zoomSessions = zoomSessions,
                onCreateZoomSession = onCreateZoomSession,
                onBookZoomSession = onBookZoomSession,
                onMarkZoomSession = onMarkZoomSession
            )
        }
    }
}

@Composable
private fun InternationalBoardsTab(
    language: AppLanguage,
    boards: List<ExamBoardEntity>,
    registrations: List<ExamRegistrationEntity>,
    onRegisterExam: (String, String, Int, String) -> Unit,
    onMarkPaid: (Long) -> Unit
) {
    val context = LocalContext.current
    val isSi = language == AppLanguage.SINHALA
    var registerBoard by remember { mutableStateOf<ExamBoardEntity?>(null) }
    var regGrade by remember { mutableIntStateOf(1) }
    var regType by remember { mutableStateOf("Practical Video") }
    var regPiece by remember { mutableStateOf("Grade 1 Selected Piece") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (isSi) "ජාත්‍යන්තර සංගීත විභාග පද්ධති (1–8 ශ්‍රේණි)" else "International Music Examination Systems (Grades 1–8)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isSi) {
                    "ABRSM, Trinity College London, RSL Awards, LCM සහ ඇකඩමි විභාග විෂය නිර්දේශ, ආදර්ශ ප්‍රශ්න හා ලියාපදිංචිය."
                } else {
                    "Official syllabuses, Grade 1–8 preparation, past/model papers, and exam registration."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(boards, key = { it.id }) { board ->
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssistChip(onClick = {}, label = { Text(board.code, fontWeight = FontWeight.Bold) })
                        if (board.officialUrl.startsWith("https://")) {
                            TextButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(board.officialUrl)))
                                    }
                                }
                            ) {
                                Text(if (isSi) "නිල වෙබ් අඩවිය" else "Official Site")
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    Text(board.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (isSi) board.overviewSi else board.overviewEn,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Grades: ${board.gradesSummary}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    Text("Practical: ${board.practicalDetails}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Theory: ${board.theoryDetails}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(if (isSi) "ආදර්ශ ප්‍රශ්න හා පසුගිය පත්‍ර" else "Past & Model Paper Sample", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text(board.pastPapersInfo, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(4.dp))
                            Text(board.modelPaperSample, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { registerBoard = board },
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.AssignmentTurnedIn, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isSi) "විභාගය සඳහා ලියාපදිංචි වන්න" else "Register for ${board.code} Exam")
                    }
                }
            }
        }

        item {
            Text(
                text = if (isSi) "ඔබේ විභාග වාර්තා" else "Student Examination Records",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(registrations, key = { it.id }) { reg ->
            OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${reg.boardName} • Grade ${reg.grade}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${reg.examType} — ${reg.pieceTitle}", style = MaterialTheme.typography.bodySmall)
                        Text("Student: ${reg.studentName} • Status: ${reg.status} • Fee: $${reg.feeUsd.toInt()}", style = MaterialTheme.typography.labelSmall)
                    }
                    if (reg.paymentStatus != "Paid") {
                        FilledTonalButton(onClick = { onMarkPaid(reg.id) }) {
                            Icon(Icons.Filled.Payment, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Pay")
                        }
                    } else {
                        Surface(color = EmeraldContainer, shape = RoundedCornerShape(8.dp)) {
                            Text("Paid", color = EmeraldPass, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    registerBoard?.let { board ->
        AlertDialog(
            onDismissRequest = { registerBoard = null },
            title = { Text("Register: ${board.code}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Select Grade (1–8):", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..8).forEach { g ->
                            FilterChip(
                                selected = regGrade == g,
                                onClick = { regGrade = g },
                                label = { Text("$g") }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Practical Video", "Online Theory", "Live Zoom Practical").forEach { t ->
                            FilterChip(selected = regType == t, onClick = { regType = t }, label = { Text(t) })
                        }
                    }
                    OutlinedTextField(
                        value = regPiece,
                        onValueChange = { regPiece = it },
                        label = { Text("Piece / Paper Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onRegisterExam(board.name, regType, regGrade, regPiece)
                    registerBoard = null
                }) { Text("Confirm Registration") }
            },
            dismissButton = {
                TextButton(onClick = { registerBoard = null }) { Text("Cancel") }
            }
        )
    }
}
