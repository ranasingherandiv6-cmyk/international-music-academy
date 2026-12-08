package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.i18n.AppLanguage
import com.example.data.local.MusicBookEntity
import com.example.data.local.SongEntity
import com.example.pdf.AcademyPdfEngine
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.io.File

@Composable
fun LibraryAndPublisherScreen(
    language: AppLanguage,
    songs: List<SongEntity>,
    books: List<MusicBookEntity>,
    onPlaySongDemo: (SongEntity) -> Unit,
    onStopSongDemo: () -> Unit,
    onSaveSong: (SongEntity) -> Unit,
    onSaveBook: (MusicBookEntity) -> Unit,
    onDeleteBook: (Long) -> Unit,
    onExportBookPdf: (MusicBookEntity, (File) -> Unit) -> Unit,
    onAskAiAboutItem: (String) -> Unit
) {
    val isSi = language == AppLanguage.SINHALA
    var activeTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeTab) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                modifier = Modifier.testTag("tab_world_songs"),
                text = { Text(if (isSi) "ලෝක ගීත පුස්තකාලය" else "World Songs Library") }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                modifier = Modifier.testTag("tab_digital_books"),
                text = { Text(if (isSi) "ඩිජිටල් සංගීත පොත්" else "Digital Music Books") }
            )
        }

        when (activeTab) {
            0 -> WorldSongsTab(
                language = language,
                songs = songs,
                onPlaySongDemo = onPlaySongDemo,
                onStopSongDemo = onStopSongDemo,
                onSaveSong = onSaveSong,
                onAskAi = onAskAiAboutItem
            )
            1 -> DigitalBooksTab(
                language = language,
                books = books,
                onSaveBook = onSaveBook,
                onDeleteBook = onDeleteBook,
                onExportBookPdf = onExportBookPdf,
                onAskAi = onAskAiAboutItem
            )
        }
    }
}

