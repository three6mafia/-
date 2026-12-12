package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.AppAccentTheme
import com.example.model.AppDate
import com.example.model.ShiftKind
import com.example.model.ShiftTypeTimeConfig
import com.example.model.formatHoursCompact
import com.example.model.formatMinutesAsTime
import com.example.ui.ShiftUiState
import com.example.ui.components.KazakhTimePickerDialog
import com.example.ui.components.ShiftKindPill
import com.example.ui.components.ShiftStyleAndTimeSheet
import com.example.ui.components.shiftKindIcon
import com.example.ui.theme.LocalShiftColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ThemePreference

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: ShiftUiState,
    onOpenProfileSwitcher: () -> Unit,
    onRenameActiveProfile: (String) -> Unit,
    onUpdateShiftTypeConfig: (ShiftTypeTimeConfig) -> Unit,
    onUpdateThemePreference: (ThemePreference) -> Unit,
    onUpdateAccentTheme: (AppAccentTheme) -> Unit,
    onUpdateShowHoursInCalendar: (Boolean) -> Unit,
    onUpdateReminder: (Boolean, Int, Int) -> Unit,
    onOpenNoteDate: (AppDate) -> Unit,
    onShareSchedule: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showRenameDialog by remember { mutableStateOf(false) }
    var editingShiftKind by remember { mutableStateOf<ShiftKind?>(null) }
    var showReminderTimePicker by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            onUpdateReminder(true, state.settings.reminderHour, state.settings.reminderMinute)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Баптаулар және ескертпелер",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )

            // Active Schedule Management
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Белсенді кесте профилі",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.activeProfile?.name ?: "Негізгі кесте",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "${state.activeProfile?.templateName ?: ""} · Барлығы ${state.profiles.size} кесте",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { showRenameDialog = true }) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Атауын өзгерту",
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onOpenProfileSwitcher,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SwapHoriz,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ауыстыру")
                        }
                        OutlinedButton(
                            onClick = onShareSchedule,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Бөлісу")
                        }
                    }
                }
            }

            // Shift Types: Colors, Icons, Work/Rest & Hours
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Ауысым түстері, белгішелері мен уақыты",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = "Кез келген ауысымның түсін, белгішесін, уақытын және «Жұмыс» / «Демалыс» күйін өзгертіңіз.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    ShiftKind.entries.forEach { kind ->
                        val cfg = state.shiftTypeConfigs[kind] ?: ShiftTypeTimeConfig(
                            shiftKind = kind,
                            startMin = kind.defaultStartMin,
                            endMin = kind.defaultEndMin,
                            breakMin = kind.defaultBreakMin,
                        )
                        val palette = LocalShiftColors.current.forKind(kind)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_shift_cfg_${kind.name}")
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { editingShiftKind = kind },
                            shape = RoundedCornerShape(14.dp),
                            color = palette.container.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.3f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.container),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = shiftKindIcon(kind),
                                        contentDescription = null,
                                        tint = palette.content,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = kind.titleKk,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.content,
                                    )
                                    Text(
                                        text = if (cfg.isWorkingStatus) {
                                            "Жұмыс · ${formatMinutesAsTime(cfg.startMin)} – ${formatMinutesAsTime(cfg.endMin)}"
                                        } else {
                                            "Демалыс · ${cfg.colorPreset.titleKk}"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                        color = palette.content.copy(alpha = 0.85f),
                                    )
                                }
                                Text(
                                    text = if (cfg.isWorkingStatus) "${formatHoursCompact(cfg.netMinutes / 60.0)} с" else "Демалыс",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = palette.content,
                                )
                            }
                        }
                    }
                }
            }

            // Reminder & Appearance Card (Theme, Accent Color, Calendar Cell Mode)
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Column {
                                Text(
                                    text = "Күнделікті еске салғыш",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "Келесі күннің ауысымы туралы кешкі хабарлама",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Switch(
                            checked = state.settings.reminderEnabled,
                            onCheckedChange = { enable ->
                                if (enable) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS,
                                        ) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onUpdateReminder(
                                            true,
                                            state.settings.reminderHour,
                                            state.settings.reminderMinute,
                                        )
                                    }
                                } else {
                                    onUpdateReminder(
                                        false,
                                        state.settings.reminderHour,
                                        state.settings.reminderMinute,
                                    )
                                }
                            },
                            modifier = Modifier.testTag("reminder_switch"),
                        )
                    }

                    if (state.settings.reminderEnabled) {
                        OutlinedButton(
                            onClick = { showReminderTimePicker = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Еске салу уақыты: %02d:%02d".format(
                                    state.settings.reminderHour,
                                    state.settings.reminderMinute,
                                ),
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                            )
                        }
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Күнтізбеде сағат санын көрсету",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "Өшірулі болса, «Жұмыс» / «Демалыс» жазуы көрсетіледі",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = state.settings.showHoursInCalendar,
                            onCheckedChange = onUpdateShowHoursInCalendar,
                            modifier = Modifier.testTag("show_hours_in_calendar_switch"),
                        )
                    }

                    HorizontalDivider()

                    Text(
                        text = "Қолданбаның негізгі түсі",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AppAccentTheme.entries.forEach { accent ->
                            val isSelected = state.accentTheme == accent
                            val swatchColor = Color(accent.primaryLightHex)
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .testTag("app_accent_${accent.name}")
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(
                                        width = if (isSelected) 3.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape,
                                    )
                                    .clickable { onUpdateAccentTheme(accent) },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = accent.titleKk,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider()

                    Text(
                        text = "Қолданба безендірілуі",
                        style = MaterialTheme.typography.titleSmall,
                    )

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ThemePreference.entries.forEachIndexed { idx, pref ->
                            SegmentedButton(
                                selected = state.themePreference == pref,
                                onClick = { onUpdateThemePreference(pref) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = idx,
                                    count = ThemePreference.entries.size,
                                ),
                                modifier = Modifier.testTag("theme_pref_${pref.name}"),
                            ) {
                                Text(pref.labelKk, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Saved Notes Log
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EditNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Барлық ескертпелер (${state.notesList.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    if (state.notesList.isEmpty()) {
                        Text(
                            text = "Әзірге ескертпе жоқ. Күнтізбеден кез келген күнді басып, ескертпе қоса аласыз.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        state.notesList.forEach { entry ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenNoteDate(entry.date) },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = entry.date.formatFullKk(),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        ShiftKindPill(kind = entry.resolvedShift.effectiveKind)
                                    }
                                    Text(
                                        text = entry.resolvedShift.note,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showRenameDialog) {
        var newName by remember(state.activeProfile?.name) {
            mutableStateOf(state.activeProfile?.name ?: "")
        }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Кесте атауын өзгерту") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Жаңа атау") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRenameActiveProfile(newName)
                    showRenameDialog = false
                }) {
                    Text("Сақтау")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Болдырмау")
                }
            },
        )
    }

    val editKind = editingShiftKind
    if (editKind != null) {
        ShiftStyleAndTimeSheet(
            configs = state.shiftTypeConfigs,
            initialKind = editKind,
            onSaveConfig = { updated ->
                editingShiftKind = null
                onUpdateShiftTypeConfig(updated)
            },
            onDismiss = { editingShiftKind = null },
        )
    }

    if (showReminderTimePicker) {
        KazakhTimePickerDialog(
            initialMinutes = state.settings.reminderHour * 60 + state.settings.reminderMinute,
            titleKk = "Еске салу уақытын таңдаңыз",
            onConfirm = { mins ->
                showReminderTimePicker = false
                onUpdateReminder(true, mins / 60, mins % 60)
            },
            onDismiss = { showReminderTimePicker = false },
        )
    }
}
