package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppLanguage
import com.example.data.local.*
import com.example.pdf.AcademyPdfEngine
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPass
import java.io.File

@Composable
fun RolePortalAndAdminScreen(
    language: AppLanguage,
    currentUser: UserAccountEntity?,
    allUsers: List<UserAccountEntity>,
    courses: List<CourseEntity>,
    registrations: List<ExamRegistrationEntity>,
    submissions: List<PracticalSubmissionEntity>,
    books: List<MusicBookEntity>,
    songs: List<SongEntity>,
    messages: List<AcademyMessageEntity>,
    settings: AcademySettingsEntity?,
    onSignIn: (String, String) -> Unit,
    onRegister: (String, String, String, UserRole, Int, String, String) -> Unit,
    onSwitchAccount: (Long) -> Unit,
    onToggleUserActive: (UserAccountEntity) -> Unit,
    onDeleteUser: (Long) -> Unit,
    onSaveCourse: (CourseEntity) -> Unit,
    onDeleteCourse: (Long) -> Unit,
    onMarkExamPaid: (Long) -> Unit,
    onSendMessage: (String, String, String, String) -> Unit,
    onMarkMessageRead: (Long) -> Unit,
    onSaveAdminSettings: (AcademySettingsEntity) -> Unit,
    onCreateBackup: ((File) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val isSi = language == AppLanguage.SINHALA
    var portalTab by remember { mutableIntStateOf(0) }

    val tabs = buildList {
        add(if (isSi) "ගිණුම" else "Account")
        add(if (isSi) "පණිවිඩ" else "Messages")
        if (currentUser?.role == UserRole.ADMIN || currentUser?.role == UserRole.TEACHER) {
            add(if (isSi) "පරිපාලක" else "Admin / Staff")
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = portalTab.coerceAtMost(tabs.lastIndex)) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = portalTab == idx,
                    onClick = { portalTab = idx },
                    modifier = Modifier.testTag("portal_tab_$idx"),
                    text = { Text(label) }
                )
            }
        }

        when (portalTab.coerceAtMost(tabs.lastIndex)) {
            0 -> AccountAndRoleDashboardTab(
                language = language,
                currentUser = currentUser,
                allUsers = allUsers,
                submissions = submissions,
                registrations = registrations,
                onSignIn = onSignIn,
                onRegister = onRegister,
                onSwitchAccount = onSwitchAccount
            )
            1 -> CommunicationTab(
                language = language,
                messages = messages,
                onSendMessage = onSendMessage,
                onMarkRead = onMarkMessageRead,
                onSendEmailIntent = { subject, body ->
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:")
                        putExtra(Intent.EXTRA_SUBJECT, subject)
                        putExtra(Intent.EXTRA_TEXT, body)
                    }
                    runCatching { context.startActivity(intent) }
                }
            )
            2 -> AdminManagementTab(
                language = language,
                allUsers = allUsers,
                courses = courses,
                registrations = registrations,
                submissions = submissions,
                books = books,
                songs = songs,
                settings = settings,
                onToggleUserActive = onToggleUserActive,
                onDeleteUser = onDeleteUser,
                onSaveCourse = onSaveCourse,
                onDeleteCourse = onDeleteCourse,
                onMarkExamPaid = onMarkExamPaid,
                onSaveSettings = onSaveAdminSettings,
                onCreateBackup = {
                    onCreateBackup { file ->
                        AcademyPdfEngine.shareFile(context, file, "application/json", "Academy Database Backup")
                    }
                }
            )
        }
    }
}

