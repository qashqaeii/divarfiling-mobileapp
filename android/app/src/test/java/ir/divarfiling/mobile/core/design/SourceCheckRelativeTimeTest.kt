package ir.divarfiling.mobile.core.design

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SourceCheckRelativeTimeTest {
    private val now = Instant.parse("2026-11-29T14:00:00Z")

    @Test fun elapsedTimeUsesPersianDigitsAndActualDuration() {
        assertEquals("چند لحظه پیش", DateUtils.formatElapsedTimeAgo("2026-11-29T13:59:40Z", now))
        assertEquals("۵ دقیقه قبل", DateUtils.formatElapsedTimeAgo("2026-11-29T13:55:00Z", now))
        assertEquals("۲ ساعت قبل", DateUtils.formatElapsedTimeAgo("2026-11-29T15:30:00+03:30", now))
        assertEquals("۱ روز قبل", DateUtils.formatElapsedTimeAgo("2026-11-28T14:00:00Z", now))
        assertEquals("۲ روز قبل", DateUtils.formatElapsedTimeAgo("2026-11-27T14:00:00Z", now))
        assertEquals("۳۱ روز قبل", DateUtils.formatElapsedTimeAgo(now.minusSeconds(31L * 86400).toString(), now))
        assertEquals("۱۵ ساعت قبل", DateUtils.formatElapsedTimeAgo("2026-11-28T23:00:00Z", now))
    }

    @Test fun unknownOrInvalidCheckNeverLooksRecent() {
        assertNull(DateUtils.formatElapsedTimeAgo(null, now))
        assertNull(DateUtils.formatElapsedTimeAgo("invalid", now))
        assertNull(DateUtils.formatElapsedTimeAgo("2026-11-29T15:00:00Z", now))
    }
}
