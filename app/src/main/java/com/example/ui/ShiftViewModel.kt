package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppSettingsEntity
import com.example.data.DayOverrideEntity
import com.example.data.JumysDatabase
import com.example.data.ShiftProfileEntity
import com.example.data.ShiftRepository
import com.example.model.AppAccentTheme
import com.example.model.AppDate
import com.example.model.MonthSummary
import com.example.model.PresetShiftTemplates
import com.example.model.ResolvedDayShift
import com.example.model.SalaryMode
import com.example.model.ShiftKind
import com.example.model.ShiftPresetTemplate
import com.example.model.ShiftTypeTimeConfig
import com.example.model.YearMonth
import com.example.model.formatHoursCompact
import com.example.notifications.ShiftReminderScheduler
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab(val titleKk: String) {
    CALENDAR("Күнтізбе"),
    TEMPLATES("Шаблондар"),
    STATS("Санақ"),
    SETTINGS("Баптау"),
}

data class NoteEntryUi(
    val date: AppDate,
    val resolvedShift: ResolvedDayShift,
)

data class ShiftUiState(
    val isLoading: Boolean = true,
    val selectedTab: MainTab = MainTab.CALENDAR,
    val displayedMonth: YearMonth = YearMonth.current(),
    val today: AppDate = AppDate.today(),
    val selectedDate: AppDate? = null,
    val isPaintMode: Boolean = false,
    val paintBrushKind: ShiftKind? = ShiftKind.DAY, // null = шаблонға қайтару
    val profiles: List<ShiftProfileEntity> = emptyList(),
    val activeProfile: ShiftProfileEntity? = null,
    val overrides: Map<Long, DayOverrideEntity> = emptyMap(),
    val shiftTypeConfigs: Map<ShiftKind, ShiftTypeTimeConfig> = emptyMap(),
    val settings: AppSettingsEntity = AppSettingsEntity(),
    val monthDaysResolved: List<ResolvedDayShift> = emptyList(),
    val todayResolved: ResolvedDayShift? = null,
    val nextWorkingShift: ResolvedDayShift? = null,
    val monthSummary: MonthSummary? = null,
    val yearlySummaries: List<MonthSummary> = emptyList(),
    val notesList: List<NoteEntryUi> = emptyList(),
    val snackbarMessage: String? = null,
) {
    val themePreference: ThemePreference
        get() = ThemePreference.entries.firstOrNull { it.name == settings.themePreference }
            ?: ThemePreference.SYSTEM

    val accentTheme: AppAccentTheme
        get() = AppAccentTheme.fromNameOrDefault(settings.accentThemeKey)
}

private data class LocalNavState(
    val selectedTab: MainTab = MainTab.CALENDAR,
    val displayedMonth: YearMonth = YearMonth.current(),
    val selectedDate: AppDate? = null,
    val isPaintMode: Boolean = false,
    val paintBrushKind: ShiftKind? = ShiftKind.DAY,
    val snackbarMessage: String? = null,
)

class ShiftViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ShiftRepository by lazy {
        val db = JumysDatabase.getInstance(application)
        ShiftRepository(db.shiftDao())
    }

    private val navState = MutableStateFlow(LocalNavState())

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val activeOverridesFlow = repository.activeProfile.flatMapLatest { profile ->
        if (profile == null) flowOf(emptyMap()) else repository.observeOverrides(profile.id)
    }

    val uiState: StateFlow<ShiftUiState> = combine(
        navState,
        repository.profiles,
        repository.activeProfile,
        activeOverridesFlow,
        repository.shiftTypeConfigs,
        repository.settings,
    ) { array ->
        val nav = array[0] as LocalNavState
        @Suppress("UNCHECKED_CAST")
        val profiles = array[1] as List<ShiftProfileEntity>
        val activeProfile = array[2] as ShiftProfileEntity?
        @Suppress("UNCHECKED_CAST")
        val overrides = array[3] as Map<Long, DayOverrideEntity>
        @Suppress("UNCHECKED_CAST")
        val configs = array[4] as Map<ShiftKind, ShiftTypeTimeConfig>
        val settings = array[5] as AppSettingsEntity

        val today = AppDate.today()
        if (activeProfile == null) {
            return@combine ShiftUiState(
                isLoading = false,
                selectedTab = nav.selectedTab,
                displayedMonth = nav.displayedMonth,
                today = today,
                selectedDate = nav.selectedDate,
                isPaintMode = nav.isPaintMode,
                paintBrushKind = nav.paintBrushKind,
                profiles = profiles,
                shiftTypeConfigs = configs,
                settings = settings,
                snackbarMessage = nav.snackbarMessage,
            )
        }

        val month = nav.displayedMonth
        val daysInMonth = month.lengthOfMonth()
        val monthDaysResolved = (1..daysInMonth).map { day ->
            ShiftRepository.resolveDay(
                date = AppDate(month.year, month.month, day),
                profile = activeProfile,
                overrides = overrides,
                configs = configs,
            )
        }

        val todayResolved = ShiftRepository.resolveDay(today, activeProfile, overrides, configs)
        val nextWorkingShift = (1..45).asSequence()
            .map { offset ->
                ShiftRepository.resolveDay(today.plusDays(offset), activeProfile, overrides, configs)
            }
            .firstOrNull { it.isWorkingDay }

        val monthSummary = ShiftRepository.calculateMonthSummary(
            yearMonth = month,
            profile = activeProfile,
            overrides = overrides,
            configs = configs,
        )

        val yearlySummaries = (1..12).map { m ->
            ShiftRepository.calculateMonthSummary(
                yearMonth = YearMonth(month.year, m),
                profile = activeProfile,
                overrides = overrides,
                configs = configs,
            )
        }

        val notesList = overrides.values
            .filter { it.note.isNotBlank() }
            .sortedByDescending { it.epochDay }
            .map { ov ->
                val date = AppDate.fromEpochDay(ov.epochDay)
                NoteEntryUi(
                    date = date,
                    resolvedShift = ShiftRepository.resolveDay(date, activeProfile, overrides, configs),
                )
            }

        ShiftUiState(
            isLoading = false,
            selectedTab = nav.selectedTab,
            displayedMonth = month,
            today = today,
            selectedDate = nav.selectedDate,
            isPaintMode = nav.isPaintMode,
            paintBrushKind = nav.paintBrushKind,
            profiles = profiles,
            activeProfile = activeProfile,
            overrides = overrides,
            shiftTypeConfigs = configs,
            settings = settings,
            monthDaysResolved = monthDaysResolved,
            todayResolved = todayResolved,
            nextWorkingShift = nextWorkingShift,
            monthSummary = monthSummary,
            yearlySummaries = yearlySummaries,
            notesList = notesList,
            snackbarMessage = nav.snackbarMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ShiftUiState(),
    )

    fun selectTab(tab: MainTab) {
        navState.update { it.copy(selectedTab = tab, selectedDate = null) }
    }

    fun previousMonth() {
        navState.update { it.copy(displayedMonth = it.displayedMonth.plusMonths(-1)) }
    }

    fun nextMonth() {
        navState.update { it.copy(displayedMonth = it.displayedMonth.plusMonths(1)) }
    }

    fun jumpToToday() {
        val today = AppDate.today()
        navState.update {
            it.copy(
                displayedMonth = today.toYearMonth(),
                selectedDate = if (it.isPaintMode) null else today,
            )
        }
    }

    fun togglePaintMode() {
        navState.update {
            it.copy(isPaintMode = !it.isPaintMode, selectedDate = null)
        }
    }

    fun selectPaintBrush(kind: ShiftKind?) {
        navState.update { it.copy(paintBrushKind = kind) }
    }

    fun onDayClicked(date: AppDate) {
        val currentNav = navState.value
        val activeProfile = uiState.value.activeProfile ?: return
        if (currentNav.isPaintMode) {
            viewModelScope.launch {
                repository.quickPaintDay(
                    profileId = activeProfile.id,
                    epochDay = date.epochDay,
                    shiftKind = currentNav.paintBrushKind,
                )
            }
        } else {
            navState.update { it.copy(selectedDate = date) }
        }
    }

    fun dismissDaySheet() {
        navState.update { it.copy(selectedDate = null) }
    }

    fun saveDayOverride(
        date: AppDate,
        shiftKind: ShiftKind?,
        customStartMin: Int?,
        customEndMin: Int?,
        customBreakMin: Int?,
        extraOvertimeHours: Double,
        note: String,
    ) {
        val profile = uiState.value.activeProfile ?: return
        viewModelScope.launch {
            repository.setDayOverride(
                profileId = profile.id,
                epochDay = date.epochDay,
                shiftKind = shiftKind,
                customStartMin = customStartMin,
                customEndMin = customEndMin,
                customBreakMin = customBreakMin,
                extraOvertimeHours = extraOvertimeHours,
                note = note,
            )
            navState.update {
                it.copy(selectedDate = null, snackbarMessage = "${date.formatShortKk()} сақталды")
            }
        }
    }

    fun resetDayToTemplate(date: AppDate) {
        val profile = uiState.value.activeProfile ?: return
        viewModelScope.launch {
            repository.clearDayOverride(profile.id, date.epochDay)
            navState.update {
                it.copy(selectedDate = null, snackbarMessage = "${date.formatShortKk()} шаблонға қайтарылды")
            }
        }
    }

    fun applyPresetTemplate(
        template: ShiftPresetTemplate,
        startDate: AppDate,
        createNewProfile: Boolean = false,
        newProfileName: String = "",
    ) {
        val effectiveStartEpoch = if (template.alignToMonday) {
            val today = startDate
            today.epochDay - (today.dayOfWeek - 1)
        } else {
            startDate.epochDay
        }

        viewModelScope.launch {
            val active = uiState.value.activeProfile
            if (createNewProfile || active == null) {
                val title = newProfileName.trim().ifEmpty { template.titleKk.substringBefore(" (") }
                repository.createProfile(
                    name = title,
                    templateName = template.titleKk,
                    pattern = template.pattern,
                    startEpochDay = effectiveStartEpoch,
                    activate = true,
                )
            } else {
                repository.applyPatternToProfile(
                    profile = active,
                    templateName = template.titleKk,
                    pattern = template.pattern,
                    startEpochDay = effectiveStartEpoch,
                )
            }
            navState.update {
                it.copy(
                    selectedTab = MainTab.CALENDAR,
                    snackbarMessage = "«${template.titleKk}» шаблоны қолданылды",
                )
            }
        }
    }

    fun applyCustomTemplate(
        templateName: String,
        pattern: List<ShiftKind>,
        startDate: AppDate,
        createNewProfile: Boolean,
    ) {
        if (pattern.isEmpty()) return
        viewModelScope.launch {
            val cleanName = templateName.trim().ifEmpty { "Жеке кесте" }
            val active = uiState.value.activeProfile
            if (createNewProfile || active == null) {
                repository.createProfile(
                    name = cleanName,
                    templateName = cleanName,
                    pattern = pattern,
                    startEpochDay = startDate.epochDay,
                    activate = true,
                )
            } else {
                repository.applyPatternToProfile(
                    profile = active,
                    templateName = cleanName,
                    pattern = pattern,
                    startEpochDay = startDate.epochDay,
                )
            }
            navState.update {
                it.copy(
                    selectedTab = MainTab.CALENDAR,
                    snackbarMessage = "«$cleanName» кестесі сақталды",
                )
            }
        }
    }

    fun switchProfile(profileId: Long) {
        viewModelScope.launch {
            repository.switchActiveProfile(profileId)
        }
    }

    fun renameActiveProfile(newName: String) {
        val profile = uiState.value.activeProfile ?: return
        viewModelScope.launch {
            repository.renameProfile(profile, newName)
            navState.update { it.copy(snackbarMessage = "Кесте атауы жаңартылды") }
        }
    }

    fun deleteProfile(profileId: Long) {
        viewModelScope.launch {
            repository.deleteProfile(profileId)
            navState.update { it.copy(snackbarMessage = "Кесте өшірілді") }
        }
    }

    fun updateSalaryConfig(
        salaryMode: SalaryMode,
        rateAmount: Double,
        nightMultiplier: Double,
        overtimeMultiplier: Double,
        monthlyBonus: Double,
        applyDeductions: Boolean,
        deductionPercent: Double,
    ) {
        val profile = uiState.value.activeProfile ?: return
        viewModelScope.launch {
            repository.updateSalaryConfig(
                profile = profile,
                salaryMode = salaryMode,
                rateAmount = rateAmount,
                nightMultiplier = nightMultiplier,
                overtimeMultiplier = overtimeMultiplier,
                monthlyBonus = monthlyBonus,
                applyDeductions = applyDeductions,
                deductionPercent = deductionPercent,
            )
            navState.update { it.copy(snackbarMessage = "Жалақы баптаулары сақталды") }
        }
    }

    fun updateShiftTypeConfig(config: ShiftTypeTimeConfig) {
        viewModelScope.launch {
            repository.updateShiftTypeConfig(config)
            navState.update { it.copy(snackbarMessage = "${config.shiftKind.titleKk} уақыты сақталды") }
        }
    }

    fun updateThemePreference(preference: ThemePreference) {
        viewModelScope.launch {
            repository.updateSettings(
                uiState.value.settings.copy(themePreference = preference.name)
            )
        }
    }

    fun updateAccentTheme(accent: AppAccentTheme) {
        viewModelScope.launch {
            repository.updateSettings(
                uiState.value.settings.copy(accentThemeKey = accent.name)
            )
            navState.update { it.copy(snackbarMessage = "Негізгі түс жаңартылды") }
        }
    }

    fun updateShowHoursInCalendar(showHours: Boolean) {
        viewModelScope.launch {
            repository.updateSettings(
                uiState.value.settings.copy(showHoursInCalendar = showHours)
            )
        }
    }

    fun updateReminderSettings(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.updateSettings(
                uiState.value.settings.copy(
                    reminderEnabled = enabled,
                    reminderHour = hour,
                    reminderMinute = minute,
                )
            )
            val context = getApplication<Application>()
            if (enabled) {
                ShiftReminderScheduler.scheduleDailyReminder(context, hour, minute)
                navState.update {
                    it.copy(
                        snackbarMessage = "Еске салғыш %02d:%02d-ге қосылды".format(hour, minute)
                    )
                }
            } else {
                ShiftReminderScheduler.cancelReminder(context)
                navState.update { it.copy(snackbarMessage = "Еске салғыш өшірілді") }
            }
        }
    }

    fun clearSnackbar() {
        navState.update { it.copy(snackbarMessage = null) }
    }

    fun buildMonthlyShareText(): String {
        val state = uiState.value
        val profile = state.activeProfile ?: return ""
        val month = state.displayedMonth
        val summary = state.monthSummary
        return buildString {
            appendLine("📅 Жұмыс кестесі: ${profile.name}")
            appendLine("Ай: ${month.formatTitleKk()}")
            appendLine("Шаблон: ${profile.templateName}")
            appendLine("────────────────────")
            state.monthDaysResolved.forEach { day ->
                val marker = when (day.effectiveKind) {
                    ShiftKind.OFF -> "⚪"
                    ShiftKind.DAY -> "☀️"
                    ShiftKind.NIGHT -> "🌙"
                    ShiftKind.FULL_24H -> "🔴"
                    ShiftKind.REGULAR_8H -> "🟢"
                    ShiftKind.OVERTIME -> "🟠"
                    ShiftKind.VACATION -> "🏖️"
                    ShiftKind.SICK_LEAVE -> "🏥"
                }
                val dateLabel = "%02d.%02d (%s)".format(
                    day.date.day,
                    day.date.month,
                    com.example.model.KazakhCalendarStrings.weekdaysShort[day.date.dayOfWeek - 1]
                )
                val notePart = if (day.note.isNotBlank()) " — ${day.note}" else ""
                appendLine("$dateLabel: $marker ${day.effectiveKind.titleKk} (${day.timeRangeTextKk})$notePart")
            }
            if (summary != null) {
                appendLine("────────────────────")
                appendLine("Жұмыс күндері: ${summary.workDaysCount}")
                appendLine("Жалпы сағат: ${formatHoursCompact(summary.totalWorkHours)} сағ")
                if (summary.nightHours > 0) {
                    appendLine("Түнгі сағат: ${formatHoursCompact(summary.nightHours)} сағ")
                }
                appendLine("Болжамды табыс: ${formatTenge(summary.netEarningsTenge)}")
            }
        }
    }
}

fun formatTenge(amount: Double): String {
    val rounded = kotlin.math.round(amount).toLong()
    val str = rounded.toString()
    val grouped = buildString {
        for (i in str.indices) {
            append(str[i])
            val remaining = str.length - 1 - i
            if (remaining > 0 && remaining % 3 == 0 && str[i] != '-') {
                append(' ')
            }
        }
    }
    return "$grouped ₸"
}
