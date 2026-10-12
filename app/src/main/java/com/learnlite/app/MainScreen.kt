package com.learnlite.app

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.learnlite.app.core.navigation.Screen
import com.learnlite.app.feature.ai_tutor.TutorScreen
import com.learnlite.app.feature.downloads.DownloadsScreen
import com.learnlite.app.feature.home.HomeScreen
import com.learnlite.app.feature.language.LanguageSelectionScreen
import com.learnlite.app.feature.learning.CourseDetailsScreen
import com.learnlite.app.feature.learning.LearnScreen
import com.learnlite.app.feature.learning.LessonDetailsScreen
import com.learnlite.app.feature.nearby_sharing.NearbySharingScreen
import com.learnlite.app.feature.pack_manager.PackManagerScreen
import com.learnlite.app.feature.settings.SettingsScreen
import com.learnlite.app.feature.voice_assistant.VoiceAssistantScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text("LearnLite", modifier = Modifier.padding(16.dp))
                NavigationDrawerItem(
                    label = { Text("Home") },
                    selected = currentRoute == Screen.Home.route,
                    onClick = {
                        navController.navigate(Screen.Home.route) { launchSingleTop = true }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Learn") },
                    selected = currentRoute == Screen.Learn.route,
                    onClick = {
                        navController.navigate(Screen.Learn.route) { launchSingleTop = true }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Book, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("AI Tutor") },
                    selected = currentRoute == Screen.AITutor.route,
                    onClick = {
                        navController.navigate(Screen.AITutor.route) { launchSingleTop = true }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Chat, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Voice Assistant") },
                    selected = currentRoute == Screen.VoiceAssistant.route,
                    onClick = {
                        navController.navigate(Screen.VoiceAssistant.route) { launchSingleTop = true }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Mic, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Downloads") },
                    selected = currentRoute == Screen.Downloads.route,
                    onClick = {
                        navController.navigate(Screen.Downloads.route) { launchSingleTop = true }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Download, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Language Selection") },
                    selected = currentRoute == Screen.LanguageSelection.route,
                    onClick = {
                        navController.navigate(Screen.LanguageSelection.route) { launchSingleTop = true }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Language, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Pack Manager") },
                    selected = currentRoute == Screen.PackManager.route,
                    onClick = {
                        navController.navigate(Screen.PackManager.route) { launchSingleTop = true }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Unarchive, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Nearby Sharing") },
                    selected = currentRoute == Screen.NearbySharing.route,
                    onClick = {
                        navController.navigate(Screen.NearbySharing.route) { launchSingleTop = true }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Share, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Settings") },
                    selected = currentRoute == Screen.Settings.route,
                    onClick = {
                        navController.navigate(Screen.Settings.route) { launchSingleTop = true }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Lecture Summarizer") },
                    selected = currentRoute == Screen.LectureSummarizer.route,
                    onClick = {
                        navController.navigate(Screen.LectureSummarizer.route) { launchSingleTop = true }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Book, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Notes Generator") },
                    selected = currentRoute == Screen.NotesGenerator.route,
                    onClick = {
                        navController.navigate(Screen.NotesGenerator.route) { launchSingleTop = true }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Book, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Quiz Generator") },
                    selected = currentRoute == Screen.QuizGenerator.route,
                    onClick = {
                        navController.navigate(Screen.QuizGenerator.route) { launchSingleTop = true }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Book, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Scan & Solve") },
                    selected = currentRoute == Screen.ScanSolve.route,
                    onClick = {
                        navController.navigate(Screen.ScanSolve.route) { launchSingleTop = true }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Book, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Weakness Analysis") },
                    selected = currentRoute == Screen.WeaknessAnalysis.route,
                    onClick = {
                        navController.navigate(Screen.WeaknessAnalysis.route) { launchSingleTop = true }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Smart Revision") },
                    selected = currentRoute == Screen.SmartRevision.route,
                    onClick = {
                        navController.navigate(Screen.SmartRevision.route) { launchSingleTop = true }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.School, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Study Planner") },
                    selected = currentRoute == Screen.StudyPlanner.route,
                    onClick = {
                        navController.navigate(Screen.StudyPlanner.route) { launchSingleTop = true }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Learning Progress") },
                    selected = currentRoute == Screen.LearningProgress.route,
                    onClick = {
                        navController.navigate(Screen.LearningProgress.route) { launchSingleTop = true }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Assessment, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("LearnLite") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(paddingValues)
            ) {
                composable(Screen.Home.route) { HomeScreen() }
                composable(Screen.Learn.route) {
                    LearnScreen(
                        onNavigateToCourse = { courseId ->
                            navController.navigate(Screen.CourseDetails.createRoute(courseId))
                        }
                    )
                }
                composable(Screen.CourseDetails.route) {
                    CourseDetailsScreen(
                        onNavigateToLesson = { lessonId ->
                            navController.navigate(Screen.LessonDetails.createRoute(lessonId))
                        }
                    )
                }
                composable(Screen.LessonDetails.route) {
                    LessonDetailsScreen()
                }
                composable(Screen.Downloads.route) { DownloadsScreen() }
                composable(Screen.LanguageSelection.route) { LanguageSelectionScreen() }
                composable(Screen.AITutor.route) { TutorScreen() }
                composable(Screen.VoiceAssistant.route) { VoiceAssistantScreen() }
                composable(Screen.PackManager.route) { PackManagerScreen() }
                composable(Screen.NearbySharing.route) { NearbySharingScreen() }
                composable(Screen.Settings.route) { SettingsScreen() }
                composable(Screen.LectureSummarizer.route) { com.learnlite.app.feature.ai_learning.LectureSummarizerScreen() }
                composable(Screen.NotesGenerator.route) { com.learnlite.app.feature.ai_learning.NotesGeneratorScreen() }
                composable(Screen.QuizGenerator.route) { com.learnlite.app.feature.ai_learning.QuizGeneratorScreen() }
                composable(Screen.ScanSolve.route) { com.learnlite.app.feature.ai_learning.ScanSolveScreen() }
                composable(Screen.WeaknessAnalysis.route) {
                    com.learnlite.app.feature.personalized.WeaknessAnalysisScreen(
                        onNavigateToQuiz = { navController.navigate(Screen.QuizGenerator.route) },
                        onNavigateToLesson = { navController.navigate(Screen.Learn.route) }
                    )
                }
                composable(Screen.SmartRevision.route) {
                    com.learnlite.app.feature.personalized.SmartRevisionScreen(
                        onNavigateToQuiz = { navController.navigate(Screen.QuizGenerator.route) },
                        onNavigateToLesson = { navController.navigate(Screen.Learn.route) }
                    )
                }
                composable(Screen.StudyPlanner.route) {
                    com.learnlite.app.feature.personalized.StudyPlannerScreen(
                        onNavigateToLesson = { navController.navigate(Screen.Learn.route) }
                    )
                }
                composable(Screen.LearningProgress.route) {
                    com.learnlite.app.feature.personalized.LearningProgressScreen()
                }
            }
        }
    }
}
