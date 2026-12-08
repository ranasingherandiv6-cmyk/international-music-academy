package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.i18n.AcademyStrings
import com.example.core.i18n.AppLanguage
import com.example.data.local.*
import com.example.ui.components.AdFreeConservatoryPill
import com.example.ui.components.AiFirebaseNoticeBanner
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    language: AppLanguage,
    settings: AcademySettingsEntity?,
    currentUser: UserAccountEntity?,
    courses: List<CourseEntity>,
    enrollments: List<EnrollmentEntity>,
    examBoards: List<ExamBoardEntity>,
    submissions: List<PracticalSubmissionEntity>,
    messages: List<AcademyMessageEntity>,
    onNavigateToCourses: () -> Unit,
    onNavigateToPiano: () -> Unit,
    onNavigateToExams: () -> Unit,
    onNavigateToLibrary: () -> Unit,
    onNavigateToPortal: () -> Unit,
    onOpenRoboAi: () -> Unit
) {
    val isSi = language == AppLanguage.SINHALA
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Concert Hall Hero Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(235.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_academy_hero),
                        contentDescription = "International Music Academy Grand Piano Hall",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MidnightNavy.copy(alpha = 0.25f),
                                        MidnightNavy.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp)
                    ) {
                        AdFreeConservatoryPill(language = language)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (isSi) {
                                settings?.bannerTitleSi ?: AcademyStrings.academyTitle.si
                            } else {
                                settings?.bannerTitleEn ?: AcademyStrings.academyTitle.en
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = CrispWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isSi) {
                                settings?.announcementSi ?: AcademyStrings.welcomeSub.si
                            } else {
                                settings?.announcementEn ?: AcademyStrings.welcomeSub.en
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = BrightGold
                        )
                    }
                }
            }
        }

        // 2. ROBO MUSIC AI Spotlight Card + Firebase Decline Notice
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_robo_ai_card")
                    .clickable(onClick = onOpenRoboAi),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_robo_ai_tutor),
                        contentDescription = "ROBO MUSIC AI Assistant",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AcademyStrings.roboAiTitle.get(language) + " • 24/7",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (isSi) {
                                "සිංහල සහ ඉංග්‍රීසි පියානෝ, න්‍යාය, ගිටාර් සහ 1–8 ශ්‍රේණි විභාග උපදේශක."
                            } else {
                                "24/7 Sinhala & English tutor for Piano, Theory, Guitar, Singing & Grade 1–8 Exams."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                    FilledIconButton(
                        onClick = onOpenRoboAi,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.Chat, contentDescription = "Chat with ROBO MUSIC AI")
                    }
                }
            }
        }

        item {
            AiFirebaseNoticeBanner(language = language)
        }

        // 3. Studio Quick Launch Grid
        item {
            Text(
                text = if (isSi) "ඇකඩමි අංශ" else "Academy Studios & Systems",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickStudioTile(
                    title = if (isSi) "88-Key පියානෝ" else "88-Key Piano",
                    subtitle = if (isSi) "Staff + MIDI" else "Audio & Staff",
                    icon = Icons.Filled.Piano,
                    modifier = Modifier.weight(1f).testTag("tile_piano"),
                    onClick = onNavigateToPiano
                )
                QuickStudioTile(
                    title = if (isSi) "වීඩියෝ & Zoom විභාග" else "Exams Studio",
                    subtitle = if (isSi) "ABRSM / Trinity" else "Video & Zoom",
                    icon = Icons.Filled.School,
                    modifier = Modifier.weight(1f).testTag("tile_exams"),
                    onClick = onNavigateToExams
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickStudioTile(
                    title = if (isSi) "පොත් සහ ගීත" else "Songs & Books",
                    subtitle = if (isSi) "PDF A4 / A5" else "World Library",
                    icon = Icons.AutoMirrored.Filled.LibraryBooks,
                    modifier = Modifier.weight(1f).testTag("tile_library"),
                    onClick = onNavigateToLibrary
                )
                QuickStudioTile(
                    title = if (isSi) "පාඨමාලා" else "8 Courses",
                    subtitle = if (isSi) "ආරම්භක – උසස්" else "Beg to Adv",
                    icon = Icons.Filled.MenuBook,
                    modifier = Modifier.weight(1f).testTag("tile_courses"),
                    onClick = onNavigateToCourses
                )
            }
        }

        // 4. International Examination Boards Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isSi) "ජාත්‍යන්තර විභාග මණ්ඩල" else "International Exam Boards",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onNavigateToExams) {
                    Text(if (isSi) "සියල්ල බලන්න" else "Explore All")
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(examBoards) { board ->
                    ElevatedCard(
                        modifier = Modifier
                            .width(220.dp)
                            .clickable(onClick = onNavigateToExams),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            AssistChip(
                                onClick = onNavigateToExams,
                                label = { Text(board.code, fontWeight = FontWeight.Bold) }
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = board.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isSi) board.overviewSi else board.overviewEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3
                            )
                        }
                    }
                }
            }
        }

        // 5. Role & Progress Snapshot
        item {
            val uid = currentUser?.id ?: 1L
            val myEnrollments = enrollments.filter { it.userId == uid }
            val mySubmissions = submissions.filter { it.studentId == uid }
            val unreadMessages = messages.count { !it.isRead }

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isSi) "ඔබේ ප්‍රගතිය සහ පණිවිඩ" else "Progress & Academy Desk",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = onNavigateToPortal) {
                            Text(if (isSi) "පිවිසුම / භූමිකා" else "Role Portal")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricChip(
                            label = if (isSi) "පාඨමාලා" else "Enrolled",
                            value = "${myEnrollments.size}/${courses.size}"
                        )
                        MetricChip(
                            label = if (isSi) "වීඩියෝ විභාග" else "Practical Takes",
                            value = "${mySubmissions.size}"
                        )
                        MetricChip(
                            label = if (isSi) "පණිවිඩ" else "Inbox",
                            value = "$unreadMessages"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickStudioTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

@Composable
private fun MetricChip(label: String, value: String) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