@Composable
private fun AccountAndRoleDashboardTab(
    language: AppLanguage,
    currentUser: UserAccountEntity?,
    allUsers: List<UserAccountEntity>,
    submissions: List<PracticalSubmissionEntity>,
    registrations: List<ExamRegistrationEntity>,
    onSignIn: (String, String) -> Unit,
    onRegister: (String, String, String, UserRole, Int, String, String) -> Unit,
    onSwitchAccount: (Long) -> Unit
) {
    val isSi = language == AppLanguage.SINHALA
    var isRegisterMode by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.STUDENT) }
    var grade by remember { mutableIntStateOf(1) }
    var instrument by remember { mutableStateOf("Piano") }
    var qualifications by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (currentUser != null) {
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AccountCircle, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(currentUser.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                val roleTitle = if (isSi) currentUser.role.labelSi else currentUser.role.labelEn
                                Text("$roleTitle • ${currentUser.email}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Text("Instrument: ${currentUser.instrument} • Grade ${currentUser.gradeLevel}", style = MaterialTheme.typography.bodySmall)
                        if (currentUser.qualifications.isNotBlank()) {
                            Text("Credentials: ${currentUser.qualifications}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // Quick Role Switcher across Student, Teacher, Examiner, Parent, Admin
        item {
            Text(
                text = if (isSi) "භූමිකා පුවරු මාරු කරන්න (Role Dashboards)" else "Switch Academy Role Portal",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allUsers, key = { it.id }) { u ->
                    FilterChip(
                        selected = currentUser?.id == u.id,
                        onClick = { onSwitchAccount(u.id) },
                        label = { Text("${u.role.labelEn}: ${u.fullName.substringBefore(" ")}") }
                    )
                }
            }
        }

        // Sign In / Register Card
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !isRegisterMode, onClick = { isRegisterMode = false }, label = { Text(if (isSi) "පිවිසෙන්න" else "Sign In") })
                        FilterChip(selected = isRegisterMode, onClick = { isRegisterMode = true }, label = { Text(if (isSi) "ලියාපදිංචි වන්න" else "Create Account") })
                    }
                    if (isRegisterMode) {
                        OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(UserRole.entries) { role ->
                                FilterChip(selected = selectedRole == role, onClick = { selectedRole = role }, label = { Text(role.labelEn) })
                            }
                        }
                        OutlinedTextField(value = instrument, onValueChange = { instrument = it }, label = { Text("Instrument / Focus") }, modifier = Modifier.fillMaxWidth())
                        if (selectedRole == UserRole.TEACHER || selectedRole == UserRole.EXAMINER) {
                            OutlinedTextField(value = qualifications, onValueChange = { qualifications = it }, label = { Text("Qualifications (e.g., LRSM, DipABRSM)") }, modifier = Modifier.fillMaxWidth())
                        }
                    }
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (isRegisterMode) {
                                onRegister(fullName, email, password, selectedRole, grade, instrument, qualifications)
                            } else {
                                onSignIn(email, password)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Text(if (isRegisterMode) "Register Academy Account" else "Sign In")
                    }
                }
            }
        }

        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Role Summary Snapshot", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Exam Registrations: ${registrations.size}", style = MaterialTheme.typography.bodySmall)
                    Text("Practical Submissions: ${submissions.size}", style = MaterialTheme.typography.bodySmall)
                    Text("Approved Certificates: ${submissions.count { it.approvalStatus == "EXAMINER_APPROVED" }}", style = MaterialTheme.typography.bodySmall, color = EmeraldPass)
                }
            }
        }
    }
}

