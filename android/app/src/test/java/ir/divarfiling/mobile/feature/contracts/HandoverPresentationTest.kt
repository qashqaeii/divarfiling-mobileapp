package ir.divarfiling.mobile.feature.contracts

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HandoverPresentationTest {
    @Test
    fun supportsObjectAndTupleStepFormatsWithoutCrashing() {
        val wizard = Json.parseToJsonElement(
            """{"display_steps":[{"key":"basic","label":"اطلاعات اولیه"},["keys","کلیدها"],["review",""],{},null]}"""
        ) as JsonObject
        val steps = wizard.handoverSteps()
        assertEquals(listOf("basic", "keys", "review"), steps.map { it.key })
        assertEquals("اطلاعات اولیه", steps[0].title)
        assertEquals("کلیدها", steps[1].title)
        assertEquals("بازبینی نهایی", steps[2].title)
    }

    @Test
    fun incompleteOrMalformedStepsYieldSafeEmptyResult() {
        val wizard = Json.parseToJsonElement("""{"display_steps":{"unexpected":true}}""") as JsonObject
        assertTrue(wizard.handoverSteps().isEmpty())
        assertTrue((null as JsonObject?).handoverSteps().isEmpty())
    }

    @Test
    fun serverProgressIsClampedAndFallbackUsesCurrentStep() {
        val wizard = Json.parseToJsonElement(
            """{"display_steps":[["basic",""],["keys",""],["review",""]]}"""
        ) as JsonObject
        assertEquals(66, handoverCompletionPercent(wizard, "keys"))
        val complete = Json.parseToJsonElement(
            """{"display_steps":[["basic",""]],"progress_pct":155}"""
        ) as JsonObject
        assertEquals(100, handoverCompletionPercent(complete, "basic"))
    }

    @Test
    fun alreadyPublishedHandoverRemainsOpenForViewing() {
        assertEquals(false, handoverPublishedNow(submittedHere = false, isPublished = true))
        assertEquals(true, handoverPublishedNow(submittedHere = true, isPublished = true))
        assertEquals(false, handoverPublishedNow(submittedHere = true, isPublished = false))
    }

    @Test
    fun handoverStatusTonesRemainStable() {
        assertEquals("success", handoverStatusTone("ok"))
        assertEquals("error", handoverStatusTone("damaged"))
        assertEquals("warning", handoverStatusTone("unchecked"))
        assertEquals("neutral", handoverStatusTone("unknown"))
    }
}
