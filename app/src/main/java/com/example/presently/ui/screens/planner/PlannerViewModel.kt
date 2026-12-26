package com.example.presently.ui.screens.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.presently.data.local.entity.AssignmentEntity
import com.example.presently.data.local.entity.ExamEntity
import com.example.presently.data.model.AssignmentItem
import com.example.presently.data.model.ExamItem
import com.example.presently.data.model.PlannerMath
import com.example.presently.data.model.SavePlannerResult
import com.example.presently.data.model.SubjectSummary
import com.example.presently.data.repository.PresentlyRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZonedDateTime

enum class PlannerTab { EXAMS, ASSIGNMENTS }
enum class ExamFilter { UPCOMING, ALL, PAST }
enum class AssignmentFilter { PENDING, OVERDUE, COMPLETED, ALL }

data class ExamEditorState(
    val id: Long = 0L,
    val subjectId: Long? = null,
    val title: String = "",
    val date: LocalDate = LocalDate.now(),
    val timeMinute: Int = 9 * 60,
    val room: String = "",
    val notes: String = "",
    val reminderEnabled: Boolean = true,
    val reminderDaysBefore: Int = 1,
    val errorMessage: String? = null,
    val isSaving: Boolean = false
) {
    val isEditing: Boolean get() = id > 0L
}

data class AssignmentEditorState(
    val id: Long = 0L,
    val subjectId: Long? = null,
    val title: String = "",
    val dueDate: LocalDate = LocalDate.now(),
    val dueTimeMinute: Int = 18 * 60,
    val notes: String = "",
    val isCompleted: Boolean = false,
    val reminderEnabled: Boolean = true,
    val reminderDaysBefore: Int = 1,
    val errorMessage: String? = null,
    val isSaving: Boolean = false
) {
    val isEditing: Boolean get() = id > 0L
}

sealed interface PendingPlannerDelete {
    data class Exam(val exam: ExamEntity) : PendingPlannerDelete
    data class Assignment(val assignment: AssignmentEntity) : PendingPlannerDelete
}

data class PlannerUiState(
    val selectedTab: PlannerTab = PlannerTab.EXAMS,
    val subjects: List<SubjectSummary> = emptyList(),
    // Exams
    val examFilter: ExamFilter = ExamFilter.UPCOMING,
    val allExams: List<ExamItem> = emptyList(),
    val filteredExams: List<ExamItem> = emptyList(),
    val nextExam: ExamItem? = null,
    val upcomingExamCount: Int = 0,
    val pastExamCount: Int = 0,
    // Assignments
    val assignmentFilter: AssignmentFilter = AssignmentFilter.PENDING,
    val allAssignments: List<AssignmentItem> = emptyList(),
    val filteredAssignments: List<AssignmentItem> = emptyList(),
    val pendingCount: Int = 0,
    val overdueCount: Int = 0,
    val completedCount: Int = 0,
    // Dialogs
    val examEditor: ExamEditorState? = null,
    val assignmentEditor: AssignmentEditorState? = null,
    val pendingDelete: PendingPlannerDelete? = null
)

private data class PlannerLocalState(
    val selectedTab: PlannerTab = PlannerTab.EXAMS,
    val examFilter: ExamFilter = ExamFilter.UPCOMING,
    val assignmentFilter: AssignmentFilter = AssignmentFilter.PENDING,
    val examEditor: ExamEditorState? = null,
    val assignmentEditor: AssignmentEditorState? = null,
    val pendingDelete: PendingPlannerDelete? = null
)

