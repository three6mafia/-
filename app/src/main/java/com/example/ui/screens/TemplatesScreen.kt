package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppDate
import com.example.model.KazakhCalendarStrings
import com.example.model.PresetShiftTemplates
import com.example.model.ShiftKind
import com.example.model.ShiftPresetTemplate
import com.example.ui.ShiftUiState
import com.example.ui.components.KazakhDatePickerDialog
import com.example.ui.components.PatternStripPreview
import com.example.ui.components.shiftKindIcon
import com.example.ui.theme.LocalShiftColors
import com.example.ui.theme.MonoFontFamily

@Composable
fun TemplatesScreen(
    state: ShiftUiState,
    onApplyPreset: (ShiftPresetTemplate, AppDate, Boolean, String) -> Unit,
    onApplyCustom: (String, List<ShiftKind>, AppDate, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var modeIndex by remember { mutableIntStateOf(0) } // 0 = Дайын шаблондар, 1 = Өз шаблоным
    var selectedCategory by remember { mutableStateOf("Барлығы") }
    var templateToApply by remember { mutableStateOf<ShiftPresetTemplate?>(null) }

    val categories = listOf("Барлығы", "Ауысымдық", "Ауыспалы", "Апталық", "Вахта")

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
                text = "Кесте шаблондары",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Дайын шаблондар", "Өз шаблоным").forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = modeIndex == index,
                        onClick = { modeIndex = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = 2),
                        modifier = Modifier.testTag("template_tab_$index"),
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }

            if (modeIndex == 0) {
                // Category Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            modifier = Modifier.testTag("category_chip_$cat"),
                        )
                    }
                }

                val filtered = if (selectedCategory == "Барлығы") {
                    PresetShiftTemplates.all
                } else {
                    PresetShiftTemplates.all.filter { it.categoryKk == selectedCategory }
                }

                filtered.forEach { template ->
                    val isCurrentlyActive = state.activeProfile?.templateName == template.titleKk
                    PresetTemplateCard(
                        template = template,
                        isCurrentlyActive = isCurrentlyActive,
                        onApplyClick = { templateToApply = template },
                    )
                }
            } else {
                CustomTemplateBuilderSection(
                    activeProfileName = state.activeProfile?.name ?: "Негізгі кесте",
                    onSaveCustom = onApplyCustom,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    val pendingTemplate = templateToApply
    if (pendingTemplate != null) {
        ApplyTemplateBottomSheet(
            template = pendingTemplate,
            activeProfileName = state.activeProfile?.name ?: "Негізгі кесте",
            onConfirm = { startDate, createNew, newName ->
                templateToApply = null
                onApplyPreset(pendingTemplate, startDate, createNew, newName)
            },
            onDismiss = { templateToApply = null },
        )
    }
}

@Composable
private fun PresetTemplateCard(
    template: ShiftPresetTemplate,
    isCurrentlyActive: Boolean,
    onApplyClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("template_card_${template.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isCurrentlyActive) 1.5.dp else 1.dp,
            color = if (isCurrentlyActive) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = "${template.categoryKk} · ${template.pattern.size} күндік цикл",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                if (isCurrentlyActive) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Қолданылуда",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Белсенді",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Text(
                text = template.titleKk,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = template.subtitleKk,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            PatternStripPreview(pattern = template.pattern)

            Button(
                onClick = onApplyClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apply_template_${template.id}"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Кестеге қолдану")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ApplyTemplateBottomSheet(
    template: ShiftPresetTemplate,
    activeProfileName: String,
    onConfirm: (AppDate, Boolean, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var startDate by remember { mutableStateOf(AppDate.today()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var createNewProfile by remember { mutableStateOf(false) }
    var newProfileName by remember { mutableStateOf(template.titleKk.substringBefore(" (")) }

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
                text = template.titleKk,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Цикл қай күннен басталатынын таңдаңыз (1-күн):",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (!template.alignToMonday) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pick_start_date_btn"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Басталу күні: ${startDate.formatFullKk()}")
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                ) {
                    Text(
                        text = "5/2 кестесі автоматты түрде Дүйсенбі–Жұма күндеріне тураланады.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            // Live 7-day cycle preview
            val previewStart = if (template.alignToMonday) {
                AppDate.fromEpochDay(startDate.epochDay - (startDate.dayOfWeek - 1))
            } else startDate
            UpcomingSevenDaysPreview(startDate = previewStart, pattern = template.pattern)

            HorizontalDivider()

            Text(
                text = "Қайда сақтау керек?",
                style = MaterialTheme.typography.titleSmall,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { createNewProfile = false }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = !createNewProfile,
                    onClick = { createNewProfile = false },
                )
                Text("Қазіргі кестені жаңарту ($activeProfileName)")
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { createNewProfile = true }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = createNewProfile,
                    onClick = { createNewProfile = true },
                )
                Text("Жаңа кесте профилі ретінде құру")
            }

            if (createNewProfile) {
                OutlinedTextField(
                    value = newProfileName,
                    onValueChange = { newProfileName = it },
                    label = { Text("Жаңа кесте атауы") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
            }

            Button(
                onClick = { onConfirm(startDate, createNewProfile, newProfileName) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("confirm_apply_template_btn"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Сақтау және күнтізбеге өту")
            }
        }
    }

    if (showDatePicker) {
        KazakhDatePickerDialog(
            initialDate = startDate,
            titleKk = "Цикл басталу күнін таңдаңыз",
            onConfirm = {
                startDate = it
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomTemplateBuilderSection(
    activeProfileName: String,
    onSaveCustom: (String, List<ShiftKind>, AppDate, Boolean) -> Unit,
) {
    var name by remember { mutableStateOf("Жеке ауысым кестесі") }
    var startDate by remember { mutableStateOf(AppDate.today()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var createNewProfile by remember { mutableStateOf(false) }
    val customPattern = remember {
        mutableStateListOf(
            ShiftKind.DAY,
            ShiftKind.NIGHT,
            ShiftKind.OFF,
            ShiftKind.OFF,
        )
    }
    val shiftColors = LocalShiftColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Өз цикліңізді құрастырыңыз",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Кесте атауы") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_template_name"),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )

            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("1-күн: ${startDate.formatFullKk()}")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Цикл реттілігі (${customPattern.size} күн)",
                    style = MaterialTheme.typography.titleSmall,
                )
                if (customPattern.isNotEmpty()) {
                    TextButton(onClick = { customPattern.clear() }) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = "Тазалау",
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Тазалау")
                    }
                }
            }

            if (customPattern.isEmpty()) {
                Text(
                    text = "Төмендегі батырмалар арқылы цикл күндерін қосыңыз.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    customPattern.forEachIndexed { idx, kind ->
                        val palette = shiftColors.forKind(kind)
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { customPattern.removeAt(idx) },
                            shape = RoundedCornerShape(10.dp),
                            color = palette.container,
                            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.4f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "${idx + 1}: ${kind.shortCodeKk}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = palette.content,
                                )
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Өшіру",
                                    modifier = Modifier.size(14.dp),
                                    tint = palette.content,
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "Күн қосу:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    ShiftKind.DAY,
                    ShiftKind.NIGHT,
                    ShiftKind.FULL_24H,
                    ShiftKind.REGULAR_8H,
                    ShiftKind.OFF,
                ).forEach { kind ->
                    val palette = shiftColors.forKind(kind)
                    Surface(
                        modifier = Modifier
                            .testTag("add_cycle_step_${kind.name}")
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                if (customPattern.size < 60) {
                                    customPattern.add(kind)
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = palette.container,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = palette.content,
                            )
                            Icon(
                                imageVector = shiftKindIcon(kind),
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = palette.content,
                            )
                            Text(
                                text = kind.titleKk,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.content,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            if (customPattern.isNotEmpty()) {
                UpcomingSevenDaysPreview(startDate = startDate, pattern = customPattern.toList())
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { createNewProfile = !createNewProfile }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = !createNewProfile,
                    onClick = { createNewProfile = false },
                )
                Text(
                    text = "Қазіргіге ($activeProfileName)",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f),
                )
                RadioButton(
                    selected = createNewProfile,
                    onClick = { createNewProfile = true },
                )
                Text(
                    text = "Жаңа кесте",
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Button(
                onClick = {
                    if (customPattern.isNotEmpty()) {
                        onSaveCustom(name, customPattern.toList(), startDate, createNewProfile)
                    }
                },
                enabled = customPattern.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_custom_template_btn"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Жеке кестені сақтау")
            }
        }
    }

    if (showDatePicker) {
        KazakhDatePickerDialog(
            initialDate = startDate,
            titleKk = "Басталу күнін таңдаңыз",
            onConfirm = {
                startDate = it
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }
}

@Composable
private fun UpcomingSevenDaysPreview(
    startDate: AppDate,
    pattern: List<ShiftKind>,
) {
    if (pattern.isEmpty()) return
    val shiftColors = LocalShiftColors.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Алғашқы 7 күннің көрінісі:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            for (offset in 0 until 7) {
                val date = startDate.plusDays(offset)
                val kind = pattern[offset % pattern.size]
                val palette = shiftColors.forKind(kind)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.container)
                        .border(0.5.dp, palette.accent.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = KazakhCalendarStrings.weekdaysShort[date.dayOfWeek - 1],
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.content.copy(alpha = 0.75f),
                    )
                    Text(
                        text = date.day.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = palette.content,
                    )
                    Icon(
                        imageVector = shiftKindIcon(kind),
                        contentDescription = kind.titleKk,
                        tint = palette.content,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (kind.isWorking) "Жұмыс" else "Дем.",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = palette.content,
                    )
                }
            }
        }
    }
}
