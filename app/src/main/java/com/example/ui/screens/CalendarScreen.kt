package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ShiftRepository
import com.example.model.AppDate
import com.example.model.KazakhCalendarStrings
import com.example.model.ResolvedDayShift
import com.example.model.ShiftKind
import com.example.model.ShiftTypeTimeConfig
import com.example.model.YearMonth
import com.example.model.formatHoursCompact
import com.example.model.formatMinutesAsTime
import com.example.ui.ShiftUiState
import com.example.ui.components.KazakhTimePickerDialog
import com.example.ui.components.ShiftKindPill
import com.example.ui.components.ShiftStyleAndTimeSheet
import com.example.ui.components.shiftIconVector
import com.example.ui.components.shiftKindIcon
import com.example.ui.formatTenge
import com.example.ui.theme.LocalShiftColors
import com.example.ui.theme.MonoFontFamily

@Composable
fun CalendarScreen(
    state: ShiftUiState,
    onOpenProfileSwitcher: () -> Unit,
    onShareSchedule: () -> Unit,
    onTogglePaintMode: () -> Unit,
    onSelectPaintBrush: (ShiftKind?) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
    onDayClick: (AppDate) -> Unit,
    onDismissDaySheet: () -> Unit,
    onSaveDayOverride: (AppDate, ShiftKind?, Int?, Int?, Int?, Double, String) -> Unit,
    onResetDayToTemplate: (AppDate) -> Unit,
    onUpdateShiftTypeConfig: (ShiftTypeTimeConfig) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeProfile = state.activeProfile
    val scrollState = rememberScrollState()
    var styleSheetKind by remember { mutableStateOf<ShiftKind?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top App Bar Row: Profile Selector + Quick Paint + Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_selector_button")
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenProfileSwitcher),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeProfile?.name ?: "Жұмыс кестесі",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = activeProfile?.templateName ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.ExpandMore,
                            contentDescription = "Кесте таңдау",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .testTag("paint_mode_toggle")
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onTogglePaintMode),
                    shape = RoundedCornerShape(14.dp),
                    color = if (state.isPaintMode) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    contentColor = if (state.isPaintMode) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    border = if (!state.isPaintMode) {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    } else null,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = if (state.isPaintMode) Icons.Filled.Close else Icons.Filled.Brush,
                            contentDescription = "Жылдам белгілеу",
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (state.isPaintMode) "Дайын" else "Белгілеу",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("share_schedule_button")
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onShareSchedule),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Кестені бөлісу",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            // Today's Hero Card
            state.todayResolved?.let { todayShift ->
                TodayHeroCard(
                    todayShift = todayShift,
                    nextWorkingShift = state.nextWorkingShift,
                    onClickToday = { onDayClick(state.today) },
                )
            }

            // Quick Paint Brush Bar
            AnimatedVisibility(visible = state.isPaintMode) {
                QuickPaintBar(
                    selectedBrush = state.paintBrushKind,
                    onSelectBrush = onSelectPaintBrush,
                )
            }

            // Month Navigator
            MonthHeaderBar(
                displayedMonth = state.displayedMonth,
                isCurrentMonth = state.displayedMonth == state.today.toYearMonth(),
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth,
                onJumpToToday = onJumpToToday,
            )

            // Calendar Grid Card (Bottom of cells shows Icon + Жұмыс / Демалыс)
            CalendarMonthGrid(
                displayedMonth = state.displayedMonth,
                today = state.today,
                daysResolved = state.monthDaysResolved,
                showHoursInCells = state.settings.showHoursInCalendar,
                onDayClick = onDayClick,
            )

            // Bottom Quick Action Row: Customize Colors & Icons + Work/Rest quick chips
            BottomWorkRestAndStyleBar(
                isPaintMode = state.isPaintMode,
                selectedBrush = state.paintBrushKind,
                onQuickMarkWork = {
                    if (!state.isPaintMode) onTogglePaintMode()
                    onSelectPaintBrush(ShiftKind.REGULAR_8H)
                },
                onQuickMarkRest = {
                    if (!state.isPaintMode) onTogglePaintMode()
                    onSelectPaintBrush(ShiftKind.OFF)
                },
                onOpenStyleCustomizer = {
                    styleSheetKind = state.todayResolved?.effectiveKind ?: ShiftKind.DAY
                },
            )

            // Monthly Summary Strip (Жұмыс, Демалыс, Түнгі, Табыс)
            state.monthSummary?.let { summary ->
                val restDays = summary.offDaysCount + summary.vacationDaysCount + summary.sickDaysCount
                MonthlyQuickSummaryCard(
                    workDays = summary.workDaysCount,
                    restDays = restDays,
                    nightHours = summary.nightHours,
                    earningsTenge = summary.netEarningsTenge,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    // Day Detail / Edit Bottom Sheet
    val selectedDate = state.selectedDate
    if (selectedDate != null && activeProfile != null) {
        val resolved = ShiftRepository.resolveDay(
            date = selectedDate,
            profile = activeProfile,
            overrides = state.overrides,
            configs = state.shiftTypeConfigs,
        )
        DayDetailBottomSheet(
            resolved = resolved,
            defaultConfigForTemplate = state.shiftTypeConfigs[resolved.templateKind],
            hasCustomOverride = state.overrides[selectedDate.epochDay] != null,
            onDismiss = onDismissDaySheet,
            onOpenStyleEditor = { kind ->
                onDismissDaySheet()
                styleSheetKind = kind
            },
            onSave = { kind, startMin, endMin, breakMin, extraOt, note ->
                onSaveDayOverride(selectedDate, kind, startMin, endMin, breakMin, extraOt, note)
            },
            onResetToTemplate = { onResetDayToTemplate(selectedDate) },
        )
    }

    val sheetKind = styleSheetKind
    if (sheetKind != null) {
        ShiftStyleAndTimeSheet(
            configs = state.shiftTypeConfigs,
            initialKind = sheetKind,
            onSaveConfig = { updated ->
                onUpdateShiftTypeConfig(updated)
                styleSheetKind = null
            },
            onDismiss = { styleSheetKind = null },
        )
    }
}

@Composable
private fun TodayHeroCard(
    todayShift: ResolvedDayShift,
    nextWorkingShift: ResolvedDayShift?,
    onClickToday: () -> Unit,
) {
    val palette = LocalShiftColors.current.forKind(todayShift.effectiveKind)
    val gradient = Brush.horizontalGradient(
        colors = listOf(
            palette.container,
            palette.container.copy(alpha = 0.72f),
        )
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("today_hero_card")
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClickToday),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier
                .background(gradient)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "БҮГІН · ${todayShift.date.formatFullKk()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.content.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${todayShift.statusLabelKk} · ${todayShift.effectiveKind.titleKk}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.content,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = shiftIconVector(todayShift.iconPreset),
                        contentDescription = todayShift.effectiveKind.titleKk,
                        tint = palette.content,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (todayShift.isWorkingDay) {
                        "${todayShift.timeRangeTextKk} · ${formatHoursCompact(todayShift.totalWorkHours)} сағ"
                    } else {
                        "Демалыс күні · Тынығыңыз"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = palette.content,
                )

                if (nextWorkingShift != null && !todayShift.isWorkingDay) {
                    val daysUntil = (nextWorkingShift.date.epochDay - todayShift.date.epochDay).toInt()
                    val countdownText = when (daysUntil) {
                        1 -> "Ертең жұмыс"
                        else -> "$daysUntil күннен кейін жұмыс"
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                    ) {
                        Text(
                            text = countdownText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            if (todayShift.note.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EditNote,
                            contentDescription = "Ескертпе",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = todayShift.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickPaintBar(
    selectedBrush: ShiftKind?,
    onSelectBrush: (ShiftKind?) -> Unit,
) {
    val shiftColors = LocalShiftColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Күнді басып жұмыс/демалысты жылдам белгілеңіз:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.SemiBold,
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ShiftKind.entries.forEach { kind ->
                    val palette = shiftColors.forKind(kind)
                    val selected = selectedBrush == kind
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectBrush(kind) },
                        leadingIcon = {
                            Icon(
                                imageVector = shiftKindIcon(kind),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = {
                            Text(
                                text = kind.titleKk,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.container,
                            selectedLabelColor = palette.content,
                            selectedLeadingIconColor = palette.content,
                        ),
                    )
                }
                FilterChip(
                    selected = selectedBrush == null,
                    onClick = { onSelectBrush(null) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Restore,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    label = { Text("Шаблонға қайтару") },
                )
            }
        }
    }
}

@Composable
private fun MonthHeaderBar(
    displayedMonth: YearMonth,
    isCurrentMonth: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(
            onClick = onPreviousMonth,
            modifier = Modifier.testTag("prev_month_btn"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Алдыңғы ай",
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = displayedMonth.formatTitleKk(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            if (!isCurrentMonth) {
                Surface(
                    modifier = Modifier
                        .testTag("jump_today_btn")
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onJumpToToday),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Today,
                            contentDescription = "Бүгінге өту",
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = "Бүгін",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        IconButton(
            onClick = onNextMonth,
            modifier = Modifier.testTag("next_month_btn"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Келесі ай",
            )
        }
    }
}

@Composable
private fun CalendarMonthGrid(
    displayedMonth: YearMonth,
    today: AppDate,
    daysResolved: List<ResolvedDayShift>,
    showHoursInCells: Boolean,
    onDayClick: (AppDate) -> Unit,
) {
    val shiftColors = LocalShiftColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Weekday Headers (Дс..Жс)
            Row(modifier = Modifier.fillMaxWidth()) {
                KazakhCalendarStrings.weekdaysShort.forEachIndexed { idx, label ->
                    val isWeekend = idx >= 5
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isWeekend) {
                            MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }

            val firstDayOfWeek = displayedMonth.firstDay().dayOfWeek // 1..7
            val leadingEmpty = firstDayOfWeek - 1
            val daysInMonth = daysResolved.size
            val totalCells = leadingEmpty + daysInMonth
            val rows = (totalCells + 6) / 7

            for (row in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    for (col in 0 until 7) {
                        val cellIndex = row * 7 + col
                        val dayIdx = cellIndex - leadingEmpty
                        if (dayIdx in 0 until daysInMonth) {
                            val resolved = daysResolved[dayIdx]
                            val palette = shiftColors.forKind(resolved.effectiveKind)
                            val isToday = resolved.date == today

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(66.dp)
                                    .testTag("calendar_day_${resolved.date.day}")
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.container)
                                    .then(
                                        if (isToday) {
                                            Modifier.border(
                                                width = 2.dp,
                                                color = MaterialTheme.colorScheme.primary,
                                                shape = RoundedCornerShape(12.dp),
                                            )
                                        } else {
                                            Modifier.border(
                                                width = 0.5.dp,
                                                color = palette.accent.copy(alpha = 0.25f),
                                                shape = RoundedCornerShape(12.dp),
                                            )
                                        }
                                    )
                                    .clickable { onDayClick(resolved.date) }
                                    .padding(horizontal = 2.dp, vertical = 4.dp),
                            ) {
                                // Top Row: Day number + indicator dots
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = resolved.date.day.toString(),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.SemiBold,
                                        ),
                                        color = if (isToday) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            palette.content
                                        },
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        if (resolved.isManualOverride) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(palette.accent)
                                            )
                                        }
                                        if (resolved.note.isNotBlank()) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary)
                                            )
                                        }
                                    }
                                }

                                // Bottom: Custom Icon + "Жұмыс" / "Демалыс" (or hours if enabled)
                                Column(
                                    modifier = Modifier.align(Alignment.BottomCenter),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(1.dp),
                                ) {
                                    Icon(
                                        imageVector = shiftIconVector(resolved.iconPreset),
                                        contentDescription = resolved.statusLabelKk,
                                        tint = palette.content,
                                        modifier = Modifier.size(17.dp),
                                    )
                                    Text(
                                        text = if (showHoursInCells) {
                                            if (resolved.isWorkingDay) {
                                                "${formatHoursCompact(resolved.totalWorkHours)}с"
                                            } else {
                                                resolved.statusShortLabelKk
                                            }
                                        } else {
                                            resolved.statusShortLabelKk
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 8.5.sp,
                                            letterSpacing = (-0.2).sp,
                                        ),
                                        color = palette.content,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Clip,
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f).height(66.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomWorkRestAndStyleBar(
    isPaintMode: Boolean,
    selectedBrush: ShiftKind?,
    onQuickMarkWork: () -> Unit,
    onQuickMarkRest: () -> Unit,
    onOpenStyleCustomizer: () -> Unit,
) {
    val shiftColors = LocalShiftColors.current
    val workPalette = shiftColors.forKind(ShiftKind.REGULAR_8H)
    val restPalette = shiftColors.forKind(ShiftKind.OFF)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .testTag("bottom_mark_work_btn")
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onQuickMarkWork),
            shape = RoundedCornerShape(14.dp),
            color = workPalette.container,
            border = if (isPaintMode && selectedBrush == ShiftKind.REGULAR_8H) {
                BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            } else {
                BorderStroke(1.dp, workPalette.accent.copy(alpha = 0.35f))
            },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = shiftKindIcon(ShiftKind.REGULAR_8H),
                    contentDescription = null,
                    tint = workPalette.content,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Жұмыс",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = workPalette.content,
                    maxLines = 1,
                )
            }
        }

        Surface(
            modifier = Modifier
                .weight(1f)
                .testTag("bottom_mark_rest_btn")
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onQuickMarkRest),
            shape = RoundedCornerShape(14.dp),
            color = restPalette.container,
            border = if (isPaintMode && selectedBrush == ShiftKind.OFF) {
                BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            } else {
                BorderStroke(1.dp, restPalette.accent.copy(alpha = 0.35f))
            },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = shiftKindIcon(ShiftKind.OFF),
                    contentDescription = null,
                    tint = restPalette.content,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Демалыс",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = restPalette.content,
                    maxLines = 1,
                )
            }
        }

        Surface(
            modifier = Modifier
                .weight(1.25f)
                .testTag("open_style_customizer_btn")
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenStyleCustomizer),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Palette,
                    contentDescription = "Түс пен белгіше",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Түс / Белгіше",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun MonthlyQuickSummaryCard(
    workDays: Int,
    restDays: Int,
    nightHours: Double,
    earningsTenge: Double,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            MiniStatCol(label = "Жұмыс", value = "$workDays күн")
            MiniStatCol(label = "Демалыс", value = "$restDays күн")
            MiniStatCol(label = "Түнгі", value = "${formatHoursCompact(nightHours)} с")
            MiniStatCol(label = "Табыс", value = formatTenge(earningsTenge), highlight = true)
        }
    }
}

