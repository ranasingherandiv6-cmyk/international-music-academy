package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppLanguage
import com.example.data.local.CourseEntity
import com.example.data.local.EnrollmentEntity
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPass

@Composable
fun AcademyCoursesScreen(
    language: AppLanguage,
    courses: List<CourseEntity>,
    enrollments: List<EnrollmentEntity>,
    currentUserId: Long,
    onEnroll: (CourseEntity) -> Unit,
    onAdvanceLesson: (EnrollmentEntity, Int) -> Unit,
    onAskAiAboutCourse: (CourseEntity) -> Unit
) {
    val isSi = language == AppLanguage.SINHALA
    val categories = listOf("All", "Piano", "Keyboard", "Guitar", "Music Theory", "Singing", "Western Classical", "Music Reading", "Ear Training")
    val levels = listOf("All", "Beginner", "Intermediate", "Advanced")

    var selectedCategory by remember { mutableStateOf("All") }
    var selectedLevel by remember { mutableStateOf("All") }

    val filtered = remember(courses, selectedCategory, selectedLevel) {
        courses.filter { c ->
            (selectedCategory == "All" || c.category.equals(selectedCategory, ignoreCase = true)) &&
                (selectedLevel == "All" || c.level.equals(selectedLevel, ignoreCase = true))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (isSi) "ජාත්‍යන්තර සංගීත පාඨමාලා" else "Academy Courses & Curriculum",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isSi) {
                    "පියානෝ, කීබෝඩ්, ගිටාර්, න්‍යාය, ගායන, සම්භාව්‍ය සංගීතය, Sight-Reading සහ ශ්‍රවණ පුහුණුව."
                } else {
                    "Piano, Keyboard, Guitar, Theory, Singing, Western Classical, Music Reading & Ear Training."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(levels) { lvl ->
                    FilterChip(
                        selected = selectedLevel == lvl,
                        onClick = { selectedLevel = lvl },
                        label = { Text(lvl) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { course ->
            val enrollment = enrollments.firstOrNull { it.userId == currentUserId && it.courseId == course.id }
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
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AssistChip(onClick = {}, label = { Text(course.category) })
                            AssistChip(onClick = {}, label = { Text(course.level) })
                        }
                        Text(
                            text = "$${course.tuitionFeeUsd.toInt()}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isSi) course.titleSi else course.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${course.instructorName} • ${course.syllabusBoard} • ${course.gradeRange}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isSi) course.descriptionSi else course.descriptionEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))

                    if (enrollment != null) {
                        Surface(
                            color = EmeraldContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldPass, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (isSi) "ලියාපදිංචි වී ඇත (${enrollment.progressPercent}%)" else "Enrolled • ${enrollment.progressPercent}% Complete",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = EmeraldPass,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        "${enrollment.completedLessons}/${course.lessonsCount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldPass
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { enrollment.progressPercent / 100f },
                                    modifier = Modifier.fillMaxWidth().height(6.dp),
                                    color = EmeraldPass
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onAdvanceLesson(enrollment, course.lessonsCount) },
                                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (isSi) "පාඩම සම්පූර්ණ කරන්න" else "Complete Lesson")
                                    }
                                    OutlinedButton(
                                        onClick = { onAskAiAboutCourse(course) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("AI Help")
                                    }
                                }
                            }
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onEnroll(course) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("enroll_course_${course.id}")
                                    .minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isSi) "පාඨමාලාවට බැඳෙන්න" else "Enroll in Course")
                            }
                            OutlinedButton(
                                onClick = { onAskAiAboutCourse(course) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text("Ask AI")
                            }
                        }
                    }
                }
            }
        }
    }
}
