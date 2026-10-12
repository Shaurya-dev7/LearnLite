package com.learnlite.app.core.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Learn : Screen("learn")
    object CourseDetails : Screen("course_details/{courseId}") {
        fun createRoute(courseId: String) = "course_details/$courseId"
    }
    object LessonDetails : Screen("lesson_details/{lessonId}") {
        fun createRoute(lessonId: String) = "lesson_details/$lessonId"
    }
    object Downloads : Screen("downloads")
    object LanguageSelection : Screen("language_selection")
    object AITutor : Screen("ai_tutor")
    object VoiceAssistant : Screen("voice_assistant")
    object PackManager : Screen("pack_manager")
    object NearbySharing : Screen("nearby_sharing")
    object Settings : Screen("settings")
    object LectureSummarizer : Screen("lecture_summarizer")
    object NotesGenerator : Screen("notes_generator")
    object QuizGenerator : Screen("quiz_generator")
    object ScanSolve : Screen("scan_solve")
    object WeaknessAnalysis : Screen("weakness_analysis")
    object SmartRevision : Screen("smart_revision")
    object StudyPlanner : Screen("study_planner")
    object LearningProgress : Screen("learning_progress")
}
