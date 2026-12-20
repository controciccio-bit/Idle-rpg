package com.aistudio.aethelgard.kxrqzp.notifications

import com.aistudio.aethelgard.kxrqzp.data.model.MissionEngine
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.PvpRules
import java.util.Calendar
import java.util.TimeZone

enum class ReturnNotificationType(
    val notificationId: Int,
    val targetRoute: String,
    val opensMissionsTab: Boolean
) {
    DAILY_MISSIONS_READY(1001, "realm", true),
    OFFLINE_CHEST_FULL(1002, "arena", false),
    PVP_CHARGES_FULL(1003, "pvp", false),
    WEEKLY_EVENT_STARTED(1004, "arena", false)
}

data class NotificationCandidate(
    val type: ReturnNotificationType,
    val triggerAtEpochMs: Long
)

object NotificationPolicy {

    const val QUIET_START_HOUR = 23
    const val QUIET_END_HOUR = 8
    const val MORNING_RELEASE_MINUTE = 5
    const val OFFLINE_CHEST_FULL_MS = 12L * 3600L * 1000L
    private const val MIN_SCHEDULE_LEAD_MS = 60_000L

    fun calendarDayKey(epochMs: Long, timeZone: TimeZone = TimeZone.getDefault()): Int {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = epochMs }
        return cal.get(Calendar.YEAR) * 10_000 + (cal.get(Calendar.MONTH) + 1) * 100 + cal.get(Calendar.DAY_OF_MONTH)
    }

    fun isQuietHours(epochMs: Long, timeZone: TimeZone = TimeZone.getDefault()): Boolean {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = epochMs }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        return hour >= QUIET_START_HOUR || hour < QUIET_END_HOUR
    }

    /**
     * Shifts any timestamp falling inside [23:00, 08:00) forward to 08:05 outside quiet hours.
     */
    fun clampOutOfQuietHours(epochMs: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = epochMs }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        return when {
            hour >= QUIET_START_HOUR -> {
                cal.add(Calendar.DAY_OF_YEAR, 1)
                cal.set(Calendar.HOUR_OF_DAY, QUIET_END_HOUR)
                cal.set(Calendar.MINUTE, MORNING_RELEASE_MINUTE)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.timeInMillis
            }
            hour < QUIET_END_HOUR -> {
                cal.set(Calendar.HOUR_OF_DAY, QUIET_END_HOUR)
                cal.set(Calendar.MINUTE, MORNING_RELEASE_MINUTE)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.timeInMillis
            }
            else -> epochMs
        }
    }

    fun canSendNotificationOnDay(
        lastSentEpochMs: Long,
        candidateEpochMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Boolean {
        if (isQuietHours(candidateEpochMs, timeZone)) return false
        if (lastSentEpochMs <= 0L) return true
        return calendarDayKey(lastSentEpochMs, timeZone) < calendarDayKey(candidateEpochMs, timeZone)
    }

    /**
     * Guarantees both quiet-hours exclusion [23:00, 08:00) and the strict max 1 notification/day cap.
     */
    fun scheduleTimeRespectingPolicy(
        rawTriggerMs: Long,
        lastSentEpochMs: Long,
        nowEpochMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val minTrigger = maxOf(rawTriggerMs, nowEpochMs + MIN_SCHEDULE_LEAD_MS)
        var adjusted = clampOutOfQuietHours(minTrigger, timeZone)
        if (lastSentEpochMs > 0L) {
            val lastDay = calendarDayKey(lastSentEpochMs, timeZone)
            val candidateDay = calendarDayKey(adjusted, timeZone)
            if (candidateDay <= lastDay) {
                val cal = Calendar.getInstance(timeZone).apply {
                    timeInMillis = lastSentEpochMs
                    add(Calendar.DAY_OF_YEAR, 1)
                    set(Calendar.HOUR_OF_DAY, QUIET_END_HOUR)
                    set(Calendar.MINUTE, MORNING_RELEASE_MINUTE)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                adjusted = clampOutOfQuietHours(maxOf(cal.timeInMillis, minTrigger), timeZone)
            }
        }
        return adjusted
    }

    fun buildCandidates(
        profile: PlayerProfile,
        nowEpochMs: Long
    ): List<NotificationCandidate> {
        val candidates = mutableListOf<NotificationCandidate>()

        // 1. Offline chest reaches full 12h cap
        candidates.add(
            NotificationCandidate(
                type = ReturnNotificationType.OFFLINE_CHEST_FULL,
                triggerAtEpochMs = nowEpochMs + OFFLINE_CHEST_FULL_MS
            )
        )

        // 2. Daily missions reset at next midnight (+5 min)
        val dailyResetMs = MissionEngine.millisUntilNextDailyReset(nowEpochMs)
        candidates.add(
            NotificationCandidate(
                type = ReturnNotificationType.DAILY_MISSIONS_READY,
                triggerAtEpochMs = nowEpochMs + dailyResetMs + 5L * 60_000L
            )
        )

        // 3. Weekly event started at Monday rollover (+5 min)
        val weeklyResetMs = MissionEngine.millisUntilNextWeeklyReset(nowEpochMs)
        candidates.add(
            NotificationCandidate(
                type = ReturnNotificationType.WEEKLY_EVENT_STARTED,
                triggerAtEpochMs = nowEpochMs + weeklyResetMs + 5L * 60_000L
            )
        )

        // 4. PvP battle charges full if currently depleted
        val syncedPvp = PvpRules.syncState(profile.pvpState, nowEpochMs)
        val (availCharges, nextChargeMs) = PvpRules.computeAvailableCharges(syncedPvp, nowEpochMs)
        if (availCharges < PvpRules.MAX_CHARGES) {
            val missingAfterNext = (PvpRules.MAX_CHARGES - availCharges - 1).coerceAtLeast(0)
            val fullInMs = nextChargeMs + missingAfterNext * PvpRules.CHARGE_RECHARGE_MS
            candidates.add(
                NotificationCandidate(
                    type = ReturnNotificationType.PVP_CHARGES_FULL,
                    triggerAtEpochMs = nowEpochMs + fullInMs
                )
            )
        }

        return candidates
    }

    fun selectNextNotification(
        profile: PlayerProfile,
        lastSentEpochMs: Long,
        nowEpochMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): NotificationCandidate? {
        val candidates = buildCandidates(profile, nowEpochMs)
        return candidates
            .map { candidate ->
                val safeTime = scheduleTimeRespectingPolicy(
                    rawTriggerMs = candidate.triggerAtEpochMs,
                    lastSentEpochMs = lastSentEpochMs,
                    nowEpochMs = nowEpochMs,
                    timeZone = timeZone
                )
                candidate.copy(triggerAtEpochMs = safeTime)
            }
            .minByOrNull { it.triggerAtEpochMs }
    }
}
