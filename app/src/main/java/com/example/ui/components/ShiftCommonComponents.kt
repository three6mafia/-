package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.model.ShiftKind
import com.example.model.YearMonth
import com.example.ui.theme.LocalShiftColors
import com.example.ui.theme.MonoFontFamily

fun shiftKindIcon(kind: ShiftKind): ImageVector = when (kind) {
    ShiftKind.DAY -> Icons.Filled.WbSunny
    ShiftKind.NIGHT -> Icons.Filled.NightsStay
    ShiftKind.FULL_24H -> Icons.Filled.Schedule
    ShiftKind.REGULAR_8H -> Icons.Filled.WorkOutline
    ShiftKind.OVERTIME -> Icons.Filled.MoreTime
    ShiftKind.VACATION -> Icons.Filled.BeachAccess
    ShiftKind.SICK_LEAVE -> Icons.Filled.LocalHospital
    ShiftKind.OFF -> Icons.Filled.SelfImprovement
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
