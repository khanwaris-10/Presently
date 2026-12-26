package com.example.presently.ui.screens.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.presently.data.local.entity.AppSettingsEntity
import com.example.presently.data.local.entity.AttendanceRecordEntity
import com.example.presently.data.local.entity.AttendanceStatus
import com.example.presently.data.local.entity.ClassScheduleEntity
import com.example.presently.data.local.entity.HolidayEntity
import com.example.presently.data.local.entity.SubjectEntity
import com.example.presently.data.local.entity.TestMarkEntity
import com.example.presently.data.model.AttendanceStats
import com.example.presently.data.model.MarksMath
import com.example.presently.data.model.SaveMarkResult
import com.example.presently.data.model.SubjectMarksSummary
import com.example.presently.data.model.SubjectSummary
import com.example.presently.data.repository.PresentlyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

enum class InsightsTab { CALENDAR, BUNK, MARKS }

data class DayCellInfo(
    val date: LocalDate,
    val isHoliday: Boolean,
    val hasPresent: Boolean,
    val hasAbsent: Boolean,
    val hasCancelled: Boolean
) {
    val hasAnyStatus: Boolean get() = isHoliday || hasPresent || hasAbsent || hasCancelled
}

data class CalendarDayEntry(
    val key: String,
    val subject: SubjectEntity,
    val schedule: ClassScheduleEntity?,
    val record: AttendanceRecordEntity?,
    val startMinute: Int,
    val endMinute: Int?,
    val room: String
) {
    val status: AttendanceStatus? get() = record?.status
}

data class MarkEditorState(
    val id: Long = 0L,
    val subjectId: Long = 0L,
    val title: String = "",
    val obtainedText: String = "",
    val maxText: String = "100",
    val date: LocalDate = LocalDate.now(),
    val notes: String = "",
    val errorMessage: String? = null,
    val isSaving: Boolean = false
) {
    val isEditing: Boolean get() = id > 0L
    val livePreviewPercent: Float?
        get() {
            val obs = obtainedText.trim().toDoubleOrNull() ?: return null
            val max = maxText.trim().toDoubleOrNull() ?: return null
            if (max <= 0.0 || obs < 0.0 || obs > max) return null
            return MarksMath.percentage(obs, max)
        }
}

data class InsightsUiState(
    val selectedTab: InsightsTab = InsightsTab.CALENDAR,
    val subjects: List<SubjectSummary> = emptyList(),
    val defaultTargetPercent: Int = 75,
    // Calendar
    val currentMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val calendarSubjectId: Long? = null,
    val dayCells: Map<LocalDate, DayCellInfo> = emptyMap(),
    val monthStats: AttendanceStats = AttendanceStats(0, 0, 0, 75),
    val monthHolidayCount: Int = 0,
    val selectedDayEntries: List<CalendarDayEntry> = emptyList(),
    val selectedDayHoliday: HolidayEntity? = null,
    // Bunk calculator
    val bunkSubjectId: Long? = null,
    val bunkTargetPercent: Int = 75,
    val bunkStats: AttendanceStats = AttendanceStats(0, 0, 0, 75),
    val whatIfAttend: Int = 0,
    val whatIfSkip: Int = 0,
    // Marks
    val marksSubjectFilterId: Long? = null,
    val subjectMarksSummaries: List<SubjectMarksSummary> = emptyList(),
    val overallMarksObtained: Double = 0.0,
    val overallMarksMax: Double = 0.0,
    val overallMarksCount: Int = 0,
    val markEditor: MarkEditorState? = null,
    val pendingDeleteMark: TestMarkEntity? = null,
    val targetSavedToast: Boolean = false
) {
    val overallMarksPercent: Float?
        get() = if (overallMarksMax <= 0.0) null else MarksMath.percentage(overallMarksObtained, overallMarksMax)
}

private data class InsightsLocalState(
    val selectedTab: InsightsTab = InsightsTab.CALENDAR,
    val currentMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val calendarSubjectId: Long? = null,
    val bunkSubjectId: Long? = null,
    val bunkTargetOverride: Int? = null,
    val whatIfAttend: Int = 0,
    val whatIfSkip: Int = 0,
    val marksSubjectFilterId: Long? = null,
    val markEditor: MarkEditorState? = null,
    val pendingDeleteMark: TestMarkEntity? = null,
    val targetSavedToast: Boolean = false
)

