package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.ShiftProfileEntity
import com.example.model.KazakhCalendarStrings
import com.example.model.MonthSummary
import com.example.model.SalaryMode
import com.example.model.ShiftKind
import com.example.model.formatHoursCompact
import com.example.ui.ShiftUiState
import com.example.ui.formatTenge
import com.example.ui.theme.LocalShiftColors
import com.example.ui.theme.MonoFontFamily

@Composable
fun StatsScreen(
    state: ShiftUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onUpdateSalaryConfig: (SalaryMode, Double, Double, Double, Double, Boolean, Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    var periodMode by remember { mutableIntStateOf(0) } // 0 = Айлық, 1 = Жылдық
    var showSalarySheet by remember { mutableStateOf(false) }

    val activeProfile = state.activeProfile
    val summary = state.monthSummary

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Сағаттар және жалақы",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Айлық есеп", "Жылдық шолу").forEachIndexed { idx, title ->
                    SegmentedButton(
                        selected = periodMode == idx,
                        onClick = { periodMode = idx },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2),
                        modifier = Modifier.testTag("stats_period_$idx"),
                    ) {
                        Text(title)
                    }
                }
            }

            if (periodMode == 0 && summary != null && activeProfile != null) {
                // Month Picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(onClick = onPreviousMonth) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Алдыңғы ай",
                        )
                    }
                    Text(
                        text = state.displayedMonth.formatTitleKk(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    IconButton(onClick = onNextMonth) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Келесі ай",
                        )
                    }
                }

                // Salary Hero Card
                SalaryHeroCard(
                    profile = activeProfile,
                    summary = summary,
                    onConfigureSalary = { showSalarySheet = true },
                )

                // 2x2 Metrics Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    KpiStatCard(
                        icon = Icons.Filled.CalendarToday,
                        label = "Жұмыс ауысымы",
                        value = "${summary.workDaysCount} күн",
                        modifier = Modifier.weight(1f),
                    )
                    KpiStatCard(
                        icon = Icons.Filled.Schedule,
                        label = "Жалпы сағат",
                        value = "${formatHoursCompact(summary.totalWorkHours)} сағ",
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    KpiStatCard(
                        icon = Icons.Filled.Bedtime,
                        label = "Түнгі (22:00–06:00)",
                        value = "${formatHoursCompact(summary.nightHours)} сағ",
                        modifier = Modifier.weight(1f),
                    )
                    KpiStatCard(
                        icon = Icons.Filled.MoreTime,
                        label = "Үстеме сағат",
                        value = "${formatHoursCompact(summary.overtimeHours)} сағ",
                        modifier = Modifier.weight(1f),
                    )
                }

                // Day Distribution Card
                ShiftDistributionCard(summary = summary)
            } else {
                YearlyOverviewSection(
                    year = state.displayedMonth.year,
                    summaries = state.yearlySummaries,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showSalarySheet && activeProfile != null) {
        SalaryConfigBottomSheet(
            profile = activeProfile,
            onSave = { mode, rate, nightMult, otMult, bonus, applyDed, dedPct ->
                showSalarySheet = false
                onUpdateSalaryConfig(mode, rate, nightMult, otMult, bonus, applyDed, dedPct)
            },
            onDismiss = { showSalarySheet = false },
        )
    }
}

