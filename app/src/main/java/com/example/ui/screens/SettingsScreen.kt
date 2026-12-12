package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.NotificationsActive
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.AppDate
import com.example.model.ShiftKind
import com.example.model.ShiftTypeTimeConfig
import com.example.model.formatHoursCompact
import com.example.model.formatMinutesAsTime
import com.example.ui.ShiftUiState
import com.example.ui.components.KazakhTimePickerDialog
import com.example.ui.components.ShiftKindPill
import com.example.ui.components.shiftKindIcon
import com.example.ui.theme.LocalShiftColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ThemePreference

@Composable
fun SettingsScreen(
    state: ShiftUiState,
    onOpenProfileSwitcher: () -> Unit,
    onRenameActiveProfile: (String) -> Unit,
    onUpdateShiftTypeConfig: (ShiftTypeTimeConfig) -> Unit,
    onUpdateThemePreference: (ThemePreference) -> Unit,
    onUpdateReminder: (Boolean, Int, Int) -> Unit,
    onOpenNoteDate: (AppDate) -> Unit,
    onShareSchedule: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showRenameDialog by remember { mutableStateOf(false) }
    var editingShiftConfig by remember { mutableStateOf<ShiftTypeTimeConfig?>(null) }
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

            // Shift Type Default Hours Section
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
                        text = "Ауысым түрлерінің уақыты",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Әр ауысым түріне стандартты басталу, аяқталу уақыты мен үзілісті орнатыңыз.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    listOf(
                        ShiftKind.DAY,
                        ShiftKind.NIGHT,
                        ShiftKind.FULL_24H,
                        ShiftKind.REGULAR_8H,
                        ShiftKind.OVERTIME,
                    ).forEach { kind ->
                        val cfg = state.shiftTypeConfigs[kind] ?: ShiftTypeTimeConfig(
                            kind,
                            kind.defaultStartMin,
                            kind.defaultEndMin,
                            kind.defaultBreakMin,
                        )
                        val palette = LocalShiftColors.current.forKind(kind)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_shift_cfg_${kind.name}")
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { editingShiftConfig = cfg },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = shiftKindIcon(kind),
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = kind.titleKk,
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = "${formatMinutesAsTime(cfg.startMin)} – ${formatMinutesAsTime(cfg.endMin)} · үзіліс ${cfg.breakMin} мин",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = "${formatHoursCompact(cfg.netMinutes / 60.0)} с",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }

            // Reminder & Appearance Card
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

    val cfgToEdit = editingShiftConfig
    if (cfgToEdit != null) {
        EditShiftTypeConfigDialog(
            config = cfgToEdit,
            onSave = { updated ->
                editingShiftConfig = null
                onUpdateShiftTypeConfig(updated)
            },
            onDismiss = { editingShiftConfig = null },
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

@Composable
private fun EditShiftTypeConfigDialog(
    config: ShiftTypeTimeConfig,
    onSave: (ShiftTypeTimeConfig) -> Unit,
    onDismiss: () -> Unit,
) {
    var startMin by remember(config) { mutableIntStateOf(config.startMin) }
    var endMin by remember(config) { mutableIntStateOf(config.endMin) }
    var breakMin by remember(config) { mutableIntStateOf(config.breakMin) }
    var pickStart by remember { mutableStateOf(false) }
    var pickEnd by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${config.shiftKind.titleKk} уақыты") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { pickStart = true },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Басталуы: ${formatMinutesAsTime(startMin)}")
                }
                OutlinedButton(
                    onClick = { pickEnd = true },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Аяқталуы: ${formatMinutesAsTime(endMin)}")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Үзіліс: $breakMin мин")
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
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(config.copy(startMin = startMin, endMin = endMin, breakMin = breakMin))
            }) {
                Text("Сақтау")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Болдырмау")
            }
        },
    )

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
