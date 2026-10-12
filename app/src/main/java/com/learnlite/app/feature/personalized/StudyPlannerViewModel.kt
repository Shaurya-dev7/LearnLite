package com.learnlite.app.feature.personalized

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnlite.app.domain.model.SessionPriority
import com.learnlite.app.domain.model.StudyPlanGeneratorParams
import com.learnlite.app.domain.model.StudySession
import com.learnlite.app.domain.repository.StudyPlannerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

data class DayTabItem(
    val dateString: String, // "YYYY-MM-DD"
    val dayLabel: String,   // "Mon", "Tue"
    val dayNumber: String   // "12", "13"
)

data class StudyPlannerUiState(
    val selectedDate: String = "",
    val weekDays: List<DayTabItem> = emptyList(),
    val daySessions: List<StudySession> = emptyList(),
    val totalPlannedMinutes: Int = 0,
    val completedMinutes: Int = 0,
    val isGenerateDialogVisible: Boolean = false,
    val isAddEditDialogVisible: Boolean = false,
    val editingSession: StudySession? = null,
    val sessionToDelete: StudySession? = null
)

@HiltViewModel
class StudyPlannerViewModel @Inject constructor(
    private val studyPlannerRepository: StudyPlannerRepository
) : ViewModel() {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
    private val numFormat = SimpleDateFormat("dd", Locale.getDefault())

    private val _selectedDate = MutableStateFlow(dateFormat.format(Date()))
    private val _isGenerateDialogVisible = MutableStateFlow(false)
    private val _isAddEditDialogVisible = MutableStateFlow(false)
    private val _editingSession = MutableStateFlow<StudySession?>(null)
    private val _sessionToDelete = MutableStateFlow<StudySession?>(null)

    private val weekDaysList = generateCurrentWeekDays()

    val uiState: StateFlow<StudyPlannerUiState> = combine(
        _selectedDate,
        studyPlannerRepository.getAllSessions(),
        _isGenerateDialogVisible,
        _isAddEditDialogVisible,
        _editingSession,
        _sessionToDelete
    ) { params ->
        val selectedDate = params[0] as String
        @Suppress("UNCHECKED_CAST")
        val allSessions = params[1] as List<StudySession>
        val isGenDialog = params[2] as Boolean
        val isAddDialog = params[3] as Boolean
        val editSession = params[4] as StudySession?
        val deleteSession = params[5] as StudySession?

        val daySessions = allSessions.filter { it.plannedDate == selectedDate }
        val totalMinutes = daySessions.sumOf { it.durationMinutes }
        val completedMinutes = daySessions.filter { it.isCompleted }.sumOf { it.durationMinutes }

        StudyPlannerUiState(
            selectedDate = selectedDate,
            weekDays = weekDaysList,
            daySessions = daySessions,
            totalPlannedMinutes = totalMinutes,
            completedMinutes = completedMinutes,
            isGenerateDialogVisible = isGenDialog,
            isAddEditDialogVisible = isAddDialog,
            editingSession = editSession,
            sessionToDelete = deleteSession
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StudyPlannerUiState(
            selectedDate = dateFormat.format(Date()),
            weekDays = weekDaysList
        )
    )

    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    fun toggleSessionCompletion(sessionId: String, isCompleted: Boolean) {
        viewModelScope.launch {
            studyPlannerRepository.toggleSessionCompleted(sessionId, isCompleted)
        }
    }

    fun openGeneratePlanDialog() {
        _isGenerateDialogVisible.value = true
    }

    fun dismissGeneratePlanDialog() {
        _isGenerateDialogVisible.value = false
    }

    fun openAddSessionDialog() {
        _editingSession.value = null
        _isAddEditDialogVisible.value = true
    }

    fun openEditSessionDialog(session: StudySession) {
        _editingSession.value = session
        _isAddEditDialogVisible.value = true
    }

    fun dismissAddEditDialog() {
        _isAddEditDialogVisible.value = false
        _editingSession.value = null
    }

    fun requestDeleteSession(session: StudySession) {
        _sessionToDelete.value = session
    }

    fun dismissDeleteDialog() {
        _sessionToDelete.value = null
    }

    fun confirmDeleteSession() {
        val session = _sessionToDelete.value ?: return
        viewModelScope.launch {
            studyPlannerRepository.deleteSession(session.id)
            _sessionToDelete.value = null
        }
    }

    fun saveSession(
        subject: String,
        topic: String,
        plannedDate: String,
        startTime: String,
        durationMinutes: Int,
        priority: SessionPriority
    ) {
        viewModelScope.launch {
            val session = StudySession(
                id = _editingSession.value?.id ?: UUID.randomUUID().toString(),
                subject = subject.ifBlank { "General" },
                topic = topic.ifBlank { "Study Session" },
                plannedDate = plannedDate.ifBlank { _selectedDate.value },
                startTime = startTime.ifBlank { "09:00 AM" },
                durationMinutes = durationMinutes.coerceAtLeast(10),
                priority = priority,
                isCompleted = _editingSession.value?.isCompleted ?: false,
                linkedLessonId = _editingSession.value?.linkedLessonId
            )
            studyPlannerRepository.saveSession(session)
            dismissAddEditDialog()
        }
    }

    fun generateAutoSchedule(
        dailyAvailableMinutes: Int,
        period: String,
        subjects: List<String>
    ) {
        viewModelScope.launch {
            val targetDates = weekDaysList.map { it.dateString }
            studyPlannerRepository.generateStudyPlan(
                StudyPlanGeneratorParams(
                    subjects = subjects.ifEmpty { listOf("Mathematics", "Science", "English") },
                    targetDates = targetDates,
                    dailyAvailableMinutes = dailyAvailableMinutes,
                    preferredPeriod = period
                )
            )
            _isGenerateDialogVisible.value = false
        }
    }

    private fun generateCurrentWeekDays(): List<DayTabItem> {
        val list = mutableListOf<DayTabItem>()
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)

        for (i in 0 until 7) {
            val date = cal.time
            list.add(
                DayTabItem(
                    dateString = dateFormat.format(date),
                    dayLabel = dayFormat.format(date),
                    dayNumber = numFormat.format(date)
                )
            )
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        return list
    }
}
