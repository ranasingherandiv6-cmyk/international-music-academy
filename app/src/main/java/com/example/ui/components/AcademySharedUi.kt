package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.PianoKeySpec
import com.example.core.i18n.AcademyStrings
import com.example.core.i18n.AppLanguage
import com.example.data.local.UserAccountEntity
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademyTopBar(
    title: String,
    language: AppLanguage,
    darkMode: Boolean,
    currentUser: UserAccountEntity?,
    onToggleLanguage: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onOpenAiTutor: () -> Unit
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                if (currentUser != null) {
                    val roleLabel = if (language == AppLanguage.SINHALA) currentUser.role.labelSi else currentUser.role.labelEn
                    Text(
                        text = "${currentUser.fullName} • $roleLabel (G${currentUser.gradeLevel})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1
                    )
                }
            }
        },
        actions = {
            FilledTonalIconButton(
                onClick = onOpenAiTutor,
                modifier = Modifier
                    .testTag("topbar_robo_ai_button")
                    .minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = "Open ROBO MUSIC AI",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
            TextButton(
                onClick = onToggleLanguage,
                modifier = Modifier
                    .testTag("language_toggle_button")
                    .minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Filled.Language,
                    contentDescription = "Switch Language",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (language == AppLanguage.ENGLISH) "සිංහල" else "EN",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            IconButton(
                onClick = onToggleDarkMode,
                modifier = Modifier
                    .testTag("theme_toggle_button")
                    .minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = if (darkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = "Toggle Theme"
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

@Composable
fun AiFirebaseNoticeBanner(language: AppLanguage, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = AmberContainer,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AmberPrelim.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = AmberPrelim,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = AcademyStrings.aiNoticeBanner.get(language),
                style = MaterialTheme.typography.bodySmall,
                color = ObsidianInk
            )
        }
    }
}

@Composable
fun AdFreeConservatoryPill(language: AppLanguage) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(EmeraldContainer)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.VerifiedUser,
            contentDescription = null,
            tint = EmeraldPass,
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = AcademyStrings.adFreeBadge.get(language),
            style = MaterialTheme.typography.labelSmall,
            color = EmeraldPass,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun RubricScoreBar(
    label: String,
    score: Int,
    maxScore: Int = 20
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
            Text(
                "$score / $maxScore",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (score.toFloat() / maxScore).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

/**
 * Draws a grand musical staff (Treble & Bass Clefs) and renders the currently played note!
 */
@Composable
fun MusicalStaffCanvas(
    activeKey: PianoKeySpec?,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
    val noteColor = MaterialTheme.colorScheme.secondary
    val labelColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(144.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val staffSpacing = size.height / 14f
            val trebleTop = staffSpacing * 2f
            val bassTop = staffSpacing * 8f

            // 5 Treble staff lines (E4, G4, B4, D5, F5 -> steps 2, 4, 6, 8, 10 from C4)
            for (i in 0 until 5) {
                val y = trebleTop + i * staffSpacing
                drawLine(lineColor, Offset(36f, y), Offset(size.width - 12f, y), strokeWidth = 2f)
            }
            // 5 Bass staff lines (G2, B2, D3, F3, A3 -> steps -10, -8, -6, -4, -2 from C4)
            for (i in 0 until 5) {
                val y = bassTop + i * staffSpacing
                drawLine(lineColor, Offset(36f, y), Offset(size.width - 12f, y), strokeWidth = 2f)
            }

            // Left brace bar
            drawLine(labelColor, Offset(36f, trebleTop), Offset(36f, bassTop + 4 * staffSpacing), strokeWidth = 4f)

            if (activeKey != null) {
                // Step 0 = C4 (middle C sits symmetrically between treble bottom E4=2 and bass top A3=-2)
                // Treble bottom line (step 2 = E4) is at trebleTop + 4 * staffSpacing
                // Bass top line (step -2 = A3) is at bassTop
                val middleCY = (trebleTop + 4 * staffSpacing + bassTop) / 2f
                val stepHeight = staffSpacing / 2f
                val noteY = (middleCY - activeKey.staffStepFromC4 * stepHeight)
                    .coerceIn(staffSpacing * 0.8f, size.height - staffSpacing * 0.8f)
                val noteX = size.width * 0.56f

                // Ledger line for Middle C (step 0) or high/low notes
                if (activeKey.staffStepFromC4 == 0) {
                    drawLine(noteColor, Offset(noteX - 24f, noteY), Offset(noteX + 24f, noteY), strokeWidth = 3f)
                }

                // Note head
                drawCircle(
                    color = noteColor,
                    radius = staffSpacing * 0.62f,
                    center = Offset(noteX, noteY)
                )
                // Stem
                val stemUp = activeKey.staffStepFromC4 < 6
                val stemEndY = if (stemUp) noteY - staffSpacing * 2.8f else noteY + staffSpacing * 2.8f
                val stemX = if (stemUp) noteX + staffSpacing * 0.52f else noteX - staffSpacing * 0.52f
                drawLine(noteColor, Offset(stemX, noteY), Offset(stemX, stemEndY), strokeWidth = 3.5f)
            }
        }

        Column(
            modifier = Modifier.align(Alignment.CenterStart),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text("𝄞", style = MaterialTheme.typography.headlineMedium, color = labelColor)
            Text("𝄢", style = MaterialTheme.typography.headlineMedium, color = labelColor)
        }

        if (activeKey != null) {
            Surface(
                modifier = Modifier.align(Alignment.TopEnd),
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "${activeKey.fullName} • MIDI ${activeKey.midiNumber}",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
