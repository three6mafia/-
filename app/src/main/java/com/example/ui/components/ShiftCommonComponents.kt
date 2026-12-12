package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ShiftProfileEntity
import com.example.model.AppDate
import com.example.model.KazakhCalendarStrings
import com.example.model.ShiftColorPreset
import com.example.model.ShiftIconPreset
import com.example.model.ShiftKind
import com.example.model.ShiftTypeTimeConfig
import com.example.model.formatMinutesAsTime
import com.example.ui.theme.LocalShiftColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.toPalette

fun shiftIconVector(preset: ShiftIconPreset): ImageVector = when (preset) {
    ShiftIconPreset.SUN -> Icons.Filled.WbSunny
    ShiftIconPreset.MOON -> Icons.Filled.NightsStay
    ShiftIconPreset.CLOCK -> Icons.Filled.Schedule
    ShiftIconPreset.WORK -> Icons.Filled.WorkOutline
    ShiftIconPreset.OVERTIME -> Icons.Filled.MoreTime
    ShiftIconPreset.BEACH -> Icons.Filled.BeachAccess
    ShiftIconPreset.HOSPITAL -> Icons.Filled.LocalHospital
    ShiftIconPreset.REST -> Icons.Filled.SelfImprovement
    ShiftIconPreset.STAR -> Icons.Filled.Star
    ShiftIconPreset.BOLT -> Icons.Filled.Bolt
    ShiftIconPreset.COFFEE -> Icons.Filled.LocalCafe
    ShiftIconPreset.HOME -> Icons.Filled.Home
    ShiftIconPreset.WRENCH -> Icons.Filled.Build
    ShiftIconPreset.SHIELD -> Icons.Filled.Security
    ShiftIconPreset.TRUCK -> Icons.Filled.LocalShipping
    ShiftIconPreset.HEART -> Icons.Filled.Favorite
}

@Composable
fun shiftKindIcon(kind: ShiftKind): ImageVector {
    val preset = LocalShiftColors.current.iconForKind(kind)
    return shiftIconVector(preset)
}

