package com.aistudio.aethelgard.kxrqzp

import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.PvpState
import com.aistudio.aethelgard.kxrqzp.notifications.NotificationPolicy
import com.aistudio.aethelgard.kxrqzp.notifications.ReturnNotificationType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ReturnNotificationTest {

    private fun epochAt(year: Int, monthZeroBased: Int, day: Int, hour: Int, minute: Int, tz: TimeZone): Long {
        return Calendar.getInstance(tz).apply {
            set(year, monthZeroBased, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun `quiet hours 23_00 to 08_00 are clamped cleanly to 08_05`() {
        val tz = TimeZone.getTimeZone("Europe/Rome")

        val at2315 = epochAt(2026, Calendar.MARCH, 10, 23, 15, tz)
        assertTrue(NotificationPolicy.isQuietHours(at2315, tz))
        val clampedFromNight = NotificationPolicy.clampOutOfQuietHours(at2315, tz)
        assertFalse(NotificationPolicy.isQuietHours(clampedFromNight, tz))
        val cal1 = Calendar.getInstance(tz).apply { timeInMillis = clampedFromNight }
        assertEquals(11, cal1.get(Calendar.DAY_OF_MONTH))
        assertEquals(8, cal1.get(Calendar.HOUR_OF_DAY))
        assertEquals(5, cal1.get(Calendar.MINUTE))

        val at0340 = epochAt(2026, Calendar.MARCH, 11, 3, 40, tz)
        assertTrue(NotificationPolicy.isQuietHours(at0340, tz))
        val clampedFromEarly = NotificationPolicy.clampOutOfQuietHours(at0340, tz)
        assertFalse(NotificationPolicy.isQuietHours(clampedFromEarly, tz))
        val cal2 = Calendar.getInstance(tz).apply { timeInMillis = clampedFromEarly }
        assertEquals(11, cal2.get(Calendar.DAY_OF_MONTH))
        assertEquals(8, cal2.get(Calendar.HOUR_OF_DAY))
        assertEquals(5, cal2.get(Calendar.MINUTE))

        val at1400 = epochAt(2026, Calendar.MARCH, 11, 14, 0, tz)
        assertFalse(NotificationPolicy.isQuietHours(at1400, tz))
        assertEquals(at1400, NotificationPolicy.clampOutOfQuietHours(at1400, tz))
    }

    @Test
    fun `max 1 notification per day limit suppresses same-day delivery and pushes next to tomorrow 08_05`() {
        val tz = TimeZone.getTimeZone("Europe/Rome")
        val morningSent = epochAt(2026, Calendar.MARCH, 11, 8, 30, tz)
        val afternoonCandidate = epochAt(2026, Calendar.MARCH, 11, 15, 0, tz)
        val nextDayMorning = epochAt(2026, Calendar.MARCH, 12, 9, 0, tz)

        assertFalse(NotificationPolicy.canSendNotificationOnDay(morningSent, afternoonCandidate, tz))
        assertTrue(NotificationPolicy.canSendNotificationOnDay(morningSent, nextDayMorning, tz))

        val rescheduled = NotificationPolicy.scheduleTimeRespectingPolicy(
            rawTriggerMs = afternoonCandidate,
            lastSentEpochMs = morningSent,
            nowEpochMs = epochAt(2026, Calendar.MARCH, 11, 10, 0, tz),
            timeZone = tz
        )
        assertFalse(NotificationPolicy.isQuietHours(rescheduled, tz))
        assertTrue(
            NotificationPolicy.calendarDayKey(rescheduled, tz) >
                NotificationPolicy.calendarDayKey(morningSent, tz)
        )
    }

    @Test
    fun `selectNextNotification covers daily missions, offline chest, pvp charges, and weekly event routes`() {
        val tz = TimeZone.getTimeZone("Europe/Rome")
        val now = epochAt(2026, Calendar.MARCH, 11, 11, 0, tz)
        val profileWithDepletedPvp = PlayerProfile(
            userId = "u_notif",
            pvpState = PvpState(
                battlesUsed = 5,
                lastChargeResetAtMs = now - 60_000L
            )
        )
        val candidates = NotificationPolicy.buildCandidates(profileWithDepletedPvp, now)
        val types = candidates.map { it.type }.toSet()
        assertTrue(types.contains(ReturnNotificationType.OFFLINE_CHEST_FULL))
        assertTrue(types.contains(ReturnNotificationType.DAILY_MISSIONS_READY))
        assertTrue(types.contains(ReturnNotificationType.WEEKLY_EVENT_STARTED))
        assertTrue(types.contains(ReturnNotificationType.PVP_CHARGES_FULL))

        val next = NotificationPolicy.selectNextNotification(
            profile = profileWithDepletedPvp,
            lastSentEpochMs = 0L,
            nowEpochMs = now,
            timeZone = tz
        )
        assertNotNull(next)
        assertFalse(NotificationPolicy.isQuietHours(next!!.triggerAtEpochMs, tz))
        assertEquals("realm", ReturnNotificationType.DAILY_MISSIONS_READY.targetRoute)
        assertTrue(ReturnNotificationType.DAILY_MISSIONS_READY.opensMissionsTab)
        assertEquals("pvp", ReturnNotificationType.PVP_CHARGES_FULL.targetRoute)
        assertEquals("arena", ReturnNotificationType.OFFLINE_CHEST_FULL.targetRoute)
    }
}
