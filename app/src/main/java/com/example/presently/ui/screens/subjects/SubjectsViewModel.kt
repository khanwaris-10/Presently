package com.example.presently.ui.screens.subjects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.presently.data.model.ScheduledClassItem
import com.example.presently.data.model.SubjectSummary
import com.example.presently.data.repository.PresentlyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

enum class SubjectsTab { SUBJECTS, TIMETABLE }

data class SubjectsUiState(
    val selectedTab: SubjectsTab = SubjectsTab.SUBJECTS,
    val searchQuery: String = "",
    val selectedDay: Int = LocalDate.now().dayOfWeek.value,
    val todayDayOfWeek: Int = LocalDate.now().dayOfWeek.value,
    val currentMinute: Int = LocalTime.now().let { it.hour * 60 + it.minute },
    val allSubjects: List<SubjectSummary> = emptyList(),
    val filteredSubjects: List<SubjectSummary> = emptyList(),
    val weeklyTimetable: Map<Int, List<ScheduledClassItem>> = emptyMap(),
    val pendingDeleteSubject: SubjectSummary? = null
)

class SubjectsViewModel(
    private val repository: PresentlyRepository,
    initialTab: SubjectsTab = SubjectsTab.SUBJECTS
) : ViewModel() {

    private val selectedTab = MutableStateFlow(initialTab)
    private val searchQuery = MutableStateFlow("")
    private val selectedDay = MutableStateFlow(LocalDate.now().dayOfWeek.value)
    private val pendingDelete = MutableStateFlow<SubjectSummary?>(null)

    val uiState: StateFlow<SubjectsUiState> = combine(
        selectedTab,
        searchQuery,
        selectedDay,
        repository.subjectSummaries,
        repository.observeTimetableForWeek(),
        pendingDelete
    ) { values ->
        val tab = values[0] as SubjectsTab
        val query = values[1] as String
        val day = values[2] as Int
        @Suppress("UNCHECKED_CAST")
        val subjects = values[3] as List<SubjectSummary>
        @Suppress("UNCHECKED_CAST")
        val timetable = values[4] as Map<Int, List<ScheduledClassItem>>
        val deleteTarget = values[5] as SubjectSummary?

        val trimmed = query.trim()
        val filtered = if (trimmed.isEmpty()) {
            subjects
        } else {
            subjects.filter {
                it.subject.name.contains(trimmed, ignoreCase = true) ||
                    it.subject.code.contains(trimmed, ignoreCase = true)
            }
        }
        val now = LocalTime.now()
        SubjectsUiState(
            selectedTab = tab,
            searchQuery = query,
            selectedDay = day,
            todayDayOfWeek = LocalDate.now().dayOfWeek.value,
            currentMinute = now.hour * 60 + now.minute,
            allSubjects = subjects,
            filteredSubjects = filtered,
            weeklyTimetable = timetable,
            pendingDeleteSubject = deleteTarget
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SubjectsUiState(selectedTab = initialTab)
    )

    fun selectTab(tab: SubjectsTab) {
        selectedTab.value = tab
    }

    fun updateSearch(query: String) {
        searchQuery.value = query
    }

    fun selectDay(isoDayOfWeek: Int) {
        selectedDay.value = isoDayOfWeek.coerceIn(1, 7)
    }

    fun requestDelete(subject: SubjectSummary) {
        pendingDelete.value = subject
    }

    fun dismissDelete() {
        pendingDelete.value = null
    }

    fun confirmDelete() {
        val target = pendingDelete.value ?: return
        pendingDelete.value = null
        viewModelScope.launch {
            repository.deleteSubject(target.subject.id)
        }
    }

    companion object {
        fun factory(
            repository: PresentlyRepository,
            initialTab: SubjectsTab = SubjectsTab.SUBJECTS
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SubjectsViewModel(repository, initialTab) as T
            }
        }
    }
}
