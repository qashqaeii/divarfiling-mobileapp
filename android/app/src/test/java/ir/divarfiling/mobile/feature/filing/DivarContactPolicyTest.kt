package ir.divarfiling.mobile.feature.filing

import org.junit.Assert.*
import org.junit.Test

class DivarContactPolicyTest {
    @Test fun onlyDefinitiveExpiryRequestsLogin() {
        assertEquals("reconnect", DivarContactPolicy.failureState("AUTH_EXPIRED", "fetch"))
        assertEquals("review", DivarContactPolicy.failureState("SESSION_UNVERIFIED", "fetch"))
        assertEquals("fetch", DivarContactPolicy.failureState("NETWORK_ERROR", "fetch"))
        assertEquals("provider_blocked", DivarContactPolicy.failureState("PROVIDER_BLOCKED", "fetch"))
        assertEquals("captcha", DivarContactPolicy.failureState("CAPTCHA_REQUIRED", "fetch"))
        assertEquals("fetch", DivarContactPolicy.failureState("chat_only", "fetch"))
    }

    @Test fun fetchAfterLoginRequiresRequestAndEmptyDraft() {
        assertTrue(DivarContactPolicy.mayFetchAfterLogin(true, "fetch", "", ""))
        assertFalse(DivarContactPolicy.mayFetchAfterLogin(false, "fetch", "", ""))
        assertFalse(DivarContactPolicy.mayFetchAfterLogin(true, "fetch", "09120000000", ""))
        assertFalse(DivarContactPolicy.mayFetchAfterLogin(true, "fetch", "", "chat_only"))
        assertFalse(DivarContactPolicy.mayFetchAfterLogin(true, "captcha", "", ""))
    }

    @Test fun externalChallengeOnlyUsesOfficialHttpsOrigin() {
        assertNotNull(DivarContactPolicy.officialUrl("https://divar.ir/v/example"))
        for (url in listOf("http://divar.ir/v/example", "https://divar.ir.example.com/",
            "https://divar.ir@evil.example/", "https://divar.ir:8080/", "intent://divar.ir/"))
            assertNull(url, DivarContactPolicy.officialUrl(url))
    }

    @Test fun normalizeOtpAndRejectInvalidPhone() {
        assertEquals("123456", DivarContactPolicy.normalizeOtp("۱۲۳ ٤٥٦"))
        assertNull(DivarContactPolicy.validPhone("123"))
        assertEquals("09120000000", DivarContactPolicy.validPhone("+989120000000"))
    }
}