@Composable
fun ShiftKindPill(
    kind: ShiftKind,
    modifier: Modifier = Modifier,
    showFullTitle: Boolean = false,
) {
    val palette = LocalShiftColors.current.forKind(kind)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = palette.container,
        contentColor = palette.content,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = shiftKindIcon(kind),
                contentDescription = kind.titleKk,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = if (showFullTitle) kind.titleKk else kind.shortCodeKk,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (!showFullTitle) MonoFontFamily else MaterialTheme.typography.labelMedium.fontFamily,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun PatternStripPreview(
    pattern: List<ShiftKind>,
    modifier: Modifier = Modifier,
    maxItems: Int = 14,
) {
    val shiftColors = LocalShiftColors.current
    val shown = if (pattern.size > maxItems) pattern.take(maxItems) else pattern
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        shown.forEach { kind ->
            val palette = shiftColors.forKind(kind)
            Box(
                modifier = Modifier
                    .size(width = 30.dp, height = 28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.container)
                    .border(
                        width = 1.dp,
                        color = palette.accent.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(8.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = kind.shortCodeKk,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = palette.content,
                    ),
                )
            }
        }
        if (pattern.size > maxItems) {
            Text(
                text = "+${pattern.size - maxItems}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ShiftStyleAndTimeSheet(
    configs: Map<ShiftKind, ShiftTypeTimeConfig>,
    initialKind: ShiftKind = ShiftKind.DAY,
    onSaveConfig: (ShiftTypeTimeConfig) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedKind by remember { mutableStateOf(initialKind) }
    val currentConfig = configs[selectedKind] ?: ShiftTypeTimeConfig(
        shiftKind = selectedKind,
        startMin = selectedKind.defaultStartMin,
        endMin = selectedKind.defaultEndMin,
        breakMin = selectedKind.defaultBreakMin,
    )

    var selectedColor by remember(selectedKind, currentConfig) { mutableStateOf(currentConfig.colorPreset) }
    var selectedIcon by remember(selectedKind, currentConfig) { mutableStateOf(currentConfig.iconPreset) }
    var isWorkingStatus by remember(selectedKind, currentConfig) { mutableStateOf(currentConfig.isWorkingStatus) }
    var startMin by remember(selectedKind, currentConfig) { mutableIntStateOf(currentConfig.startMin) }
    var endMin by remember(selectedKind, currentConfig) { mutableIntStateOf(currentConfig.endMin) }
    var breakMin by remember(selectedKind, currentConfig) { mutableIntStateOf(currentConfig.breakMin) }

    var pickStart by remember { mutableStateOf(false) }
    var pickEnd by remember { mutableStateOf(false) }

    val isDark = LocalShiftColors.current.isDark

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Түстер мен белгішелерді баптау",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )

            // Shift Kind Selector Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ShiftKind.entries.forEach { kind ->
                    val cfg = configs[kind]
                    val palette = (cfg?.colorPreset ?: ShiftColorPreset.defaultFor(kind)).toPalette(isDark)
                    val isSel = selectedKind == kind
                    Surface(
                        modifier = Modifier
                            .testTag("style_kind_${kind.name}")
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedKind = kind },
                        shape = RoundedCornerShape(12.dp),
                        color = palette.container,
                        border = if (isSel) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = shiftIconVector(cfg?.iconPreset ?: ShiftIconPreset.defaultFor(kind)),
                                contentDescription = null,
                                tint = palette.content,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = kind.titleKk,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.content,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            // Status toggle: Жұмыс / Демалыс
            Text(
                text = "Күн мәртебесі",
                style = MaterialTheme.typography.titleSmall,
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = isWorkingStatus,
                    onClick = { isWorkingStatus = true },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("status_toggle_work"),
                ) {
                    Text("Жұмыс")
                }
                SegmentedButton(
                    selected = !isWorkingStatus,
                    onClick = { isWorkingStatus = false },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("status_toggle_rest"),
                ) {
                    Text("Демалыс")
                }
            }

            // Color Picker Grid
            Text(
                text = "Түсін таңдаңыз",
                style = MaterialTheme.typography.titleSmall,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ShiftColorPreset.entries.forEach { preset ->
                    val pal = preset.toPalette(isDark)
                    val isSel = selectedColor == preset
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("color_swatch_${preset.name}")
                            .clip(CircleShape)
                            .background(pal.container)
                            .border(
                                width = if (isSel) 2.5.dp else 1.dp,
                                color = if (isSel) MaterialTheme.colorScheme.primary else pal.accent,
                                shape = CircleShape,
                            )
                            .clickable { selectedColor = preset },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isSel) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = preset.titleKk,
                                tint = pal.content,
                                modifier = Modifier.size(20.dp),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(pal.accent)
                            )
                        }
                    }
                }
            }

            // Icon Picker Grid
            Text(
                text = "Белгішені таңдаңыз",
                style = MaterialTheme.typography.titleSmall,
            )
            val previewPalette = selectedColor.toPalette(isDark)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ShiftIconPreset.entries.forEach { iconPreset ->
                    val isSel = selectedIcon == iconPreset
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("icon_option_${iconPreset.name}")
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedIcon = iconPreset },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSel) previewPalette.container else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = if (isSel) BorderStroke(2.dp, previewPalette.accent) else null,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = shiftIconVector(iconPreset),
                                contentDescription = iconPreset.titleKk,
                                tint = if (isSel) previewPalette.content else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            if (isWorkingStatus) {
                Text(
                    text = "Стандартты уақыты",
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { pickStart = true },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Басы: ${formatMinutesAsTime(startMin)}")
                    }
                    OutlinedButton(
                        onClick = { pickEnd = true },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Соңы: ${formatMinutesAsTime(endMin)}")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Үзіліс: $breakMin мин", style = MaterialTheme.typography.bodyMedium)
                    Row {
                        TextButton(
                            onClick = { breakMin = (breakMin - 15).coerceAtLeast(0) },
                            contentPadding = PaddingValues(0.dp),
                        ) { Text("-15") }
                        TextButton(
                            onClick = { breakMin = (breakMin + 15).coerceAtMost(180) },
                            contentPadding = PaddingValues(0.dp),
                        ) { Text("+15") }
                    }
                }
            }

            Button(
                onClick = {
                    onSaveConfig(
                        currentConfig.copy(
                            startMin = startMin,
                            endMin = endMin,
                            breakMin = breakMin,
                            colorPreset = selectedColor,
                            iconPreset = selectedIcon,
                            isWorkingStatus = isWorkingStatus,
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_shift_style_btn"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("${selectedKind.titleKk} баптауын сақтау")
            }
        }
    }

    if (pickStart) {
        KazakhTimePickerDialog(
            initialMinutes = startMin,
            titleKk = "Басталу уақыты",
            onConfirm = { startMin = it; pickStart = false },
            onDismiss = { pickStart = false },
        )
    }
    if (pickEnd) {
        KazakhTimePickerDialog(
            initialMinutes = endMin,
            titleKk = "Аяқталу уақыты",
            onConfirm = { endMin = it; pickEnd = false },
            onDismiss = { pickEnd = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSwitcherSheet(
    profiles: List<ShiftProfileEntity>,
    activeProfileId: Long?,
    onSelectProfile: (Long) -> Unit,
    onDeleteProfile: (Long) -> Unit,
    onCreateNewFromTemplates: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Сақталған кестелер",
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = "Бірнеше жұмыс кестесін сақтап, арасында жылдам ауыса аласыз.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            profiles.forEach { profile ->
                val isActive = profile.id == activeProfileId
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_item_${profile.id}")
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            onSelectProfile(profile.id)
                            onDismiss()
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isActive) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                    border = if (isActive) {
                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        null
                    },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = profile.templateName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (isActive) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Белсенді кесте",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (profiles.size > 1) {
                            IconButton(
                                onClick = { onDeleteProfile(profile.id) },
                                modifier = Modifier.testTag("delete_profile_${profile.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Кестені өшіру",
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_profile_from_templates_btn")
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        onDismiss()
                        onCreateNewFromTemplates()
                    },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Text(
                    text = "+ Шаблондардан жаңа кесте құру",
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 14.dp),
                )
            }
        }
    }
}

