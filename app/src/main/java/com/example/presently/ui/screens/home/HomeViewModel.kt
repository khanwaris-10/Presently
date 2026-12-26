package com.example.presently.ui.screens.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.presently.data.local.entity.AttendanceStatus
import com.example.presently.data.model.AttendanceStats
import com.example.presently.data.model.ScheduledClassItem
import com.example.presently.data.model.SubjectSummary
import com.example.presently.data.repository.PresentlyRepository
import com.example.presently.notifications.ReliabilityHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

data class FeaturedClassState(
    val item: ScheduledClassItem,
    val isLiveNow: Boolean,
    val isUpcoming: Boolean
)

data class HomeUiState(
    val today: LocalDate = LocalDate.now(),
    val currentMinute: Int = LocalTime.now().let { it.hour * 60 + it.minute },
    val overallStats: AttendanceStats = AttendanceStats(0, 0, 0, 75),
    val todayClasses: List<ScheduledClassItem> = emptyList(),
    val featuredClass: FeaturedClassState? = null,
    val subjects: List<SubjectSummary> = emptyList(),
    val isHolidayToday: Boolean = false,
    val holidayTitle: String? = null,
    val needsReliabilityAttention: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val repository: PresentlyRepository,
    appContext: Context
) : ViewModel() {

    private val context = appContext.applicationContext
    private val needsAttentionFlow = MutableStateFlow(!ReliabilityHelper.checkStatus(context).allOptimal)

    private val clockTicker = flow {
        while (true) {
            emit(LocalDate.now() to LocalTime.now().let { it.hour * 60 + it.minute })
            delay(30_000L)
        }
    }

    private val todayClassesFlow = clockTicker
        .map { it.first }
        .distinctUntilChanged()
        .flatMapLatest { date -> repository.observeClassesForDate(date) }

    val uiState: StateFlow<HomeUiState> = combine(
        clockTicker,
        repository.overallStats,
        todayClassesFlow,
        repository.subjectSummaries,
        repository.allHolidays,
        needsAttentionFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val tick = values[0] as Pair<LocalDate, Int>
        val (date, currentMinute) = tick
        val stats = values[1] as AttendanceStats
        @Suppress("UNCHECKED_CAST")
        val todayClasses = values[2] as List<ScheduledClassItem>
        @Suppress("UNCHECKED_CAST")
        val subjects = values[3] as List<SubjectSummary>
        @Suppress("UNCHECKED_CAST")
        val holidays = values[4] as List<com.example.presently.data.local.entity.HolidayEntity>
        val needsAttention = values[5] as Boolean

        val todayHoliday = holidays.firstOrNull { it.date == date.toString() }
        val featured = pickFeaturedClass(todayClasses, currentMinute)
        HomeUiState(
            today = date,
            currentMinute = currentMinute,
            overallStats = stats,
            todayClasses = todayClasses,
            featuredClass = if (todayHoliday != null) null else featured,
            subjects = subjects,
            isHolidayToday = todayHoliday != null,
            holidayTitle = todayHoliday?.title,
            needsReliabilityAttention = needsAttention
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(
            needsReliabilityAttention = !ReliabilityHelper.checkStatus(context).allOptimal
        )
    )

    fun refreshReliability() {
        needsAttentionFlow.value = !ReliabilityHelper.checkStatus(context).allOptimal
    }

    private fun pickFeaturedClass(
        todayClasses: List<ScheduledClassItem>,
        currentMinute: Int
    ): FeaturedClassState? {
        if (todayClasses.isEmpty()) return null

        val live = todayClasses.firstOrNull {
            currentMinute in it.schedule.startMinute until it.schedule.endMinute
        }
        if (live != null) {
            return FeaturedClassState(live, isLiveNow = true, isUpcoming = false)
        }

        val upcoming = todayClasses.firstOrNull { it.schedule.startMinute > currentMinute }
        if (upcoming != null) {
            return FeaturedClassState(upcoming, isLiveNow = false, isUpcoming = true)
        }

        val lastUnmarked = todayClasses.lastOrNull { it.status == null }
        if (lastUnmarked != null) {
            return FeaturedClassState(lastUnmarked, isLiveNow = false, isUpcoming = false)
        }

        return FeaturedClassState(todayClasses.last(), isLiveNow = false, isUpcoming = false)
    }

    fun markAttendance(item: ScheduledClassItem, status: AttendanceStatus) {
        viewModelScope.launch {
            repository.markAttendance(
                subjectId = item.subject.id,
                scheduleId = item.schedule.id,
                date = uiState.value.today,
                startMinute = item.schedule.startMinute,
                status = status
            )
        }
    }

    fun clearMark(item: ScheduledClassItem) {
        val recordId = item.record?.id ?: return
        viewModelScope.launch {
            repository.clearAttendance(recordId)
        }
    }

    fun removeTodayHoliday() {
        viewModelScope.launch {
            repository.removeHoliday(uiState.value.today.toString())
        }
    }

    companion object {
        fun factory(
            repository: PresentlyRepository,
            context: Context
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(repository, context) as T
                }
            }
    }
}
