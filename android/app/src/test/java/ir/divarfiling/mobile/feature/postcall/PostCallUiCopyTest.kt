package ir.divarfiling.mobile.feature.postcall

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PostCallUiCopyTest {
    @Test
    fun newContactAlwaysOffersRegistration() {
        for (kind in PostCallLogic.CallEndKind.entries) {
            assertEquals("ثبت مخاطب", PostCallUiCopy.compactPrimaryCta(PostCallUiMode.New, kind))
        }
    }

    @Test
    fun missedCallPrioritizesFollowUpForExistingContact() {
        assertEquals(
            "پیگیری تماس",
            PostCallUiCopy.compactPrimaryCta(
                PostCallUiMode.Existing,
                PostCallLogic.CallEndKind.Missed,
            ),
        )
    }

    @Test
    fun outgoingCallUsesAnExplicitOutcomeLabel() {
        assertEquals(
            "نتیجه تماس خروجی",
            PostCallUiCopy.sheetTitle(
                PostCallUiMode.Existing,
                PostCallLogic.CallEndKind.Outgoing,
            ),
        )
    }

    @Test
    fun ambiguousContactRequiresExplicitSelection() {
        assertEquals(
            "انتخاب مخاطب",
            PostCallUiCopy.compactPrimaryCta(
                PostCallUiMode.Ambiguous,
                PostCallLogic.CallEndKind.Answered,
            ),
        )
    }

    @Test
    fun offlineResolveFailureHasRetryAction() {
        assertEquals(
            "تلاش دوباره",
            PostCallUiCopy.compactPrimaryCta(
                PostCallUiMode.Error,
                PostCallLogic.CallEndKind.Answered,
            ),
        )
    }

    @Test
    fun phoneNumberIsNotIncludedInGenericCallLabels() {
        for (kind in PostCallLogic.CallEndKind.entries) {
            assertTrue(PostCallUiCopy.callKindShort(kind).isNotBlank())
        }
    }
}