@Composable
private fun CommunicationTab(
    language: AppLanguage,
    messages: List<AcademyMessageEntity>,
    onSendMessage: (String, String, String, String) -> Unit,
    onMarkRead: (Long) -> Unit,
    onSendEmailIntent: (String, String) -> Unit
) {
    val isSi = language == AppLanguage.SINHALA
    var recipient by remember { mutableStateOf("TEACHER") }
    var type by remember { mutableStateOf("Message") }
    var subject by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isSi) "පණිවිඩ, දැනුම්දීම් සහ ඊමේල්" else "Messaging, Reminders & Announcements",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Message", "Class Reminder", "Exam Reminder", "Assignment", "Announcement")) { t ->
                            FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                        }
                    }
                    OutlinedTextField(value = recipient, onValueChange = { recipient = it }, label = { Text("Recipient (STUDENT / TEACHER / ALL)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Message Body") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (subject.isNotBlank() && body.isNotBlank()) {
                                    onSendMessage(recipient, type, subject, body)
                                    subject = ""
                                    body = ""
                                }
                            },
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Send In-App")
                        }
                        OutlinedButton(
                            onClick = { onSendEmailIntent(subject.ifBlank { "Music Academy Notice" }, body) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Email")
                        }
                    }
                }
            }
        }

        items(messages, key = { it.id }) { msg ->
            ElevatedCard(
                onClick = { onMarkRead(msg.id) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssistChip(onClick = {}, label = { Text(msg.messageType) })
                        if (!msg.isRead) {
                            Surface(color = EmeraldContainer, shape = RoundedCornerShape(6.dp)) {
                                Text("NEW", color = EmeraldPass, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                    }
                    Text(msg.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("From: ${msg.senderName} (${msg.senderRole}) → ${msg.recipientScope}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(msg.body, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun AdminManagementTab(
    language: AppLanguage,
    allUsers: List<UserAccountEntity>,
    courses: List<CourseEntity>,
    registrations: List<ExamRegistrationEntity>,
    submissions: List<PracticalSubmissionEntity>,
    books: List<MusicBookEntity>,
    songs: List<SongEntity>,
    settings: AcademySettingsEntity?,
    onToggleUserActive: (UserAccountEntity) -> Unit,
    onDeleteUser: (Long) -> Unit,
    onSaveCourse: (CourseEntity) -> Unit,
    onDeleteCourse: (Long) -> Unit,
    onMarkExamPaid: (Long) -> Unit,
    onSaveSettings: (AcademySettingsEntity) -> Unit,
    onCreateBackup: () -> Unit
) {
    val isSi = language == AppLanguage.SINHALA
    var bannerEn by remember(settings) { mutableStateOf(settings?.bannerTitleEn ?: "") }
    var bannerSi by remember(settings) { mutableStateOf(settings?.bannerTitleSi ?: "") }
    var announcementEn by remember(settings) { mutableStateOf(settings?.announcementEn ?: "") }
    var aiPersona by remember(settings) { mutableStateOf(settings?.aiPersonaInstruction ?: "") }
    var baseFee by remember(settings) { mutableStateOf((settings?.examBaseFeeUsd ?: 45.0).toString()) }
    var showAddCourse by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Statistics & Reports
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (isSi) "ඇකඩමි වාර්තා සහ සංඛ්‍යාලේඛන" else "Academy Reports & Statistics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Users: ${allUsers.size} | Courses: ${courses.size} | Songs: ${songs.size} | Books: ${books.size}", style = MaterialTheme.typography.bodySmall)
                    Text("Exam Registrations: ${registrations.size} | Practical Videos: ${submissions.size}", style = MaterialTheme.typography.bodySmall)
                    Button(onClick = onCreateBackup, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
                        Icon(Icons.Filled.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isSi) "දත්ත ගබඩාව Backup කරන්න (JSON)" else "Export Academy Backup (JSON)")
                    }
                }
            }
        }

        // No-code Website/App Content & AI Settings Editor
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("No-Code Content & AI Settings Editor", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = bannerEn, onValueChange = { bannerEn = it }, label = { Text("Banner Title (English)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bannerSi, onValueChange = { bannerSi = it }, label = { Text("Banner Title (සිංහල)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = announcementEn, onValueChange = { announcementEn = it }, label = { Text("Live Announcement") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = aiPersona, onValueChange = { aiPersona = it }, label = { Text("ROBO MUSIC AI Persona Instruction") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = baseFee, onValueChange = { baseFee = it }, label = { Text("Base Exam Fee (USD)") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            val current = settings ?: return@Button
                            onSaveSettings(
                                current.copy(
                                    bannerTitleEn = bannerEn,
                                    bannerTitleSi = bannerSi,
                                    announcementEn = announcementEn,
                                    aiPersonaInstruction = aiPersona,
                                    examBaseFeeUsd = baseFee.toDoubleOrNull() ?: 45.0
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Text("Publish Content & AI Settings")
                    }
                }
            }
        }

        // User & Teacher Management
        item {
            Text("Students, Teachers, Examiners & Staff", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(allUsers, key = { it.id }) { u ->
            OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${u.fullName} (${u.role.labelEn})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${u.email} • Active: ${u.isActive}", style = MaterialTheme.typography.bodySmall)
                    }
                    Row {
                        IconButton(onClick = { onToggleUserActive(u) }) {
                            Icon(if (u.isActive) Icons.Filled.Block else Icons.Filled.CheckCircle, contentDescription = "Toggle Active")
                        }
                        if (u.role != UserRole.ADMIN) {
                            IconButton(onClick = { onDeleteUser(u.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Remove User")
                            }
                        }
                    }
                }
            }
        }

        // Courses & Payments quick actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Course Catalog Management", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                FilledTonalButton(onClick = { showAddCourse = true }) { Text("+ Add Course") }
            }
        }
        items(courses.take(5), key = { "adm_c_${it.id}" }) { c ->
            OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(c.titleEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${c.category} • ${c.level} • $${c.tuitionFeeUsd.toInt()}", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { onDeleteCourse(c.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete Course")
                    }
                }
            }
        }

        item {
            Text("Payments & Exam Fee Reconciliation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(registrations, key = { "adm_r_${it.id}" }) { reg ->
            OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${reg.studentName} — ${reg.boardName} G${reg.grade}", style = MaterialTheme.typography.titleSmall)
                        Text("Fee: $${reg.feeUsd.toInt()} • Payment: ${reg.paymentStatus}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (reg.paymentStatus != "Paid") {
                        Button(onClick = { onMarkExamPaid(reg.id) }) { Text("Approve Paid") }
                    }
                }
            }
        }
    }

    if (showAddCourse) {
        var titleEn by remember { mutableStateOf("") }
        var titleSi by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Piano") }
        var level by remember { mutableStateOf("Beginner") }
        AlertDialog(
            onDismissRequest = { showAddCourse = false },
            title = { Text("Create New Course") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Course Title (EN)") })
                    OutlinedTextField(value = titleSi, onValueChange = { titleSi = it }, label = { Text("Course Title (සිංහල)") })
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Subject") })
                    OutlinedTextField(value = level, onValueChange = { level = it }, label = { Text("Level (Beginner/Intermediate/Advanced)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (titleEn.isNotBlank()) {
                        onSaveCourse(
                            CourseEntity(
                                titleEn = titleEn,
                                titleSi = titleSi.ifBlank { titleEn },
                                category = category,
                                level = level,
                                instructorName = "Academy Faculty",
                                syllabusBoard = "Academy / ABRSM",
                                gradeRange = "Grade 1–5",
                                lessonsCount = 16,
                                descriptionEn = "Structured curriculum for $category ($level).",
                                descriptionSi = "$category ($level) සඳහා විධිමත් පාඨමාලාව.",
                                tuitionFeeUsd = 39.0
                            )
                        )
                        showAddCourse = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddCourse = false }) { Text("Cancel") } }
        )
    }
}
