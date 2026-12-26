package com.example.presently.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.presently.ui.theme.AuroraBackgroundDeep
import com.example.presently.ui.theme.AuroraSurface
import com.example.presently.ui.theme.AuroraTealAccent
import com.example.presently.ui.theme.GlassBorderSubtle
import com.example.presently.ui.theme.TextMuted
import com.example.presently.ui.theme.TextPrimary
import com.example.presently.ui.theme.TextSecondary
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Full-width Material 3 [DatePickerDialog] styled for Aurora.
 *
 * Uses Material 3's dedicated [DatePickerDialog] (instead of a narrow AlertDialog wrapper)
 * so all 7 weekday columns have full room without squashing or overlapping.
 * On very narrow screens (< 360dp), opens in [DisplayMode.Input] so nothing clips.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuroraDatePickerDialog(
    initialDate: LocalDate = LocalDate.now(),
    disallowPastDates: Boolean = false,
    onDismiss: () -> Unit,
    onSelect: (LocalDate) -> Unit
) {
    val today = remember { LocalDate.now() }
    val todayUtcMillis = remember(today) {
        today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }
    val effectiveInitialDate = remember(initialDate, disallowPastDates, today) {
        if (disallowPastDates && initialDate.isBefore(today)) today else initialDate
    }
    val initialMillis = remember(effectiveInitialDate) {
        effectiveInitialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }

    val selectableDates = remember(disallowPastDates, todayUtcMillis, today) {
        if (disallowPastDates) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= todayUtcMillis
                }

                override fun isSelectableYear(year: Int): Boolean {
                    return year >= today.year
                }
            }
        } else {
            DatePickerDefaults.AllDates
        }
    }

    val windowWidthDp = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.width.toDp()
    }
    val isNarrowScreen = windowWidthDp < 360.dp
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        initialDisplayedMonthMillis = initialMillis,
        initialDisplayMode = if (isNarrowScreen) DisplayMode.Input else DisplayMode.Picker,
        selectableDates = selectableDates
    )

    val selectedMillis = pickerState.selectedDateMillis
    val canConfirm = selectedMillis != null && (!disallowPastDates || selectedMillis >= todayUtcMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        colors = DatePickerDefaults.colors(
            containerColor = AuroraSurface
        ),
        confirmButton = {
            Button(
                onClick = {
                    val millis = pickerState.selectedDateMillis ?: return@Button
                    val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    if (!disallowPastDates || !picked.isBefore(today)) {
                        onSelect(picked)
                    }
                },
                enabled = canConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuroraTealAccent,
                    contentColor = AuroraBackgroundDeep,
                    disabledContainerColor = AuroraTealAccent.copy(alpha = 0.3f),
                    disabledContentColor = AuroraBackgroundDeep.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Select",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = if (canConfirm) AuroraBackgroundDeep else AuroraBackgroundDeep.copy(alpha = 0.6f)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
            }
        }
    ) {
        DatePicker(
            state = pickerState,
            colors = DatePickerDefaults.colors(
                containerColor = AuroraSurface,
                titleContentColor = TextSecondary,
                headlineContentColor = TextPrimary,
                weekdayContentColor = TextMuted,
                subheadContentColor = TextPrimary,
                navigationContentColor = TextPrimary,
                yearContentColor = TextSecondary,
                disabledYearContentColor = TextMuted.copy(alpha = 0.35f),
                currentYearContentColor = AuroraTealAccent,
                selectedYearContentColor = AuroraBackgroundDeep,
                selectedYearContainerColor = AuroraTealAccent,
                dayContentColor = TextPrimary,
                disabledDayContentColor = TextMuted.copy(alpha = 0.35f),
                selectedDayContentColor = AuroraBackgroundDeep,
                selectedDayContainerColor = AuroraTealAccent,
                todayContentColor = AuroraTealAccent,
                todayDateBorderColor = AuroraTealAccent,
                dividerColor = Color.White.copy(alpha = 0.08f),
                dateTextFieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuroraTealAccent,
                    unfocusedBorderColor = GlassBorderSubtle,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = AuroraTealAccent,
                    unfocusedLabelColor = TextMuted,
                    cursorColor = AuroraTealAccent
                )
            )
        )
    }
}
