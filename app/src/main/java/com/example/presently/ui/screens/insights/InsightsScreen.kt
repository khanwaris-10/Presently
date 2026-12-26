package com.example.presently.ui.screens.insights

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.presently.data.local.entity.AttendanceStatus
import com.example.presently.data.local.entity.TestMarkEntity
import com.example.presently.ui.components.GlassCard
import com.example.presently.ui.theme.AuroraTealAccent
import com.example.presently.ui.theme.TextSecondary
import java.time.LocalDate

@Composable
fun InsightsScreen(
    uiState: InsightsUiState,
    onSelectTab: (InsightsTab) -> Unit,
    // Calendar
    onSelectCalendarSubject: (Long?) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToday: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onMarkEntry: (CalendarDayEntry, AttendanceStatus) -> Unit,
    onClearEntry: (CalendarDayEntry) -> Unit,
    onToggleHoliday: () -> Unit,
    // Bunk
    onSelectBunkSubject: (Long?) -> Unit,
    onBunkTargetChange: (Int) -> Unit,
    onSaveDefaultTarget: () -> Unit,
    onAttendDelta: (Int) -> Unit,
    onSkipDelta: (Int) -> Unit,
    onResetWhatIf: () -> Unit,
    // Marks
    onSelectMarksSubjectFilter: (Long?) -> Unit,
    onAddMark: (Long?) -> Unit,
    onEditMark: (TestMarkEntity) -> Unit,
    onDismissMarkEditor: () -> Unit,
    onUpdateMarkEditor: ((MarkEditorState) -> MarkEditorState) -> Unit,
    onSaveMark: () -> Unit,
    onRequestDeleteMark: (TestMarkEntity) -> Unit,
    onDismissDeleteMark: () -> Unit,
    onConfirmDeleteMark: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 840.dp)
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = when (uiState.selectedTab) {
                    InsightsTab.CALENDAR -> "Calendar"
                    InsightsTab.BUNK -> "Bunk Calculator"
                    InsightsTab.MARKS -> "Test Marks"
                },
                style = MaterialTheme.typography.headlineLarge
            )
            Text(
                text = when (uiState.selectedTab) {
                    InsightsTab.CALENDAR -> "Tap any date to inspect or edit records"
                    InsightsTab.BUNK -> "Plan skips & stay above your target"
                    InsightsTab.MARKS -> "Scores & percentages per subject"
                },
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3-segment Glass Tab Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 840.dp)
                .padding(horizontal = 20.dp)
        ) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(4.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    InsightsSegment(
                        label = "Calendar",
                        selected = uiState.selectedTab == InsightsTab.CALENDAR,
                        onClick = { onSelectTab(InsightsTab.CALENDAR) },
                        modifier = Modifier.weight(1f)
                    )
                    InsightsSegment(
                        label = "Bunk Calc",
                        selected = uiState.selectedTab == InsightsTab.BUNK,
                        onClick = { onSelectTab(InsightsTab.BUNK) },
                        modifier = Modifier.weight(1f)
                    )
                    InsightsSegment(
                        label = "Marks",
                        selected = uiState.selectedTab == InsightsTab.MARKS,
                        onClick = { onSelectTab(InsightsTab.MARKS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        AnimatedContent(
            targetState = uiState.selectedTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "insights_tab",
            modifier = Modifier
                .weight(1f)
                .clipToBounds()
        ) { tab ->
            when (tab) {
                InsightsTab.CALENDAR -> CalendarTabContent(
                    uiState = uiState,
                    onSelectSubject = onSelectCalendarSubject,
                    onPrevMonth = onPrevMonth,
                    onNextMonth = onNextMonth,
                    onJumpToday = onJumpToday,
                    onSelectDate = onSelectDate,
                    onMarkEntry = onMarkEntry,
                    onClearEntry = onClearEntry,
                    onToggleHoliday = onToggleHoliday
                )

                InsightsTab.BUNK -> BunkCalcTabContent(
                    uiState = uiState,
                    onSelectSubject = onSelectBunkSubject,
                    onTargetChange = onBunkTargetChange,
                    onSaveDefaultTarget = onSaveDefaultTarget,
                    onAttendDelta = onAttendDelta,
                    onSkipDelta = onSkipDelta,
                    onResetWhatIf = onResetWhatIf
                )

                InsightsTab.MARKS -> MarksTabContent(
                    uiState = uiState,
                    onSelectSubjectFilter = onSelectMarksSubjectFilter,
                    onAddMark = onAddMark,
                    onEditMark = onEditMark,
                    onDismissEditor = onDismissMarkEditor,
                    onUpdateEditor = onUpdateMarkEditor,
                    onSaveMark = onSaveMark,
                    onRequestDeleteMark = onRequestDeleteMark,
                    onDismissDeleteMark = onDismissDeleteMark,
                    onConfirmDeleteMark = onConfirmDeleteMark
                )
            }
        }
    }
}

@Composable
private fun InsightsSegment(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) AuroraTealAccent.copy(alpha = 0.2f) else Color.Transparent)
            .border(
                width = if (selected) 0.9.dp else 0.dp,
                color = if (selected) AuroraTealAccent.copy(alpha = 0.45f) else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) AuroraTealAccent else TextSecondary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}