@Composable
private fun MiniStatCol(
    label: String,
    value: String,
    highlight: Boolean = false,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
            ),
            color = if (highlight) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DayDetailBottomSheet(
    resolved: ResolvedDayShift,
    defaultConfigForTemplate: ShiftTypeTimeConfig?,
    hasCustomOverride: Boolean,
    onDismiss: () -> Unit,
    onOpenStyleEditor: (ShiftKind) -> Unit,
    onSave: (ShiftKind?, Int?, Int?, Int?, Double, String) -> Unit,
    onResetToTemplate: () -> Unit,
) {
    var selectedKind by remember(resolved.date) { mutableStateOf(resolved.effectiveKind) }
    var startMin by remember(resolved.date) { mutableIntStateOf(resolved.startMin) }
    var endMin by remember(resolved.date) { mutableIntStateOf(resolved.endMin) }
    var breakMin by remember(resolved.date) { mutableIntStateOf(resolved.breakMin) }
    var extraOvertime by remember(resolved.date) { mutableDoubleStateOf(resolved.extraOvertimeHours) }
    var noteText by remember(resolved.date) { mutableStateOf(resolved.note) }

    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = resolved.date.formatFullKk(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Шаблон бойынша: ${resolved.templateKind.titleKk}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ShiftKindPill(kind = selectedKind, showFullTitle = true)
            }

            HorizontalDivider()

            // Quick Жұмыс / Демалыс switch
            Text(
                text = "Күн күйін таңдаңыз: Жұмыс / Демалыс",
                style = MaterialTheme.typography.titleSmall,
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedKind.isWorking,
                    onClick = {
                        if (!selectedKind.isWorking) {
                            selectedKind = ShiftKind.DAY
                            startMin = ShiftKind.DAY.defaultStartMin
                            endMin = ShiftKind.DAY.defaultEndMin
                            breakMin = ShiftKind.DAY.defaultBreakMin
                        }
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                ) {
                    Text("Жұмыс")
                }
                SegmentedButton(
                    selected = !selectedKind.isWorking,
                    onClick = {
                        selectedKind = ShiftKind.OFF
                        startMin = 0
                        endMin = 0
                        breakMin = 0
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                ) {
                    Text("Демалыс")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Ауысым түрі",
                    style = MaterialTheme.typography.titleSmall,
                )
                TextButton(onClick = { onOpenStyleEditor(selectedKind) }) {
                    Icon(
                        imageVector = Icons.Filled.Palette,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Түс пен белгіше")
                }
            }

            // 2-row grid of ShiftKind chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ShiftKind.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        pair.forEach { kind ->
                            val palette = LocalShiftColors.current.forKind(kind)
                            val isSelected = selectedKind == kind
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("day_kind_${kind.name}")
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        selectedKind = kind
                                        startMin = kind.defaultStartMin
                                        endMin = kind.defaultEndMin
                                        breakMin = kind.defaultBreakMin
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) palette.container else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = if (isSelected) BorderStroke(1.5.dp, palette.accent) else null,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = shiftKindIcon(kind),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = if (isSelected) palette.content else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = kind.titleKk,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) palette.content else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (selectedKind.isWorking) {
                Text(
                    text = "Уақыт және үстеме сағат",
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { showStartPicker = true },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = "Басы: ${formatMinutesAsTime(startMin)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                        )
                    }
                    OutlinedButton(
                        onClick = { showEndPicker = true },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = "Соңы: ${formatMinutesAsTime(endMin)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                        )
                    }
                }

                // Break and Extra Overtime row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Үзіліс: $breakMin м", style = MaterialTheme.typography.labelMedium)
                            Row {
                                TextButton(
                                    onClick = { breakMin = (breakMin - 15).coerceAtLeast(0) },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(32.dp),
                                ) { Text("-") }
                                TextButton(
                                    onClick = { breakMin = (breakMin + 15).coerceAtMost(180) },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(32.dp),
                                ) { Text("+") }
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                "Үстеме: +${formatHoursCompact(extraOvertime)}с",
                                style = MaterialTheme.typography.labelMedium,
                            )
                            Row {
                                TextButton(
                                    onClick = { extraOvertime = (extraOvertime - 0.5).coerceAtLeast(0.0) },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(32.dp),
                                ) { Text("-") }
                                TextButton(
                                    onClick = { extraOvertime = (extraOvertime + 0.5).coerceAtMost(12.0) },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(32.dp),
                                ) { Text("+") }
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("Ескертпе (қалауыңызша)") },
                placeholder = { Text("Мысалы: ауысым ауыстырдым, маңызды тапсырма...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("day_note_input"),
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (hasCustomOverride) {
                    FilledTonalButton(
                        onClick = onResetToTemplate,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reset_day_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Restore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Тазалау")
                    }
                }

                Button(
                    onClick = {
                        val baseStart = defaultConfigForTemplate?.startMin ?: resolved.templateKind.defaultStartMin
                        val baseEnd = defaultConfigForTemplate?.endMin ?: resolved.templateKind.defaultEndMin
                        val baseBreak = defaultConfigForTemplate?.breakMin ?: resolved.templateKind.defaultBreakMin
                        val isDefaultTimes = startMin == baseStart && endMin == baseEnd && breakMin == baseBreak

                        val kindToSave = if (selectedKind == resolved.templateKind &&
                            isDefaultTimes &&
                            extraOvertime == 0.0
                        ) null else selectedKind

                        onSave(
                            kindToSave,
                            if (selectedKind.isWorking && (!isDefaultTimes || selectedKind != resolved.templateKind)) startMin else null,
                            if (selectedKind.isWorking && (!isDefaultTimes || selectedKind != resolved.templateKind)) endMin else null,
                            if (selectedKind.isWorking && (!isDefaultTimes || selectedKind != resolved.templateKind)) breakMin else null,
                            extraOvertime,
                            noteText,
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_day_button"),
                ) {
                    Text("Сақтау")
                }
            }
        }
    }

    if (showStartPicker) {
        KazakhTimePickerDialog(
            initialMinutes = startMin,
            titleKk = "Ауысым басталу уақыты",
            onConfirm = {
                startMin = it
                showStartPicker = false
            },
            onDismiss = { showStartPicker = false },
        )
    }

    if (showEndPicker) {
        KazakhTimePickerDialog(
            initialMinutes = endMin,
            titleKk = "Ауысым аяқталу уақыты",
            onConfirm = {
                endMin = it
                showEndPicker = false
            },
            onDismiss = { showEndPicker = false },
        )
    }
}
