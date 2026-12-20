package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.TweenSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DarsYarMotionTest {
    @Test
    fun pressSpringIsShortAndWeighty() {
        val spec = DarsYarMotion.pressSpec<Float>()

        assertEquals(0.72f, spec.dampingRatio, 0.0001f)
        assertEquals(Spring.StiffnessMedium, spec.stiffness, 0.0001f)
    }

    @Test
    fun contentSpringSettlesWithoutBounce() {
        val spec = DarsYarMotion.springSpec<Float>()

        assertEquals(Spring.DampingRatioNoBouncy, spec.dampingRatio, 0.0001f)
        assertEquals(Spring.StiffnessMediumLow, spec.stiffness, 0.0001f)
    }

    @Test
    fun selectionSpringSettlesWithoutBounce() {
        val spec = DarsYarMotion.selectionSpec<Float>()

        assertEquals(0.80f, spec.dampingRatio, 0.0001f)
        assertEquals(Spring.StiffnessMediumLow, spec.stiffness, 0.0001f)
    }

    @Test
    fun enterSpringIsSettledAndUsesTheSharedStiffness() {
        val spec = DarsYarMotion.enterSpec<Float>()

        assertEquals(0.76f, spec.dampingRatio, 0.0001f)
        assertEquals(Spring.StiffnessMediumLow, spec.stiffness, 0.0001f)
        assertTrue(DarsYarMotion.fadeSpec<Float>() is TweenSpec<Float>)
    }
}