@Composable
fun KazakhDatePickerDialog(
    initialDate: AppDate,
    titleKk: String = "Күнді таңдаңыз",
    onConfirm: (AppDate) -> Unit,
    onDismiss: () -> Unit,
) {
    var displayedMonth by remember(initialDate) { mutableStateOf(initialDate.toYearMonth()) }
    var selectedDate by remember(initialDate) { mutableStateOf(initialDate) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = titleKk,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(onClick = { displayedMonth = displayedMonth.plusMonths(-1) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Алдыңғы ай",
                        )
                    }
                    Text(
                        text = displayedMonth.formatTitleKk(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    IconButton(onClick = { displayedMonth = displayedMonth.plusMonths(1) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Келесі ай",
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    KazakhCalendarStrings.weekdaysShort.forEach { dayName ->
                        Text(
                            text = dayName,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                val firstDayOfWeek = displayedMonth.firstDay().dayOfWeek // 1..7
                val leadingEmpty = firstDayOfWeek - 1
                val daysInMonth = displayedMonth.lengthOfMonth()
                val totalCells = leadingEmpty + daysInMonth
                val rows = (totalCells + 6) / 7

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (row in 0 until rows) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (col in 0 until 7) {
                                val cellIndex = row * 7 + col
                                val dayNum = cellIndex - leadingEmpty + 1
                                if (dayNum in 1..daysInMonth) {
                                    val cellDate = AppDate(displayedMonth.year, displayedMonth.month, dayNum)
                                    val isSelected = cellDate == selectedDate
                                    val isToday = cellDate == AppDate.today()
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isSelected -> MaterialTheme.colorScheme.primary
                                                    isToday -> MaterialTheme.colorScheme.primaryContainer
                                                    else -> MaterialTheme.colorScheme.surface
                                                }
                                            )
                                            .clickable { selectedDate = cellDate },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = dayNum.toString(),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = MonoFontFamily,
                                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                            ),
                                            color = when {
                                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                                isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                                                else -> MaterialTheme.colorScheme.onSurface
                                            },
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f).height(38.dp))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(selectedDate) },
                modifier = Modifier.testTag("date_picker_confirm"),
            ) {
                Text("Таңдау")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Болдырмау")
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KazakhTimePickerDialog(
    initialMinutes: Int,
    titleKk: String,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val norm = ((initialMinutes % (24 * 60)) + (24 * 60)) % (24 * 60)
    val state = rememberTimePickerState(
        initialHour = norm / 60,
        initialMinute = norm % 60,
        is24Hour = true,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = titleKk, style = MaterialTheme.typography.titleMedium)
        },
        text = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                TimePicker(state = state)
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) {
                Text("Сақтау")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Болдырмау")
            }
        },
    )
}
