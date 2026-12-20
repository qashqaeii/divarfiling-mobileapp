package ir.divarfiling.mobile.feature.crm.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PropertyHeaderScrollPolicyTest {
    @Test fun collapsesOnlyAfterMeaningfulDownwardMovement() {
        val policy = PropertyHeaderScrollPolicy(24f)
        assertTrue(policy.onScroll(-12f, atTop = false))
        assertTrue(policy.onScroll(-11f, atTop = false))
        assertFalse(policy.onScroll(-1f, atTop = false))
        assertFalse(policy.onScroll(-100f, atTop = false))
    }

    @Test fun upwardScrollRestoresControlsWithoutReturningToTop() {
        val policy = PropertyHeaderScrollPolicy(24f)
        assertFalse(policy.onScroll(-24f, atTop = false))
        assertFalse(policy.onScroll(15f, atTop = false))
        assertTrue(policy.onScroll(9f, atTop = false))
    }

    @Test fun tinyDirectionReversalsDoNotAccumulate() {
        val policy = PropertyHeaderScrollPolicy(24f)
        assertTrue(policy.onScroll(-20f, atTop = false))
        assertTrue(policy.onScroll(1f, atTop = false))
        assertTrue(policy.onScroll(-20f, atTop = false))
        assertFalse(policy.onScroll(-4f, atTop = false))
        assertFalse(policy.onScroll(20f, atTop = false))
        assertFalse(policy.onScroll(-1f, atTop = false))
        assertFalse(policy.onScroll(20f, atTop = false))
    }

    @Test fun topAndExplicitExpansionResetAccumulatedMovement() {
        val policy = PropertyHeaderScrollPolicy(24f)
        assertFalse(policy.onScroll(-30f, atTop = false))
        assertTrue(policy.onScroll(0f, atTop = true))
        assertFalse(policy.onScroll(-30f, atTop = false))
        assertTrue(policy.expand())
        assertTrue(policy.onScroll(-23f, atTop = false))
    }

    @Test fun zeroConsumedMovementDoesNotToggle() {
        val policy = PropertyHeaderScrollPolicy(24f)
        assertTrue(policy.onScroll(0f, atTop = false))
        assertFalse(policy.onScroll(-24f, atTop = false))
        assertFalse(policy.onScroll(0f, atTop = false))
    }
}
