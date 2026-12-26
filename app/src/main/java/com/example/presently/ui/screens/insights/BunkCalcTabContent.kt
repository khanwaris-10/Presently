package com.example.presently.ui.screens.insights

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.presently.data.model.AttendanceMath
import com.example.presently.ui.components.AttendanceRing
import com.example.presently.ui.components.GlassCard
import com.example.presently.ui.theme.AuroraAmber
import com.example.presently.ui.theme.AuroraBackgroundDeep
import com.example.presently.ui.theme.AuroraLavender
import com.example.presently.ui.theme.AuroraTealAccent
import com.example.presently.ui.theme.GlassBorderSubtle
import com.example.presently.ui.theme.TextMuted
import com.example.presently.ui.theme.TextPrimary
import com.example.presently.ui.theme.TextSecondary
import com.example.presently.ui.theme.subjectColor
import kotlin.math.roundToInt

@Composable
fun BunkCalcTabContent(
    uiState: InsightsUiState,
    onSelectSubject: (Long?) -> Unit,
    onTargetChange: (Int) -> Unit,
    onSaveDefaultTarget: () -> Unit,
    onAttendDelta: (Int) -> Unit,
    onSkipDelta: (Int) -> Unit,
    onResetWhatIf: () -> Unit
) {
    val stats = uiState.bunkStats
    val target = uiState.bunkTargetPercent

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Subject selector strip
            item(key = "bunk_subject_strip") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SubjectFilterChip(
                        label = "Overall",
                        dotColor = AuroraTealAccent,
                        selected = uiState.bunkSubjectId == null,
                        onClick = { onSelectSubject(null) }
                    )
                    uiState.subjects.forEach { summary ->
                        SubjectFilterChip(
                            label = summary.subject.name,
                            dotColor = subjectColor(summary.subject.colorHex),
                            selected = uiState.bunkSubjectId == summary.subject.id,
                            onClick = { onSelectSubject(summary.subject.id) }
                        )
                    }
                }
            }

            // Hero Verdict Card
            item(key = "bunk_verdict") {
                val isLow = stats.isLow
                val accent = when {
                    stats.total == 0 -> AuroraLavender
                    isLow -> AuroraAmber
                    else -> AuroraTealAccent
                }
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    contentPadding = PaddingValues(20.dp),
                    borderHighlight = accent.copy(alpha = 0.6f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        val fontScale = LocalDensity.current.fontScale
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val stack = maxWidth < 310.dp || fontScale >= 1.25f
                            val verdictText: @Composable (Modifier, Alignment.Horizontal) -> Unit = { mod, align ->
                                Column(
                                    modifier = mod,
                                    horizontalAlignment = align,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = when {
                                            stats.total == 0 -> "NO CLASSES YET"
                                            isLow -> "MUST ATTEND"
                                            else -> "SAFE TO SKIP"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = accent
                                    )
                                    Text(
                                        text = when {
                                            stats.total == 0 -> "Start marking classes to calculate your buffer."
                                            isLow && stats.mustAttendCount == Int.MAX_VALUE -> "100% is no longer reachable."
                                            isLow -> "Attend next ${stats.mustAttendCount} ${if (stats.mustAttendCount == 1) "class" else "classes"}"
                                            stats.canSkipCount == 0 -> "You can't skip any right now"
                                            else -> "You can skip ${stats.canSkipCount} ${if (stats.canSkipCount == 1) "class" else "classes"}"
                                        },
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary,
                                        textAlign = if (stack) TextAlign.Center else TextAlign.Start
                                    )
                                    Text(
                                        text = "${stats.attended} present · ${stats.absent} absent · ${stats.cancelled} cancelled excluded",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted,
                                        textAlign = if (stack) TextAlign.Center else TextAlign.Start
                                    )
                                }
                            }

                            if (stack) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    AttendanceRing(
                                        percentage = stats.percentage,
                                        targetPercent = target,
                                        size = 122.dp,
                                        strokeWidth = 10.dp
                                    )
                                    verdictText(Modifier.fillMaxWidth(), Alignment.CenterHorizontally)
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                                ) {
                                    AttendanceRing(
                                        percentage = stats.percentage,
                                        targetPercent = target,
                                        size = 122.dp,
                                        strokeWidth = 10.dp
                                    )
                                    verdictText(Modifier.weight(1f), Alignment.Start)
                                }
                            }
                        }

                        // Target Adjustable Slider + Presets
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Target Attendance", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    text = "$target%",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = AuroraTealAccent
                                )
                            }
                            Slider(
                                value = target.toFloat(),
                                onValueChange = { onTargetChange(it.roundToInt()) },
                                valueRange = 50f..95f,
                                steps = 44,
                                colors = SliderDefaults.colors(
                                    thumbColor = AuroraTealAccent,
                                    activeTrackColor = AuroraTealAccent,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.14f)
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(65, 75, 80, 85, 90).forEach { preset ->
                                    val selected = target == preset
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (selected) AuroraTealAccent.copy(alpha = 0.2f)
                                                else Color.White.copy(alpha = 0.05f)
                                            )
                                            .border(
                                                BorderStroke(0.8.dp, if (selected) AuroraTealAccent else GlassBorderSubtle),
                                                RoundedCornerShape(10.dp)
                                            )
                                            .clickable { onTargetChange(preset) }
                                            .padding(vertical = 7.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$preset%",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (selected) AuroraTealAccent else TextSecondary
                                        )
                                    }
                                }
                            }

                            if (target != uiState.defaultTargetPercent) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = onSaveDefaultTarget,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AuroraTealAccent,
                                        contentColor = AuroraBackgroundDeep
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Save $target% as default target", style = MaterialTheme.typography.labelLarge)
                                }
                            } else if (uiState.targetSavedToast) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = AuroraTealAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Saved $target% as your app default.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AuroraTealAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // What-If Simulator
            item(key = "what_if") {
                val simAttended = stats.attended + uiState.whatIfAttend
                val simTotal = stats.total + uiState.whatIfAttend + uiState.whatIfSkip
                val simPct = if (simTotal == 0) null else (simAttended * 100f) / simTotal
                val simLow = simTotal > 0 && (simAttended * 100L) < (target.toLong() * simTotal)

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("What-If Simulator", style = MaterialTheme.typography.titleMedium)
                            if (uiState.whatIfAttend > 0 || uiState.whatIfSkip > 0) {
                                Text(
                                    text = "Reset",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AuroraTealAccent,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(onClick = onResetWhatIf)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        StepperRow(
                            label = "Attend next",
                            value = uiState.whatIfAttend,
                            accent = AuroraTealAccent,
                            onDecrement = { onAttendDelta(-1) },
                            onIncrement = { onAttendDelta(1) }
                        )
                        StepperRow(
                            label = "Skip next",
                            value = uiState.whatIfSkip,
                            accent = AuroraAmber,
                            onDecrement = { onSkipDelta(-1) },
                            onIncrement = { onSkipDelta(1) }
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Projected Attendance", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Text(
                                    text = "$simAttended / $simTotal classes",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                text = AttendanceMath.formatPercent(simPct),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = when {
                                    simPct == null -> TextPrimary
                                    simLow -> AuroraAmber
                                    else -> AuroraTealAccent
                                }
                            )
                        }
                    }
                }
            }

            // Per-subject breakdown
            if (uiState.subjects.isNotEmpty()) {
                item(key = "breakdown_header") {
                    Text(
                        text = "Subject Breakdown (at $target%)",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(
                    items = uiState.subjects.sortedBy { it.stats.percentage ?: 101f },
                    key = { "bunk_${it.subject.id}" }
                ) { summary ->
                    val canSkip = AttendanceMath.canSkip(summary.stats.attended, summary.stats.total, target)
                    val mustAttend = AttendanceMath.mustAttend(summary.stats.attended, summary.stats.total, target)
                    val isLow = summary.stats.total > 0 && mustAttend > 0
                    val badgeColor = when {
                        summary.stats.total == 0 -> TextMuted
                        isLow -> AuroraAmber
                        else -> AuroraTealAccent
                    }
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(14.dp),
                        onClick = { onSelectSubject(summary.subject.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(subjectColor(summary.subject.colorHex))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = summary.subject.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${summary.stats.attended}/${summary.stats.total} · ${AttendanceMath.formatPercent(summary.stats.percentage)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(badgeColor.copy(alpha = 0.14f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = when {
                                        summary.stats.total == 0 -> "No data"
                                        isLow && mustAttend == Int.MAX_VALUE -> "Unreachable"
                                        isLow -> "Attend $mustAttend"
                                        canSkip == 0 -> "Skip 0"
                                        else -> "Skip $canSkip"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = badgeColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepperRow(
    label: String,
    value: Int,
    accent: Color,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable(onClick = onDecrement),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = TextPrimary, modifier = Modifier.size(18.dp))
            }
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f))
                    .clickable(onClick = onIncrement),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = accent, modifier = Modifier.size(18.dp))
            }
        }
    }
}
