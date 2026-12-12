package com.example.data

import com.example.model.AppDate
import com.example.model.MonthSummary
import com.example.model.PresetShiftTemplates
import com.example.model.ResolvedDayShift
import com.example.model.SalaryMode
import com.example.model.ShiftColorPreset
import com.example.model.ShiftIconPreset
import com.example.model.ShiftKind
import com.example.model.ShiftTypeTimeConfig
import com.example.model.YearMonth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ShiftRepository(private val dao: ShiftDao) {

    val profiles: Flow<List<ShiftProfileEntity>> = dao.observeAllProfiles()

    val activeProfile: Flow<ShiftProfileEntity?> = dao.observeActiveProfile()

    val shiftTypeConfigs: Flow<Map<ShiftKind, ShiftTypeTimeConfig>> =
        dao.observeShiftTypeConfigs().map { list ->
            val map = ShiftKind.entries.associateWith { kind ->
                ShiftTypeTimeConfig(
                    shiftKind = kind,
                    startMin = kind.defaultStartMin,
                    endMin = kind.defaultEndMin,
                    breakMin = kind.defaultBreakMin,
                    colorPreset = ShiftColorPreset.defaultFor(kind),
                    iconPreset = ShiftIconPreset.defaultFor(kind),
                    isWorkingStatus = kind.isWorking,
                )
            }.toMutableMap()
            list.forEach { entity ->
                val kind = ShiftKind.fromNameOrDefault(entity.shiftKind)
                map[kind] = ShiftTypeTimeConfig(
                    shiftKind = kind,
                    startMin = entity.startMin,
                    endMin = entity.endMin,
                    breakMin = entity.breakMin,
                    colorPreset = ShiftColorPreset.fromNameOrDefault(entity.colorKey, kind),
                    iconPreset = ShiftIconPreset.fromNameOrDefault(entity.iconKey, kind),
                    isWorkingStatus = entity.isWorkingOverride ?: kind.isWorking,
                )
            }
            map
        }

    val settings: Flow<AppSettingsEntity> =
        dao.observeSettings().map { it ?: AppSettingsEntity() }

    fun observeOverrides(profileId: Long): Flow<Map<Long, DayOverrideEntity>> =
        dao.observeOverridesForProfile(profileId).map { list ->
            list.associateBy { it.epochDay }
        }

    suspend fun ensureInitialized() {
        val existingProfiles = dao.getAllProfilesOnce()
        if (existingProfiles.isEmpty()) {
            val defaultTemplate = PresetShiftTemplates.all.first() // 1/3 (24h)
            val todayEpoch = AppDate.today().epochDay
            val id = dao.insertProfile(
                ShiftProfileEntity(
                    name = "Негізгі кесте",
                    templateName = defaultTemplate.titleKk,
                    patternSerialized = defaultTemplate.pattern.joinToString(",") { it.name },
                    startEpochDay = todayEpoch,
                    isActive = true,
                    salaryMode = SalaryMode.PER_SHIFT.name,
                    rateAmount = 24000.0,
                    nightMultiplier = 1.5,
                    overtimeMultiplier = 1.5,
                )
            )
            dao.setActiveProfile(id)
        } else if (existingProfiles.none { it.isActive }) {
            dao.setActiveProfile(existingProfiles.first().id)
        }

        if (dao.getShiftTypeConfigsOnce().isEmpty()) {
            ShiftKind.entries.forEach { kind ->
                dao.upsertShiftTypeConfig(
                    ShiftTypeConfigEntity(
                        shiftKind = kind.name,
                        startMin = kind.defaultStartMin,
                        endMin = kind.defaultEndMin,
                        breakMin = kind.defaultBreakMin,
                        colorKey = ShiftColorPreset.defaultFor(kind).name,
                        iconKey = ShiftIconPreset.defaultFor(kind).name,
                        isWorkingOverride = kind.isWorking,
                    )
                )
            }
        }

        if (dao.getSettingsOnce() == null) {
            dao.upsertSettings(AppSettingsEntity())
        }
    }

    suspend fun createProfile(
        name: String,
        templateName: String,
        pattern: List<ShiftKind>,
        startEpochDay: Long,
        activate: Boolean = true,
    ): Long {
        val newId = dao.insertProfile(
            ShiftProfileEntity(
                name = name.trim().ifEmpty { "Жаңа кесте" },
                templateName = templateName,
                patternSerialized = pattern.joinToString(",") { it.name },
                startEpochDay = startEpochDay,
                isActive = activate,
            )
        )
        if (activate) {
            dao.setActiveProfile(newId)
        }
        return newId
    }

    suspend fun applyPatternToProfile(
        profile: ShiftProfileEntity,
        templateName: String,
        pattern: List<ShiftKind>,
        startEpochDay: Long,
    ) {
        dao.updateProfile(
            profile.copy(
                templateName = templateName,
                patternSerialized = pattern.joinToString(",") { it.name },
                startEpochDay = startEpochDay,
            )
        )
    }

    suspend fun renameProfile(profile: ShiftProfileEntity, newName: String) {
        dao.updateProfile(profile.copy(name = newName.trim().ifEmpty { profile.name }))
    }

    suspend fun switchActiveProfile(profileId: Long) {
        dao.setActiveProfile(profileId)
    }

    suspend fun deleteProfile(profileId: Long) {
        val all = dao.getAllProfilesOnce()
        if (all.size <= 1) return
        dao.deleteProfileAndOverrides(profileId)
        val remaining = dao.getAllProfilesOnce()
        if (remaining.isNotEmpty() && remaining.none { it.isActive }) {
            dao.setActiveProfile(remaining.first().id)
        }
    }

    suspend fun updateSalaryConfig(
        profile: ShiftProfileEntity,
        salaryMode: SalaryMode,
        rateAmount: Double,
        nightMultiplier: Double,
        overtimeMultiplier: Double,
        monthlyBonus: Double,
        applyDeductions: Boolean,
        deductionPercent: Double,
    ) {
        dao.updateProfile(
            profile.copy(
                salaryMode = salaryMode.name,
                rateAmount = rateAmount,
                nightMultiplier = nightMultiplier,
                overtimeMultiplier = overtimeMultiplier,
                monthlyBonus = monthlyBonus,
                applyDeductions = applyDeductions,
                deductionPercent = deductionPercent,
            )
        )
    }

    suspend fun setDayOverride(
        profileId: Long,
        epochDay: Long,
        shiftKind: ShiftKind?,
        customStartMin: Int? = null,
        customEndMin: Int? = null,
        customBreakMin: Int? = null,
        extraOvertimeHours: Double = 0.0,
        note: String = "",
    ) {
        val cleanNote = note.trim()
        if (shiftKind == null &&
            customStartMin == null &&
            customEndMin == null &&
            customBreakMin == null &&
            extraOvertimeHours <= 0.0 &&
            cleanNote.isEmpty()
        ) {
            dao.deleteOverride(profileId, epochDay)
            return
        }

        val existing = dao.getOverride(profileId, epochDay)
        dao.upsertOverride(
            DayOverrideEntity(
                id = existing?.id ?: 0,
                profileId = profileId,
                epochDay = epochDay,
                shiftKind = shiftKind?.name,
                customStartMin = customStartMin,
                customEndMin = customEndMin,
                customBreakMin = customBreakMin,
                extraOvertimeHours = extraOvertimeHours,
                note = cleanNote,
                updatedAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun quickPaintDay(
        profileId: Long,
        epochDay: Long,
        shiftKind: ShiftKind?,
    ) {
        val existing = dao.getOverride(profileId, epochDay)
        if (shiftKind == null) {
            if (existing != null && existing.note.isNotBlank()) {
                dao.upsertOverride(
                    existing.copy(
                        shiftKind = null,
                        customStartMin = null,
                        customEndMin = null,
                        customBreakMin = null,
                        extraOvertimeHours = 0.0,
                        updatedAt = System.currentTimeMillis(),
                    )
                )
            } else {
                dao.deleteOverride(profileId, epochDay)
            }
            return
        }
        dao.upsertOverride(
            DayOverrideEntity(
                id = existing?.id ?: 0,
                profileId = profileId,
                epochDay = epochDay,
                shiftKind = shiftKind.name,
                customStartMin = null,
                customEndMin = null,
                customBreakMin = null,
                extraOvertimeHours = existing?.extraOvertimeHours ?: 0.0,
                note = existing?.note ?: "",
                updatedAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun clearDayOverride(profileId: Long, epochDay: Long) {
        dao.deleteOverride(profileId, epochDay)
    }

    suspend fun updateShiftTypeConfig(config: ShiftTypeTimeConfig) {
        dao.upsertShiftTypeConfig(
            ShiftTypeConfigEntity(
                shiftKind = config.shiftKind.name,
                startMin = config.startMin,
                endMin = config.endMin,
                breakMin = config.breakMin,
                colorKey = config.colorPreset.name,
                iconKey = config.iconPreset.name,
                isWorkingOverride = config.isWorkingStatus,
            )
        )
    }

    suspend fun updateSettings(settings: AppSettingsEntity) {
        dao.upsertSettings(settings.copy(id = 1))
    }

    companion object {
        fun resolveDay(
            date: AppDate,
            profile: ShiftProfileEntity,
            overrides: Map<Long, DayOverrideEntity>,
            configs: Map<ShiftKind, ShiftTypeTimeConfig>,
        ): ResolvedDayShift {
            val pattern = profile.patternList()
            val diff = date.epochDay - profile.startEpochDay
            val index = Math.floorMod(diff, pattern.size.toLong()).toInt()
            val templateKind = pattern[index]

            val override = overrides[date.epochDay]
            val effectiveKind = if (override?.shiftKind != null) {
                ShiftKind.fromNameOrDefault(override.shiftKind)
            } else {
                templateKind
            }

            val defaultConfig = configs[effectiveKind] ?: ShiftTypeTimeConfig(
                shiftKind = effectiveKind,
                startMin = effectiveKind.defaultStartMin,
                endMin = effectiveKind.defaultEndMin,
                breakMin = effectiveKind.defaultBreakMin,
                colorPreset = ShiftColorPreset.defaultFor(effectiveKind),
                iconPreset = ShiftIconPreset.defaultFor(effectiveKind),
                isWorkingStatus = effectiveKind.isWorking,
            )

            val startMin = override?.customStartMin ?: defaultConfig.startMin
            val endMin = override?.customEndMin ?: defaultConfig.endMin
            val breakMin = override?.customBreakMin ?: defaultConfig.breakMin
            val extraOvertime = override?.extraOvertimeHours ?: 0.0
            val note = override?.note ?: ""
            val isManual = override != null && (
                override.shiftKind != null ||
                    override.customStartMin != null ||
                    override.customEndMin != null ||
                    override.customBreakMin != null ||
                    override.extraOvertimeHours > 0.0
                )

            return ResolvedDayShift(
                date = date,
                templateKind = templateKind,
                effectiveKind = effectiveKind,
                startMin = startMin,
                endMin = endMin,
                breakMin = breakMin,
                extraOvertimeHours = extraOvertime,
                note = note,
                isManualOverride = isManual,
                isWorkingDay = defaultConfig.isWorkingStatus,
                colorPreset = defaultConfig.colorPreset,
                iconPreset = defaultConfig.iconPreset,
            )
        }

        fun calculateMonthSummary(
            yearMonth: YearMonth,
            profile: ShiftProfileEntity,
            overrides: Map<Long, DayOverrideEntity>,
            configs: Map<ShiftKind, ShiftTypeTimeConfig>,
        ): MonthSummary {
            val daysInMonth = yearMonth.lengthOfMonth()
            var workDays = 0
            var dayShifts = 0
            var nightShifts = 0
            var full24Shifts = 0
            var regular8Shifts = 0
            var overtimeShifts = 0
            var offDays = 0
            var vacationDays = 0
            var sickDays = 0
            var totalHours = 0.0
            var nightHours = 0.0
            var overtimeHours = 0.0
            var notesCount = 0
            var overtimeShiftBaseHours = 0.0
            var regularShiftBaseHours = 0.0

            for (day in 1..daysInMonth) {
                val date = AppDate(yearMonth.year, yearMonth.month, day)
                val resolved = resolveDay(date, profile, overrides, configs)
                if (resolved.note.isNotBlank()) notesCount++

                if (resolved.isWorkingDay) {
                    workDays++
                }

                when (resolved.effectiveKind) {
                    ShiftKind.DAY -> dayShifts++
                    ShiftKind.NIGHT -> nightShifts++
                    ShiftKind.FULL_24H -> full24Shifts++
                    ShiftKind.REGULAR_8H -> regular8Shifts++
                    ShiftKind.OVERTIME -> {
                        overtimeShifts++
                        overtimeHours += resolved.baseWorkHours
                    }
                    ShiftKind.VACATION -> vacationDays++
                    ShiftKind.SICK_LEAVE -> sickDays++
                    ShiftKind.OFF -> if (!resolved.isWorkingDay) offDays++
                }

                if (resolved.effectiveKind == ShiftKind.OVERTIME) {
                    overtimeShiftBaseHours += resolved.baseWorkHours
                } else if (resolved.isWorkingDay) {
                    regularShiftBaseHours += resolved.baseWorkHours
                }

                totalHours += resolved.totalWorkHours
                nightHours += resolved.nightHours
                overtimeHours += resolved.extraOvertimeHours
            }

            val salaryMode = SalaryMode.fromNameOrDefault(profile.salaryMode)
            val rate = profile.rateAmount
            val nightBonusFactor = (profile.nightMultiplier - 1.0).coerceAtLeast(0.0)

            val baseGross = when (salaryMode) {
                SalaryMode.HOURLY -> {
                    val regularAndShiftHours = (totalHours - overtimeHours).coerceAtLeast(0.0)
                    val overtimePay = overtimeHours * rate * profile.overtimeMultiplier
                    val nightBonus = nightHours * rate * nightBonusFactor
                    regularAndShiftHours * rate + overtimePay + nightBonus
                }
                SalaryMode.PER_SHIFT -> {
                    val regularShifts = (workDays - overtimeShifts).coerceAtLeast(0)
                    val overtimeShiftPay = overtimeShifts * rate * profile.overtimeMultiplier
                    val impliedHourly = if (regularShifts > 0 && regularShiftBaseHours > 0.0) {
                        (regularShifts * rate) / regularShiftBaseHours
                    } else if (rate > 0.0) {
                        rate / 12.0
                    } else 0.0
                    val extraHoursOnly = (overtimeHours - overtimeShiftBaseHours).coerceAtLeast(0.0)
                    val nightBonus = nightHours * impliedHourly * nightBonusFactor
                    val extraOvertimePay = extraHoursOnly * impliedHourly * profile.overtimeMultiplier
                    regularShifts * rate + overtimeShiftPay + nightBonus + extraOvertimePay
                }
                SalaryMode.MONTHLY -> {
                    val impliedHourly = rate / 160.0
                    val nightBonus = nightHours * impliedHourly * nightBonusFactor
                    val overtimePay = overtimeHours * impliedHourly * profile.overtimeMultiplier
                    rate + nightBonus + overtimePay
                }
            }

            val gross = (baseGross + profile.monthlyBonus).coerceAtLeast(0.0)
            val net = if (profile.applyDeductions) {
                gross * (1.0 - (profile.deductionPercent / 100.0).coerceIn(0.0, 0.99))
            } else {
                gross
            }

            return MonthSummary(
                yearMonth = yearMonth,
                workDaysCount = workDays,
                dayShiftsCount = dayShifts,
                nightShiftsCount = nightShifts,
                full24ShiftsCount = full24Shifts,
                regular8ShiftsCount = regular8Shifts,
                overtimeShiftsCount = overtimeShifts,
                offDaysCount = offDays,
                vacationDaysCount = vacationDays,
                sickDaysCount = sickDays,
                totalWorkHours = totalHours,
                nightHours = nightHours,
                overtimeHours = overtimeHours,
                grossEarningsTenge = gross,
                netEarningsTenge = net,
                notesCount = notesCount,
            )
        }
    }
}
