package ir.divarfiling.mobile.feature.crm.automation

import org.junit.Assert.*
import org.junit.Test

class AutomationModelsTest {
    private val statuses = listOf("جدید", "در حال پیگیری", "بایگانی")
    @Test fun presetsStartDisabled() {
        val draft = AutomationPreset("preset", "پیگیری", triggerDays = 3, triggerStatuses = "جدید", action = "create_reminder").draft()
        assertFalse(draft.isActive)
        assertEquals(0L, draft.id)
        assertNull(draft.validation(statuses))
    }

    @Test fun validatesScopeAndDays() {
        assertNotNull(AutomationRule(name = "تست", triggerDays = 0).validation(statuses))
        assertNotNull(AutomationRule(name = "تست", triggerStatuses = "بایگانی").validation(statuses))
        assertNotNull(AutomationRule(name = "تست", action = "set_status", actionStatus = "").validation(statuses))
    }

    @Test fun removesInapplicableActionFields() {
        val request = AutomationRule(name = "تست", action = "set_status", actionStatus = "بایگانی",
            reminderTitle = "نباید ارسال شود", reminderDays = 10).toRequest()
        assertEquals("", request.reminderTitle)
        assertEquals(0, request.reminderDays)
    }
}