@Composable
private fun WorldSongsTab(
    language: AppLanguage,
    songs: List<SongEntity>,
    onPlaySongDemo: (SongEntity) -> Unit,
    onStopSongDemo: () -> Unit,
    onSaveSong: (SongEntity) -> Unit,
    onAskAi: (String) -> Unit
) {
    val isSi = language == AppLanguage.SINHALA
    val categories = listOf("All", "English", "Sinhala", "Classical", "Pop", "Jazz", "Film", "Traditional", "Children", "Piano")
    var selectedCat by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var expandedSongId by remember { mutableStateOf<Long?>(null) }
    var showAddSong by remember { mutableStateOf(false) }

    val filtered = remember(songs, selectedCat, searchQuery) {
        songs.filter { s ->
            (selectedCat == "All" || s.category.equals(selectedCat, ignoreCase = true)) &&
                (searchQuery.isBlank() || s.title.contains(searchQuery, ignoreCase = true) || s.artistOrComposer.contains(searchQuery, ignoreCase = true))
        }
    }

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
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(if (isSi) "ගීත සොයන්න..." else "Search songs, Sinhala, Classical...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                FilledTonalIconButton(onClick = { showAddSong = true }, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Authorized Song")
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(selected = selectedCat == cat, onClick = { selectedCat = cat }, label = { Text(cat) })
                }
            }
        }

        items(filtered, key = { it.id }) { song ->
            val isExpanded = expandedSongId == song.id
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(song.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${song.artistOrComposer} • ${song.category} • ${song.difficulty}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        AssistChip(onClick = {}, label = { Text(song.licenseStatus) })
                    }

                    Text("Key: ${song.keySignature}  |  Tempo: ${song.tempoBpm} BPM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onPlaySongDemo(song) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isSi) "ශ්‍රවණ ආදර්ශනය" else "Audio Demo")
                        }
                        OutlinedButton(onClick = { onStopSongDemo() }, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Stop")
                        }
                        TextButton(onClick = { expandedSongId = if (isExpanded) null else song.id }) {
                            Text(if (isExpanded) "Hide Sheet" else "Notes & Lyrics")
                        }
                    }

                    if (isExpanded) {
                        HorizontalDivider()
                        Text("Lyrics:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(song.lyrics, style = MaterialTheme.typography.bodySmall)
                        Text("Piano Notes:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(song.pianoNotes, style = MaterialTheme.typography.bodySmall, fontFamily = JetBrainsMonoFontFamily)
                        Text("Chords:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(song.chords, style = MaterialTheme.typography.bodySmall, fontFamily = JetBrainsMonoFontFamily)
                        Text("Sheet Notation:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(song.sheetNotation, style = MaterialTheme.typography.labelSmall, fontFamily = JetBrainsMonoFontFamily)
                        Text("Practice Lesson: ${song.practiceLessonTip}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        OutlinedButton(onClick = { onAskAi("Teach me how to play ${song.title} (${song.keySignature})") }) {
                            Text("Practice with ROBO MUSIC AI")
                        }
                    }
                }
            }
        }
    }

    if (showAddSong) {
        var title by remember { mutableStateOf("") }
        var artist by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Sinhala") }
        var notes by remember { mutableStateOf("C4 D4 E4 G4 A4 G4 E4 C4") }
        var chords by remember { mutableStateOf("C - G - Am - F") }
        var lyrics by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddSong = false },
            title = { Text("Add Song to Library") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Song Title") })
                    OutlinedTextField(value = artist, onValueChange = { artist = it }, label = { Text("Composer / Artist") })
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category (English/Sinhala/Classical/Pop/Jazz)") })
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Piano Notes") })
                    OutlinedTextField(value = chords, onValueChange = { chords = it }, label = { Text("Chords") })
                    OutlinedTextField(value = lyrics, onValueChange = { lyrics = it }, label = { Text("Lyrics") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onSaveSong(
                            SongEntity(
                                title = title,
                                artistOrComposer = artist.ifBlank { "Academy Contributor" },
                                category = category,
                                difficulty = "Intermediate",
                                keySignature = "C Major",
                                tempoBpm = 96,
                                lyrics = lyrics.ifBlank { "Instrumental arrangement" },
                                pianoNotes = notes,
                                chords = chords,
                                sheetNotation = "4/4 | $notes",
                                practiceLessonTip = "Practice slowly with metronome at 80 BPM.",
                                licenseStatus = "Academy Authorized"
                            )
                        )
                        showAddSong = false
                    }
                }) { Text("Save Song") }
            },
            dismissButton = { TextButton(onClick = { showAddSong = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun DigitalBooksTab(
    language: AppLanguage,
    books: List<MusicBookEntity>,
    onSaveBook: (MusicBookEntity) -> Unit,
    onDeleteBook: (Long) -> Unit,
    onExportBookPdf: (MusicBookEntity, (File) -> Unit) -> Unit,
    onAskAi: (String) -> Unit
) {
    val context = LocalContext.current
    val isSi = language == AppLanguage.SINHALA
    var readingBook by remember { mutableStateOf<MusicBookEntity?>(null) }
    var editingBook by remember { mutableStateOf<MusicBookEntity?>(null) }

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
                        text = if (isSi) "ඩිජිටල් සංගීත පොත් ප්‍රකාශන පද්ධතිය" else "Digital Music Book Publisher",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isSi) "A4 / A5 පිටු ප්‍රමාණ, PDF බාගැනීම, මුද්‍රණය සහ සංස්කාරකය" else "Read, Author, Edit, Export A4/A5 PDF & Print",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        editingBook = MusicBookEntity(
                            title = "New Academy Music Workbook",
                            author = "Academy Author",
                            language = "EN/SI",
                            pageSize = "A4",
                            category = "Piano & Theory",
                            tableOfContents = "Ch 1: Staff Notation\nCh 2: Scales & Arpeggios\nCh 3: Model Exam Paper",
                            chaptersContent = "Write your bilingual English or සිංහල music lesson chapters here.",
                            notationSnippet = "G Major Scale: G4 A4 B4 C5 D5 E5 F#5 G5",
                            exercisesAndTheory = "Write the key signatures for G Major and F Major.",
                            qaAndModelPapers = "Q: What is a triad? A: A three-note chord stacked in thirds."
                        )
                    },
                    modifier = Modifier.testTag("create_book_btn").minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Filled.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isSi) "නව පොතක්" else "Create Book")
                }
            }
        }

        items(books, key = { it.id }) { book ->
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Image(
                        painter = painterResource(id = R.drawable.img_book_cover_art),
                        contentDescription = book.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(86.dp)
                            .height(114.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AssistChip(onClick = {}, label = { Text(book.pageSize) })
                            AssistChip(onClick = {}, label = { Text(book.language) })
                        }
                        Text(book.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${book.author} • ${book.category}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(onClick = { readingBook = book }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Text(if (isSi) "කියවන්න" else "Read")
                            }
                            OutlinedButton(onClick = { editingBook = book }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Text("Edit")
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilledTonalButton(onClick = {
                                onExportBookPdf(book) { file ->
                                    AcademyPdfEngine.shareFile(context, file, "application/pdf", "Share ${book.title}")
                                }
                            }) {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("PDF (${book.pageSize})")
                            }
                            OutlinedButton(onClick = {
                                onExportBookPdf(book) { file ->
                                    AcademyPdfEngine.printPdfFile(context, file, book.title)
                                }
                            }) {
                                Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Print")
                            }
                        }
                    }
                }
            }
        }
    }

    readingBook?.let { b ->
        AlertDialog(
            onDismissRequest = { readingBook = null },
            title = { Text("${b.title} (${b.pageSize})") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Author: ${b.author}", style = MaterialTheme.typography.labelMedium)
                    Text("TABLE OF CONTENTS", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(b.tableOfContents, style = MaterialTheme.typography.bodySmall)
                    HorizontalDivider()
                    Text("CHAPTERS & LESSONS", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(b.chaptersContent, style = MaterialTheme.typography.bodySmall)
                    HorizontalDivider()
                    Text("MUSICAL NOTATION", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(b.notationSnippet, style = MaterialTheme.typography.bodySmall, fontFamily = JetBrainsMonoFontFamily)
                    HorizontalDivider()
                    Text("EXERCISES & WORKSHEETS", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(b.exercisesAndTheory, style = MaterialTheme.typography.bodySmall)
                    HorizontalDivider()
                    Text("MODEL PAPERS & Q&A", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(b.qaAndModelPapers, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAskAi("Explain this music book: ${b.title}. Focus on: ${b.chaptersContent.take(180)}")
                    readingBook = null
                }) { Text("Explain with ROBO AI") }
            },
            dismissButton = { TextButton(onClick = { readingBook = null }) { Text("Close") } }
        )
    }

    editingBook?.let { draft ->
        var title by remember { mutableStateOf(draft.title) }
        var author by remember { mutableStateOf(draft.author) }
        var pageSize by remember { mutableStateOf(draft.pageSize) }
        var toc by remember { mutableStateOf(draft.tableOfContents) }
        var chapters by remember { mutableStateOf(draft.chaptersContent) }
        var notation by remember { mutableStateOf(draft.notationSnippet) }
        var exercises by remember { mutableStateOf(draft.exercisesAndTheory) }
        var qa by remember { mutableStateOf(draft.qaAndModelPapers) }

        AlertDialog(
            onDismissRequest = { editingBook = null },
            title = { Text("Music Book Studio Editor") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = pageSize == "A4", onClick = { pageSize = "A4" }, label = { Text("A4 Format") })
                        FilterChip(selected = pageSize == "A5", onClick = { pageSize = "A5" }, label = { Text("A5 Format") })
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Book Title") })
                    OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Author") })
                    OutlinedTextField(value = toc, onValueChange = { toc = it }, label = { Text("Table of Contents") }, minLines = 2)
                    OutlinedTextField(value = chapters, onValueChange = { chapters = it }, label = { Text("Chapters & Theory Lessons") }, minLines = 3)
                    OutlinedTextField(value = notation, onValueChange = { notation = it }, label = { Text("Music Notation") })
                    OutlinedTextField(value = exercises, onValueChange = { exercises = it }, label = { Text("Piano Exercises & Worksheets") }, minLines = 2)
                    OutlinedTextField(value = qa, onValueChange = { qa = it }, label = { Text("Q&A and Model Exam Papers") }, minLines = 2)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveBook(
                        draft.copy(
                            title = title,
                            author = author,
                            pageSize = pageSize,
                            tableOfContents = toc,
                            chaptersContent = chapters,
                            notationSnippet = notation,
                            exercisesAndTheory = exercises,
                            qaAndModelPapers = qa
                        )
                    )
                    editingBook = null
                }) { Text("Publish Book") }
            },
            dismissButton = { TextButton(onClick = { editingBook = null }) { Text("Cancel") } }
        )
    }
}