class PlannerViewModel(
    private val repository: PresentlyRepository
) : ViewModel() {

    private val localState = MutableStateFlow(PlannerLocalState())
    private val clockTicker = flow {
        while (true) {
            emit(ZonedDateTime.now())
            delay(60_000L)
        }
    }

    val uiState: StateFlow<PlannerUiState> = combine(
        localState,
        repository.subjectSummaries,
        repository.allExams,
        repository.allAssignments,
        clockTicker
    ) { local, subjects, exams, assignments, now ->
        val subjectMap = subjects.associateBy { it.subject.id }

        val examItems = exams.map { exam ->
            val subj = exam.subjectId?.let { subjectMap[it]?.subject }
            val isPast = PlannerMath.isEventPast(exam.date, exam.timeMinute, now)
            ExamItem(
                exam = exam,
                subjectName = subj?.name,
                subjectColorHex = subj?.colorHex,
                daysRemaining = PlannerMath.daysUntil(exam.date, now.toLocalDate()),
                isPast = isPast,
                countdownLabel = PlannerMath.formatCountdown(exam.date, exam.timeMinute, now, pastLabel = "Earlier today")
            )
        }
        val upcomingExams = examItems.filter { !it.isPast }
            .sortedWith(compareBy({ it.exam.date }, { it.exam.timeMinute }))
        val pastExams = examItems.filter { it.isPast }
            .sortedWith(compareByDescending<ExamItem> { it.exam.date }.thenByDescending { it.exam.timeMinute })

        val filteredExams = when (local.examFilter) {
            ExamFilter.UPCOMING -> upcomingExams
            ExamFilter.PAST -> pastExams
            ExamFilter.ALL -> upcomingExams + pastExams
        }

        val assignmentItems = assignments.map { a ->
            val subj = a.subjectId?.let { subjectMap[it]?.subject }
            val isOverdue = !a.isCompleted && PlannerMath.isEventPast(a.dueDate, a.dueTimeMinute, now)
            AssignmentItem(
                assignment = a,
                subjectName = subj?.name,
                subjectColorHex = subj?.colorHex,
                daysRemaining = PlannerMath.daysUntil(a.dueDate, now.toLocalDate()),
                isOverdue = isOverdue,
                countdownLabel = if (a.isCompleted) {
                    "Completed"
                } else {
                    PlannerMath.formatCountdown(a.dueDate, a.dueTimeMinute, now, pastLabel = "Overdue")
                }
            )
        }
        val pendingItems = assignmentItems.filter { !it.assignment.isCompleted }
            .sortedWith(compareBy({ it.assignment.dueDate }, { it.assignment.dueTimeMinute }))
        val overdueItems = pendingItems.filter { it.isOverdue }
        val completedItems = assignmentItems.filter { it.assignment.isCompleted }
            .sortedWith(compareByDescending<AssignmentItem> { it.assignment.dueDate }.thenByDescending { it.assignment.dueTimeMinute })

        val filteredAssignments = when (local.assignmentFilter) {
            AssignmentFilter.PENDING -> pendingItems
            AssignmentFilter.OVERDUE -> overdueItems
            AssignmentFilter.COMPLETED -> completedItems
            AssignmentFilter.ALL -> pendingItems + completedItems
        }

        PlannerUiState(
            selectedTab = local.selectedTab,
            subjects = subjects,
            examFilter = local.examFilter,
            allExams = examItems,
            filteredExams = filteredExams,
            nextExam = upcomingExams.firstOrNull(),
            upcomingExamCount = upcomingExams.size,
            pastExamCount = pastExams.size,
            assignmentFilter = local.assignmentFilter,
            allAssignments = assignmentItems,
            filteredAssignments = filteredAssignments,
            pendingCount = pendingItems.size,
            overdueCount = overdueItems.size,
            completedCount = completedItems.size,
            examEditor = local.examEditor,
            assignmentEditor = local.assignmentEditor,
            pendingDelete = local.pendingDelete
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlannerUiState()
    )

    fun selectTab(tab: PlannerTab) {
        localState.update { it.copy(selectedTab = tab) }
    }

    fun selectExamFilter(filter: ExamFilter) {
        localState.update { it.copy(examFilter = filter) }
    }

    fun selectAssignmentFilter(filter: AssignmentFilter) {
        localState.update { it.copy(assignmentFilter = filter) }
    }

    // Exam editor
    fun openAddExam() {
        localState.update { it.copy(examEditor = ExamEditorState()) }
    }

    fun openEditExam(exam: ExamEntity) {
        val date = runCatching { LocalDate.parse(exam.date) }.getOrElse { LocalDate.now() }
        localState.update {
            it.copy(
                examEditor = ExamEditorState(
                    id = exam.id,
                    subjectId = exam.subjectId,
                    title = exam.title,
                    date = date,
                    timeMinute = exam.timeMinute,
                    room = exam.room,
                    notes = exam.notes,
                    reminderEnabled = exam.reminderEnabled,
                    reminderDaysBefore = exam.reminderDaysBefore
                )
            )
        }
    }

    fun dismissExamEditor() {
        localState.update { it.copy(examEditor = null) }
    }

    fun updateExamEditor(transform: (ExamEditorState) -> ExamEditorState) {
        localState.update { state ->
            state.copy(examEditor = state.examEditor?.let { transform(it).copy(errorMessage = null) })
        }
    }

    fun saveExam() {
        val editor = localState.value.examEditor ?: return
        if (editor.isSaving) return
        val error = PlannerMath.validateExamInput(
            editor.title, editor.timeMinute, editor.room, editor.notes, editor.reminderDaysBefore
        ) ?: if (!editor.isEditing && editor.date.isBefore(LocalDate.now())) {
            "Please choose today or a future date for a new exam."
        } else {
            null
        }
        if (error != null) {
            localState.update { it.copy(examEditor = editor.copy(errorMessage = error)) }
            return
        }
        localState.update { it.copy(examEditor = editor.copy(isSaving = true, errorMessage = null)) }
        viewModelScope.launch {
            when (
                val res = repository.saveExam(
                    id = editor.id,
                    subjectId = editor.subjectId,
                    title = editor.title,
                    date = editor.date,
                    timeMinute = editor.timeMinute,
                    room = editor.room,
                    notes = editor.notes,
                    reminderEnabled = editor.reminderEnabled,
                    reminderDaysBefore = editor.reminderDaysBefore
                )
            ) {
                is SavePlannerResult.Success -> localState.update { it.copy(examEditor = null) }
                is SavePlannerResult.ValidationError -> localState.update {
                    it.copy(examEditor = editor.copy(isSaving = false, errorMessage = res.message))
                }
            }
        }
    }

    // Assignment editor
    fun openAddAssignment() {
        localState.update { it.copy(assignmentEditor = AssignmentEditorState()) }
    }

    fun openEditAssignment(assignment: AssignmentEntity) {
        val dueDate = runCatching { LocalDate.parse(assignment.dueDate) }.getOrElse { LocalDate.now() }
        localState.update {
            it.copy(
                assignmentEditor = AssignmentEditorState(
                    id = assignment.id,
                    subjectId = assignment.subjectId,
                    title = assignment.title,
                    dueDate = dueDate,
                    dueTimeMinute = assignment.dueTimeMinute,
                    notes = assignment.notes,
                    isCompleted = assignment.isCompleted,
                    reminderEnabled = assignment.reminderEnabled,
                    reminderDaysBefore = assignment.reminderDaysBefore
                )
            )
        }
    }

    fun dismissAssignmentEditor() {
        localState.update { it.copy(assignmentEditor = null) }
    }

    fun updateAssignmentEditor(transform: (AssignmentEditorState) -> AssignmentEditorState) {
        localState.update { state ->
            state.copy(assignmentEditor = state.assignmentEditor?.let { transform(it).copy(errorMessage = null) })
        }
    }

    fun saveAssignment() {
        val editor = localState.value.assignmentEditor ?: return
        if (editor.isSaving) return
        val error = PlannerMath.validateAssignmentInput(
            editor.title, editor.dueTimeMinute, editor.notes, editor.reminderDaysBefore
        ) ?: if (!editor.isEditing && editor.dueDate.isBefore(LocalDate.now())) {
            "Please choose today or a future due date for a new assignment."
        } else {
            null
        }
        if (error != null) {
            localState.update { it.copy(assignmentEditor = editor.copy(errorMessage = error)) }
            return
        }
        localState.update { it.copy(assignmentEditor = editor.copy(isSaving = true, errorMessage = null)) }
        viewModelScope.launch {
            when (
                val res = repository.saveAssignment(
                    id = editor.id,
                    subjectId = editor.subjectId,
                    title = editor.title,
                    dueDate = editor.dueDate,
                    dueTimeMinute = editor.dueTimeMinute,
                    notes = editor.notes,
                    isCompleted = editor.isCompleted,
                    reminderEnabled = editor.reminderEnabled,
                    reminderDaysBefore = editor.reminderDaysBefore
                )
            ) {
                is SavePlannerResult.Success -> localState.update { it.copy(assignmentEditor = null) }
                is SavePlannerResult.ValidationError -> localState.update {
                    it.copy(assignmentEditor = editor.copy(isSaving = false, errorMessage = res.message))
                }
            }
        }
    }

    fun toggleAssignmentCompleted(assignment: AssignmentEntity) {
        viewModelScope.launch {
            repository.setAssignmentCompleted(assignment.id, !assignment.isCompleted)
        }
    }

    // Delete confirmation
    fun requestDeleteExam(exam: ExamEntity) {
        localState.update { it.copy(pendingDelete = PendingPlannerDelete.Exam(exam)) }
    }

    fun requestDeleteAssignment(assignment: AssignmentEntity) {
        localState.update { it.copy(pendingDelete = PendingPlannerDelete.Assignment(assignment)) }
    }

    fun dismissDelete() {
        localState.update { it.copy(pendingDelete = null) }
    }

    fun confirmDelete() {
        val pending = localState.value.pendingDelete ?: return
        localState.update { it.copy(pendingDelete = null) }
        viewModelScope.launch {
            when (pending) {
                is PendingPlannerDelete.Exam -> repository.deleteExam(pending.exam.id)
                is PendingPlannerDelete.Assignment -> repository.deleteAssignment(pending.assignment.id)
            }
        }
    }

    companion object {
        fun factory(repository: PresentlyRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PlannerViewModel(repository) as T
                }
            }
    }
}