class InsightsViewModel(
    private val repository: PresentlyRepository,
    initialTab: InsightsTab = InsightsTab.CALENDAR
) : ViewModel() {

    private val localState = MutableStateFlow(InsightsLocalState(selectedTab = initialTab))

    val uiState: StateFlow<InsightsUiState> = combine(
        localState,
        repository.subjectSummaries,
        repository.allRecords,
        repository.allHolidays,
        repository.settings,
        repository.subjectMarksSummaries
    ) { values ->
        val local = values[0] as InsightsLocalState
        @Suppress("UNCHECKED_CAST")
        val subjects = values[1] as List<SubjectSummary>
        @Suppress("UNCHECKED_CAST")
        val allRecords = values[2] as List<AttendanceRecordEntity>
        @Suppress("UNCHECKED_CAST")
        val holidays = values[3] as List<HolidayEntity>
        val settings = values[4] as AppSettingsEntity
        @Suppress("UNCHECKED_CAST")
        val marksSummaries = values[5] as List<SubjectMarksSummary>

        val defaultTarget = settings.targetAttendancePercent
        val holidayMap = holidays.associateBy { it.date }
        val subjectMap = subjects.associateBy { it.subject.id }

        // Calendar calculations
        val validCalendarSubjectId = local.calendarSubjectId?.takeIf { it in subjectMap }
        val filteredRecords = if (validCalendarSubjectId != null) {
            allRecords.filter { it.subjectId == validCalendarSubjectId }
        } else {
            allRecords
        }
        val recordsByDate = filteredRecords.groupBy { it.date }
        val dayCells = mutableMapOf<LocalDate, DayCellInfo>()
        var monthAttended = 0
        var monthAbsent = 0
        var monthCancelled = 0
        var monthHolidays = 0

        for (day in 1..local.currentMonth.lengthOfMonth()) {
            val date = local.currentMonth.atDay(day)
            val dateStr = date.toString()
            val isHoliday = dateStr in holidayMap
            val dayRecs = recordsByDate[dateStr].orEmpty()
            if (isHoliday) {
                monthHolidays++
            } else {
                monthAttended += dayRecs.count { it.status == AttendanceStatus.PRESENT }
                monthAbsent += dayRecs.count { it.status == AttendanceStatus.ABSENT }
                monthCancelled += dayRecs.count { it.status == AttendanceStatus.CANCELLED }
            }
            dayCells[date] = DayCellInfo(
                date = date,
                isHoliday = isHoliday,
                hasPresent = !isHoliday && dayRecs.any { it.status == AttendanceStatus.PRESENT },
                hasAbsent = !isHoliday && dayRecs.any { it.status == AttendanceStatus.ABSENT },
                hasCancelled = !isHoliday && dayRecs.any { it.status == AttendanceStatus.CANCELLED }
            )
        }

        val selectedDateStr = local.selectedDate.toString()
        val selectedDayEntries = buildDayEntries(
            date = local.selectedDate,
            subjectFilterId = validCalendarSubjectId,
            subjects = subjects,
            dayRecords = recordsByDate[selectedDateStr].orEmpty()
        )
        val calTarget = validCalendarSubjectId?.let { subjectMap[it]?.stats?.targetPercent } ?: defaultTarget

        // Bunk calculator
        val validBunkSubjectId = local.bunkSubjectId?.takeIf { it in subjectMap }
        val bunkTarget = (local.bunkTargetOverride ?: defaultTarget).coerceIn(50, 100)
        val bunkBaseRecords = (if (validBunkSubjectId != null) {
            allRecords.filter { it.subjectId == validBunkSubjectId }
        } else {
            allRecords
        }).filter { it.date !in holidayMap }
        val bunkStats = AttendanceStats(
            attended = bunkBaseRecords.count { it.status == AttendanceStatus.PRESENT },
            absent = bunkBaseRecords.count { it.status == AttendanceStatus.ABSENT },
            cancelled = bunkBaseRecords.count { it.status == AttendanceStatus.CANCELLED },
            targetPercent = bunkTarget
        )

        // Marks summaries
        val validMarksFilter = local.marksSubjectFilterId?.takeIf { id ->
            marksSummaries.any { it.subjectId == id }
        }
        val activeMarksSummaries = if (validMarksFilter != null) {
            marksSummaries.filter { it.subjectId == validMarksFilter }
        } else {
            marksSummaries
        }
        val allActiveMarks = activeMarksSummaries.flatMap { it.marks }

        InsightsUiState(
            selectedTab = local.selectedTab,
            subjects = subjects,
            defaultTargetPercent = defaultTarget,
            currentMonth = local.currentMonth,
            selectedDate = local.selectedDate,
            calendarSubjectId = validCalendarSubjectId,
            dayCells = dayCells,
            monthStats = AttendanceStats(monthAttended, monthAbsent, monthCancelled, calTarget),
            monthHolidayCount = monthHolidays,
            selectedDayEntries = selectedDayEntries,
            selectedDayHoliday = holidayMap[selectedDateStr],
            bunkSubjectId = validBunkSubjectId,
            bunkTargetPercent = bunkTarget,
            bunkStats = bunkStats,
            whatIfAttend = local.whatIfAttend,
            whatIfSkip = local.whatIfSkip,
            marksSubjectFilterId = validMarksFilter,
            subjectMarksSummaries = marksSummaries,
            overallMarksObtained = allActiveMarks.sumOf { it.obtainedMarks },
            overallMarksMax = allActiveMarks.sumOf { it.maxMarks },
            overallMarksCount = allActiveMarks.size,
            markEditor = local.markEditor,
            pendingDeleteMark = local.pendingDeleteMark,
            targetSavedToast = local.targetSavedToast
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InsightsUiState(selectedTab = initialTab)
    )

    private fun buildDayEntries(
        date: LocalDate,
        subjectFilterId: Long?,
        subjects: List<SubjectSummary>,
        dayRecords: List<AttendanceRecordEntity>
    ): List<CalendarDayEntry> {
        val isoDay = date.dayOfWeek.value
        val matchedRecordIds = mutableSetOf<Long>()
        val entries = mutableListOf<CalendarDayEntry>()

        subjects
            .filter { subjectFilterId == null || it.subject.id == subjectFilterId }
            .forEach { summary ->
                summary.schedules
                    .filter { it.dayOfWeek == isoDay }
                    .forEach { schedule ->
                        val rec = dayRecords.firstOrNull { it.scheduleId == schedule.id }
                        if (rec != null) matchedRecordIds += rec.id
                        entries += CalendarDayEntry(
                            key = "sched_${schedule.id}",
                            subject = summary.subject,
                            schedule = schedule,
                            record = rec,
                            startMinute = schedule.startMinute,
                            endMinute = schedule.endMinute,
                            room = schedule.room
                        )
                    }
            }

        val subjectById = subjects.associateBy { it.subject.id }
        dayRecords
            .filter { it.id !in matchedRecordIds }
            .forEach { rec ->
                val summary = subjectById[rec.subjectId] ?: return@forEach
                entries += CalendarDayEntry(
                    key = "rec_${rec.id}",
                    subject = summary.subject,
                    schedule = null,
                    record = rec,
                    startMinute = rec.startMinute,
                    endMinute = null,
                    room = ""
                )
            }

        return entries.sortedWith(compareBy({ it.startMinute }, { it.subject.name }))
    }

    // Tab switching
    fun selectTab(tab: InsightsTab) {
        localState.update { it.copy(selectedTab = tab, targetSavedToast = false) }
    }

    // Calendar actions
    fun selectCalendarSubject(subjectId: Long?) {
        localState.update { it.copy(calendarSubjectId = subjectId) }
    }

    fun previousMonth() {
        localState.update { state ->
            val newMonth = state.currentMonth.minusMonths(1)
            state.copy(
                currentMonth = newMonth,
                selectedDate = newMonth.atDay(1)
            )
        }
    }

    fun nextMonth() {
        localState.update { state ->
            val newMonth = state.currentMonth.plusMonths(1)
            state.copy(
                currentMonth = newMonth,
                selectedDate = newMonth.atDay(1)
            )
        }
    }

    fun jumpToToday() {
        val today = LocalDate.now()
        localState.update {
            it.copy(
                currentMonth = YearMonth.from(today),
                selectedDate = today
            )
        }
    }

    fun selectDate(date: LocalDate) {
        localState.update {
            it.copy(
                selectedDate = date,
                currentMonth = YearMonth.from(date)
            )
        }
    }

    fun markCalendarEntry(entry: CalendarDayEntry, status: AttendanceStatus) {
        val date = uiState.value.selectedDate
        viewModelScope.launch {
            val existing = entry.record
            val schedule = entry.schedule
            when {
                schedule != null -> repository.markAttendance(
                    subjectId = entry.subject.id,
                    scheduleId = schedule.id,
                    date = date,
                    startMinute = schedule.startMinute,
                    status = status
                )
                existing != null -> repository.updateExistingRecordStatus(existing, status)
            }
        }
    }

    fun clearCalendarEntry(entry: CalendarDayEntry) {
        val recordId = entry.record?.id ?: return
        viewModelScope.launch {
            repository.clearAttendance(recordId)
        }
    }

    fun toggleSelectedDateHoliday(title: String = "Holiday") {
        val date = uiState.value.selectedDate
        val existing = uiState.value.selectedDayHoliday
        viewModelScope.launch {
            if (existing != null) {
                repository.removeHoliday(existing.date)
            } else {
                repository.addHoliday(date, title)
            }
        }
    }

    // Bunk calculator actions
    fun selectBunkSubject(subjectId: Long?) {
        localState.update { it.copy(bunkSubjectId = subjectId, targetSavedToast = false) }
    }

    fun setBunkTargetPercent(percent: Int) {
        localState.update {
            it.copy(bunkTargetOverride = percent.coerceIn(50, 95), targetSavedToast = false)
        }
    }

    fun saveBunkTargetAsDefault() {
        val target = uiState.value.bunkTargetPercent
        viewModelScope.launch {
            repository.updateDefaultTargetPercent(target)
            localState.update { it.copy(bunkTargetOverride = null, targetSavedToast = true) }
        }
    }

    fun adjustWhatIfAttend(delta: Int) {
        localState.update { it.copy(whatIfAttend = (it.whatIfAttend + delta).coerceIn(0, 100)) }
    }

    fun adjustWhatIfSkip(delta: Int) {
        localState.update { it.copy(whatIfSkip = (it.whatIfSkip + delta).coerceIn(0, 100)) }
    }

    fun resetWhatIf() {
        localState.update { it.copy(whatIfAttend = 0, whatIfSkip = 0) }
    }

    // Marks actions
    fun selectMarksSubjectFilter(subjectId: Long?) {
        localState.update { it.copy(marksSubjectFilterId = subjectId) }
    }

    fun openAddMark(preselectedSubjectId: Long? = null) {
        val state = uiState.value
        val subjectId = preselectedSubjectId
            ?: state.marksSubjectFilterId
            ?: state.subjects.firstOrNull()?.subject?.id
            ?: 0L
        localState.update {
            it.copy(markEditor = MarkEditorState(subjectId = subjectId))
        }
    }

    fun openEditMark(mark: TestMarkEntity) {
        val date = runCatching { LocalDate.parse(mark.date) }.getOrElse { LocalDate.now() }
        localState.update {
            it.copy(
                markEditor = MarkEditorState(
                    id = mark.id,
                    subjectId = mark.subjectId,
                    title = mark.title,
                    obtainedText = MarksMath.formatScore(mark.obtainedMarks),
                    maxText = MarksMath.formatScore(mark.maxMarks),
                    date = date,
                    notes = mark.notes
                )
            )
        }
    }

    fun dismissMarkEditor() {
        localState.update { it.copy(markEditor = null) }
    }

    fun updateMarkEditor(transform: (MarkEditorState) -> MarkEditorState) {
        localState.update { state ->
            state.copy(markEditor = state.markEditor?.let { transform(it).copy(errorMessage = null) })
        }
    }

    fun saveMark() {
        val editor = localState.value.markEditor ?: return
        if (editor.isSaving) return

        val validationError = MarksMath.validateMarkInput(
            subjectId = editor.subjectId,
            title = editor.title,
            obtainedText = editor.obtainedText,
            maxText = editor.maxText,
            notes = editor.notes
        )
        if (validationError != null) {
            localState.update {
                it.copy(markEditor = editor.copy(errorMessage = validationError))
            }
            return
        }

        localState.update { it.copy(markEditor = editor.copy(isSaving = true, errorMessage = null)) }
        viewModelScope.launch {
            when (
                val result = repository.saveTestMark(
                    id = editor.id,
                    subjectId = editor.subjectId,
                    title = editor.title,
                    obtainedText = editor.obtainedText,
                    maxText = editor.maxText,
                    date = editor.date,
                    notes = editor.notes
                )
            ) {
                is SaveMarkResult.Success -> localState.update { it.copy(markEditor = null) }
                is SaveMarkResult.ValidationError -> localState.update {
                    it.copy(markEditor = editor.copy(isSaving = false, errorMessage = result.message))
                }
            }
        }
    }

    fun requestDeleteMark(mark: TestMarkEntity) {
        localState.update { it.copy(pendingDeleteMark = mark) }
    }

    fun dismissDeleteMark() {
        localState.update { it.copy(pendingDeleteMark = null) }
    }

    fun confirmDeleteMark() {
        val target = localState.value.pendingDeleteMark ?: return
        localState.update { it.copy(pendingDeleteMark = null) }
        viewModelScope.launch {
            repository.deleteTestMark(target.id)
        }
    }

    companion object {
        fun factory(
            repository: PresentlyRepository,
            initialTab: InsightsTab = InsightsTab.CALENDAR
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return InsightsViewModel(repository, initialTab) as T
            }
        }
    }
}