@Composable
private fun SalaryHeroCard(
    profile: ShiftProfileEntity,
    summary: MonthSummary,
    onConfigureSalary: () -> Unit,
) {
    val salaryMode = SalaryMode.fromNameOrDefault(profile.salaryMode)
    val gradient = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
        )
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
    ) {
        Column(
            modifier = Modifier
                .background(gradient)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (profile.applyDeductions) "Қолға алатын табыс (шамамен)" else "Болжамды жалпы табыс",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatTenge(summary.netEarningsTenge),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.AttachMoney,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            if (profile.applyDeductions) {
                Text(
                    text = "Есептелгені (салыққа дейін): ${formatTenge(summary.grossEarningsTenge)} · Ұсталым: ${formatHoursCompact(profile.deductionPercent)}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                )
            }

            Text(
                text = "Есептеу түрі: ${salaryMode.titleKk} (${formatTenge(profile.rateAmount).replace(" ₸", "")} ${salaryMode.unitKk})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
            )

            FilledTonalButton(
                onClick = onConfigureSalary,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("configure_salary_btn"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Tune,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Мөлшерлеме мен үстемеақыны баптау")
            }
        }
    }
}

@Composable
private fun KpiStatCard(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ShiftDistributionCard(summary: MonthSummary) {
    val shiftColors = LocalShiftColors.current
    val segments = listOf(
        Triple(ShiftKind.DAY, summary.dayShiftsCount, shiftColors.day.accent),
        Triple(ShiftKind.NIGHT, summary.nightShiftsCount, shiftColors.night.accent),
        Triple(ShiftKind.FULL_24H, summary.full24ShiftsCount, shiftColors.full24.accent),
        Triple(ShiftKind.REGULAR_8H, summary.regular8ShiftsCount, shiftColors.regular8.accent),
        Triple(ShiftKind.OVERTIME, summary.overtimeShiftsCount, shiftColors.overtime.accent),
        Triple(ShiftKind.VACATION, summary.vacationDaysCount, shiftColors.vacation.accent),
        Triple(ShiftKind.SICK_LEAVE, summary.sickDaysCount, shiftColors.sickLeave.accent),
        Triple(ShiftKind.OFF, summary.offDaysCount, shiftColors.dayOff.accent),
    ).filter { it.second > 0 }

    val totalDays = segments.sumOf { it.second }.coerceAtLeast(1)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Ай күндерінің бөлінісі",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            // Stacked horizontal bar using Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(8.dp)),
            ) {
                var currentX = 0f
                segments.forEach { (_, count, color) ->
                    val segWidth = (count.toFloat() / totalDays.toFloat()) * size.width
                    drawRect(
                        color = color,
                        topLeft = Offset(currentX, 0f),
                        size = Size(segWidth, size.height),
                    )
                    currentX += segWidth
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                segments.forEach { (kind, count, color) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                            Text(
                                text = kind.titleKk,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        Text(
                            text = "$count күн",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun YearlyOverviewSection(
    year: Int,
    summaries: List<MonthSummary>,
) {
    val totalYearHours = summaries.sumOf { it.totalWorkHours }
    val totalYearShifts = summaries.sumOf { it.workDaysCount }
    val totalYearEarnings = summaries.sumOf { it.netEarningsTenge }
    val maxMonthHours = (summaries.maxOfOrNull { it.totalWorkHours } ?: 1.0).coerceAtLeast(1.0)
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "$year жылғы жиынтық",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Ауысымдар", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "$totalYearShifts күн",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold),
                    )
                }
                Column {
                    Text("Жалпы сағат", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "${formatHoursCompact(totalYearHours)} сағ",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold),
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Табыс", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        formatTenge(totalYearEarnings),
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }

    // 12-Month Hours Bar Chart
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Айлар бойынша жұмыс сағаттары",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
            ) {
                val count = summaries.size.coerceAtLeast(1)
                val slotWidth = size.width / count
                val barWidth = (slotWidth * 0.56f).coerceAtLeast(8f)
                summaries.forEachIndexed { idx, item ->
                    val ratio = (item.totalWorkHours / maxMonthHours).toFloat().coerceIn(0f, 1f)
                    val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                    // Track
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(x, 0f),
                        size = Size(barWidth, size.height),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    )
                    // Value bar
                    val barHeight = size.height * ratio
                    if (barHeight > 0f) {
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(x, size.height - barHeight),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                val shortMonths = listOf("Қаң", "Ақп", "Нау", "Сәу", "Мам", "Мау", "Шіл", "Там", "Қыр", "Қаз", "Қар", "Жел")
                shortMonths.forEach { m ->
                    Text(
                        text = m,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            HorizontalDivider()

            summaries.forEachIndexed { idx, mSum ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = KazakhCalendarStrings.monthsNominative[idx],
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "${mSum.workDaysCount} ауысым · ${formatHoursCompact(mSum.totalWorkHours)} сағ · ${formatTenge(mSum.netEarningsTenge)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SalaryConfigBottomSheet(
    profile: ShiftProfileEntity,
    onSave: (SalaryMode, Double, Double, Double, Double, Boolean, Double) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedMode by remember(profile.id) { mutableStateOf(SalaryMode.fromNameOrDefault(profile.salaryMode)) }
    var rateText by remember(profile.id) { mutableStateOf(profile.rateAmount.toLong().toString()) }
    var nightMultText by remember(profile.id) { mutableStateOf(profile.nightMultiplier.toString()) }
    var otMultText by remember(profile.id) { mutableStateOf(profile.overtimeMultiplier.toString()) }
    var bonusText by remember(profile.id) { mutableStateOf(profile.monthlyBonus.toLong().toString()) }
    var applyDeductions by remember(profile.id) { mutableStateOf(profile.applyDeductions) }
    var deductionText by remember(profile.id) { mutableStateOf(profile.deductionPercent.toString()) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Жалақы есебін баптау",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SalaryMode.entries.forEachIndexed { idx, mode ->
                    SegmentedButton(
                        selected = selectedMode == mode,
                        onClick = { selectedMode = mode },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = SalaryMode.entries.size),
                    ) {
                        Text(
                            text = when (mode) {
                                SalaryMode.HOURLY -> "Сағат"
                                SalaryMode.PER_SHIFT -> "Ауысым"
                                SalaryMode.MONTHLY -> "Оклад"
                            },
                            maxLines = 1,
                        )
                    }
                }
            }

            OutlinedTextField(
                value = rateText,
                onValueChange = { rateText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text("Мөлшерлеме (${selectedMode.unitKk})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("salary_rate_input"),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = nightMultText,
                    onValueChange = { nightMultText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Түнгі коэф. (мыс. 1.5)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
                OutlinedTextField(
                    value = otMultText,
                    onValueChange = { otMultText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Үстеме коэф.") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
            }

            OutlinedTextField(
                value = bonusText,
                onValueChange = { bonusText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text("Қосымша сыйақы (₸)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Салық және зейнетақы ұсталымы",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = "МЗЖ 10% + ЖТС 10% (немесе өз пайызыңыз)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = applyDeductions,
                    onCheckedChange = { applyDeductions = it },
                )
            }

            if (applyDeductions) {
                OutlinedTextField(
                    value = deductionText,
                    onValueChange = { deductionText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Ұсталым пайызы (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
            }

            Button(
                onClick = {
                    val rate = rateText.toDoubleOrNull() ?: profile.rateAmount
                    val nightM = (nightMultText.toDoubleOrNull() ?: 1.5).coerceIn(1.0, 5.0)
                    val otM = (otMultText.toDoubleOrNull() ?: 1.5).coerceIn(1.0, 5.0)
                    val bonus = (bonusText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                    val dedPct = (deductionText.toDoubleOrNull() ?: 20.0).coerceIn(0.0, 90.0)
                    onSave(selectedMode, rate, nightM, otM, bonus, applyDeductions, dedPct)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_salary_config_btn"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Сақтау")
            }
        }
    }
}
