package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.i18n.AcademyStrings
import com.example.core.i18n.AppLanguage
import com.example.ui.components.AcademyTopBar
import com.example.ui.components.RoboMusicAiSheet
import com.example.ui.screens.*
import com.example.ui.theme.MusicAcademyTheme
import com.example.ui.viewmodel.AcademyViewModel
import com.example.ui.viewmodel.ActionBannerState

private data class NavDestination(
    val route: String,
    val labelEn: String,
    val labelSi: String,
    val icon: ImageVector
)

@Composable
fun MusicAcademyApp(viewModel: AcademyViewModel) {
    val language by viewModel.language.collectAsStateWithLifecycle()
    val darkMode by viewModel.darkMode.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val enrollments by viewModel.enrollments.collectAsStateWithLifecycle()
    val examBoards by viewModel.examBoards.collectAsStateWithLifecycle()
    val registrations by viewModel.examRegistrations.collectAsStateWithLifecycle()
    val submissions by viewModel.practicalSubmissions.collectAsStateWithLifecycle()
    val zoomSessions by viewModel.zoomSessions.collectAsStateWithLifecycle()
    val songs by viewModel.songs.collectAsStateWithLifecycle()
    val books by viewModel.books.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    val activePianoKey by viewModel.activePianoKey.collectAsStateWithLifecycle()
    val selectedTimbre by viewModel.selectedTimbre.collectAsStateWithLifecycle()
    val connectedMidiDevices by viewModel.audioEngine.connectedMidiDevices.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isAiThinking by viewModel.isAiThinking.collectAsStateWithLifecycle()
    val isGradingVideo by viewModel.isGradingVideo.collectAsStateWithLifecycle()
    val bannerState by viewModel.bannerState.collectAsStateWithLifecycle()

    var showRoboAiSheet by remember { mutableStateOf(false) }
    var aiPrefillPrompt by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(bannerState) {
        when (val s = bannerState) {
            is ActionBannerState.Success -> {
                snackbarHostState.showSnackbar(s.message)
                viewModel.clearBanner()
            }
            is ActionBannerState.Error -> {
                snackbarHostState.showSnackbar(s.message)
                viewModel.clearBanner()
            }
            ActionBannerState.Idle -> Unit
        }
    }

    val destinations = remember {
        listOf(
            NavDestination("home", AcademyStrings.navHome.en, AcademyStrings.navHome.si, Icons.Filled.Home),
            NavDestination("courses", AcademyStrings.navLearn.en, AcademyStrings.navLearn.si, Icons.Filled.MenuBook),
            NavDestination("piano", AcademyStrings.navPiano.en, AcademyStrings.navPiano.si, Icons.Filled.Piano),
            NavDestination("exams", AcademyStrings.navExams.en, AcademyStrings.navExams.si, Icons.Filled.School),
            NavDestination("library", AcademyStrings.navLibrary.en, AcademyStrings.navLibrary.si, Icons.AutoMirrored.Filled.LibraryBooks),
            NavDestination("portal", AcademyStrings.navPortal.en, AcademyStrings.navPortal.si, Icons.Filled.ManageAccounts)
        )
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "home"

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current

    MusicAcademyTheme(
        darkTheme = darkMode,
        isSinhala = language == AppLanguage.SINHALA
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    AcademyTopBar(
                        title = AcademyStrings.academyTitle.get(language),
                        language = language,
                        darkMode = darkMode,
                        currentUser = currentUser,
                        onToggleLanguage = viewModel::toggleLanguage,
                        onToggleDarkMode = { viewModel.setDarkMode(!darkMode) },
                        onOpenAiTutor = {
                            aiPrefillPrompt = ""
                            showRoboAiSheet = true
                        }
                    )
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar {
                            destinations.forEach { dest ->
                                val label = if (language == AppLanguage.SINHALA) dest.labelSi else dest.labelEn
                                NavigationBarItem(
                                    selected = currentRoute == dest.route,
                                    onClick = { navigateTo(dest.route) },
                                    icon = { Icon(dest.icon, contentDescription = label) },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (settings?.aiTutorEnabled != false) {
                        ExtendedFloatingActionButton(
                            onClick = {
                                aiPrefillPrompt = ""
                                showRoboAiSheet = true
                            },
                            icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = "ROBO MUSIC AI") },
                            text = { Text("ROBO AI") },
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.testTag("fab_robo_ai")
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail {
                            destinations.forEach { dest ->
                                val label = if (language == AppLanguage.SINHALA) dest.labelSi else dest.labelEn
                                NavigationRailItem(
                                    selected = currentRoute == dest.route,
                                    onClick = { navigateTo(dest.route) },
                                    icon = { Icon(dest.icon, contentDescription = label) },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("rail_${dest.route}")
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = "home"
                        ) {
                            composable("home") {
                                HomeScreen(
                                    language = language,
                                    settings = settings,
                                    currentUser = currentUser,
                                    courses = courses,
                                    enrollments = enrollments,
                                    examBoards = examBoards,
                                    submissions = submissions,
                                    messages = messages,
                                    onNavigateToCourses = { navigateTo("courses") },
                                    onNavigateToPiano = { navigateTo("piano") },
                                    onNavigateToExams = { navigateTo("exams") },
                                    onNavigateToLibrary = { navigateTo("library") },
                                    onNavigateToPortal = { navigateTo("portal") },
                                    onOpenRoboAi = {
                                        aiPrefillPrompt = ""
                                        showRoboAiSheet = true
                                    }
                                )
                            }
                            composable("courses") {
                                AcademyCoursesScreen(
                                    language = language,
                                    courses = courses,
                                    enrollments = enrollments,
                                    currentUserId = currentUser?.id ?: 1L,
                                    onEnroll = viewModel::enrollInCourse,
                                    onAdvanceLesson = viewModel::advanceLesson,
                                    onAskAiAboutCourse = { c ->
                                        aiPrefillPrompt = "Guide me on ${c.titleEn} (${c.syllabusBoard} ${c.gradeRange})"
                                        showRoboAiSheet = true
                                    }
                                )
                            }
                            composable("piano") {
                                PianoLearningScreen(
                                    language = language,
                                    activeKey = activePianoKey,
                                    selectedTimbre = selectedTimbre,
                                    midiSupported = viewModel.audioEngine.midiSupported,
                                    connectedMidiDevices = connectedMidiDevices,
                                    onSelectTimbre = viewModel::setTimbre,
                                    onPlayKey = viewModel::playPianoKey,
                                    onPlayChord = viewModel::playChordByMidis,
                                    onPlaySequence = { notes, bpm ->
                                        viewModel.audioEngine.playNoteSequence(notes, bpm, selectedTimbre)
                                    },
                                    onRefreshMidi = { viewModel.audioEngine.refreshMidiDevices(context) },
                                    onAskAiPiano = { q ->
                                        aiPrefillPrompt = q
                                        showRoboAiSheet = true
                                    }
                                )
                            }
                            composable("exams") {
                                ExamCenterScreen(
                                    language = language,
                                    currentUser = currentUser,
                                    boards = examBoards,
                                    registrations = registrations,
                                    submissions = submissions,
                                    zoomSessions = zoomSessions,
                                    isGradingVideo = isGradingVideo,
                                    onRegisterExam = viewModel::registerForExam,
                                    onMarkRegistrationPaid = viewModel::markRegistrationPaid,
                                    onSubmitPracticalVideo = viewModel::submitPracticalVideoForAiPreCheck,
                                    onTeacherMarkSubmission = viewModel::submitTeacherMarking,
                                    onExaminerApproveSubmission = viewModel::approveByExaminer,
                                    onExportCertificatePdf = viewModel::exportCertificateToPdf,
                                    onCreateZoomSession = viewModel::createZoomSession,
                                    onBookZoomSession = viewModel::bookZoomSession,
                                    onMarkZoomSession = viewModel::markZoomSession
                                )
                            }
                            composable("library") {
                                LibraryAndPublisherScreen(
                                    language = language,
                                    songs = songs,
                                    books = books,
                                    onPlaySongDemo = viewModel::playSongDemo,
                                    onStopSongDemo = viewModel::stopSongDemo,
                                    onSaveSong = viewModel::saveSong,
                                    onSaveBook = viewModel::saveBook,
                                    onDeleteBook = viewModel::deleteBook,
                                    onExportBookPdf = viewModel::exportBookToPdf,
                                    onAskAiAboutItem = { q ->
                                        aiPrefillPrompt = q
                                        showRoboAiSheet = true
                                    }
                                )
                            }
                            composable("portal") {
                                RolePortalAndAdminScreen(
                                    language = language,
                                    currentUser = currentUser,
                                    allUsers = allUsers,
                                    courses = courses,
                                    registrations = registrations,
                                    submissions = submissions,
                                    books = books,
                                    songs = songs,
                                    messages = messages,
                                    settings = settings,
                                    onSignIn = viewModel::signInWithEmail,
                                    onRegister = viewModel::registerAccount,
                                    onSwitchAccount = viewModel::switchDemoAccount,
                                    onToggleUserActive = viewModel::toggleUserActive,
                                    onDeleteUser = viewModel::deleteUser,
                                    onSaveCourse = viewModel::saveCourse,
                                    onDeleteCourse = viewModel::deleteCourse,
                                    onMarkExamPaid = viewModel::markRegistrationPaid,
                                    onSendMessage = viewModel::sendMessage,
                                    onMarkMessageRead = viewModel::markMessageRead,
                                    onSaveAdminSettings = viewModel::updateAdminSettings,
                                    onCreateBackup = viewModel::createAdminBackup
                                )
                            }
                        }
                    }
                }
            }

            if (showRoboAiSheet) {
                RoboMusicAiSheet(
                    language = language,
                    currentUser = currentUser,
                    messages = chatMessages,
                    isThinking = isAiThinking,
                    initialPrompt = aiPrefillPrompt,
                    onSendPrompt = viewModel::askRoboMusicAi,
                    onDismiss = { showRoboAiSheet = false }
                )
            }
        }
    }
}
