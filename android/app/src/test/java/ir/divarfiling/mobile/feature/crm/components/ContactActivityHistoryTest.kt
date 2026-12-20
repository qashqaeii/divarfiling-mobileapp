package ir.divarfiling.mobile.feature.crm.components

import ir.divarfiling.mobile.core.network.ActivityDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class ContactActivityHistoryTest {
    private val zone = ZoneId.of("Asia/Tehran")

    @Test fun groupsByLocalDayAndSortsNewestFirstWithoutDroppingUnknownDates() {
        val entries = ContactActivityHistory.entries(listOf(
            ActivityDto(1, "call", createdAt = "2026-12-19T19:00:00Z"),
            ActivityDto(2, "note", createdAt = "2026-12-19T21:30:00Z"),
            ActivityDto(3, "unknown", createdAt = "not a date"),
            ActivityDto(4, "visit", createdAt = "2026-12-20T08:00:00+03:30"),
            ActivityDto(5, "note", createdAt = "2026-12-19"),
        ), zone)
        val groups = ContactActivityHistory.groups(entries, ActivityHistoryKind.ALL)
        assertEquals(listOf(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 19), null), groups.map { it.day })
        assertEquals(listOf(4L, 2L, 1L, 5L, 3L), groups.flatMap { it.entries }.map { it.activity.id })
        assertEquals("۰۱:۰۰", entries.first { it.activity.id == 2L }.timeLabel)
        assertNull(entries.first { it.activity.id == 5L }.timeLabel)
        assertNull(entries.first { it.activity.id == 3L }.timeLabel)
    }

    @Test fun filtersBeforeApplyingLimitAndNeverChangesSourceActivities() {
        val activities = listOf(
            ActivityDto(1, "تماس", content = "ارسال فایل در مکالمه", createdAt = "2026-12-20T10:00:00Z"),
            ActivityDto(2, "واتساپ", createdAt = "2026-12-20T09:00:00Z"),
            ActivityDto(3, "note", content = "متن کامل", createdAt = "2026-12-20T08:00:00Z"),
            ActivityDto(4, "status_change", createdAt = "2026-12-19T09:00:00Z"),
            ActivityDto(5, "پیگیری", createdAt = "2026-12-19T08:00:00Z"),
            ActivityDto(6, "ارسال فایل", createdAt = "2026-12-19T07:00:00Z"),
        )
        val entries = ContactActivityHistory.entries(activities, zone)
        val notes = ContactActivityHistory.groups(entries, ActivityHistoryKind.NOTE, 1).flatMap { it.entries }
        assertEquals(listOf(activities[2]), notes.map { it.activity })
        assertEquals(ActivityHistoryKind.CALL, entries[0].kind)
        assertEquals(ActivityHistoryKind.MESSAGE, entries[1].kind)
        assertEquals(ActivityHistoryKind.STATUS, entries[3].kind)
        assertEquals(ActivityHistoryKind.FOLLOW_UP, entries[4].kind)
        assertEquals(ActivityHistoryKind.FILE, entries[5].kind)
        assertEquals(activities.size, ContactActivityHistory.groups(entries, ActivityHistoryKind.ALL).sumOf { it.entries.size })
    }

    @Test fun labelsTodayYesterdayAndJalaliDate() {
        val today = LocalDate.of(2026, 12, 20)
        assertTrue(ContactActivityHistory.dayLabel(today, today).startsWith("امروز · "))
        assertTrue(ContactActivityHistory.dayLabel(today.minusDays(1), today).startsWith("دیروز · "))
        assertTrue(ContactActivityHistory.dayLabel(today.minusDays(2), today).contains("۱۴۰۵"))
        assertEquals("تاریخ نامشخص", ContactActivityHistory.dayLabel(null, today))
    }

    @Test fun emptyHistoryAndMissingDatesAreSafe() {
        assertTrue(ContactActivityHistory.entries(emptyList(), zone).isEmpty())
        val entry = ContactActivityHistory.entries(listOf(ActivityDto(7, activityTypeLabel = "نوع ناشناخته")), zone).single()
        assertEquals(ActivityHistoryKind.OTHER, entry.kind)
        assertNull(entry.day)
        assertNull(entry.timeLabel)
    }
}
