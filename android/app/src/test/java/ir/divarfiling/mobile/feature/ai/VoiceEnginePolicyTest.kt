package ir.divarfiling.mobile.feature.ai

import ir.divarfiling.mobile.feature.ai.voice.VoiceEnginePolicy
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceEnginePolicyTest {
    @Test fun onlyFirstPartyHttpsOriginMayLoadResources() {
        assertTrue(VoiceEnginePolicy.trustedOrigin("https://divarfiling.ir/static/model"))
        assertTrue(VoiceEnginePolicy.trustedOrigin("https://divarfiling.ir:443/"))
        for (url in listOf("http://divarfiling.ir/", "https://divarfiling.ir.evil.test/",
            "https://evil.test@divarfiling.ir/", "https://divarfiling.ir:8443/",
            "file:///tmp/model", "https://www.divarfiling.ir/", "about:blank")) {
            assertFalse(url, VoiceEnginePolicy.trustedOrigin(url))
        }
    }
    @Test fun navigationAllowsOnlyEngineMainFrame() {
        assertTrue(VoiceEnginePolicy.trustedNavigation(VoiceEnginePolicy.URL, true))
        assertFalse(VoiceEnginePolicy.trustedNavigation(VoiceEnginePolicy.URL, false))
        assertFalse(VoiceEnginePolicy.trustedNavigation("https://divarfiling.ir/", true))
        assertFalse(VoiceEnginePolicy.trustedNavigation(VoiceEnginePolicy.URL + "?other=1", true))
    }
}
