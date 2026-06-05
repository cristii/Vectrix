package com.vectrix.geometry

import com.vectrix.document.PathCommand
import com.vectrix.document.PathNode
import com.vectrix.document.RectNode
import com.vectrix.document.Transform
import org.junit.Assert.assertEquals
import org.junit.Test

class BoundsCalculatorTest {
    @Test
    fun calculatesTranslatedRectBounds() {
        val bounds = BoundsCalculator.boundsOf(
            RectNode("r", 10f, 20f, 30f, 40f, transform = Transform(translateX = 5f, translateY = 6f)),
        )!!

        assertEquals(Bounds(15f, 26f, 45f, 66f), bounds)
    }

    @Test
    fun calculatesPathControlPointBounds() {
        val bounds = BoundsCalculator.boundsOf(
            PathNode("p", listOf(PathCommand.MoveTo(0f, 0f), PathCommand.CubicTo(5f, -5f, 10f, 20f, 15f, 10f))),
        )!!

        assertEquals(Bounds(0f, -5f, 15f, 20f), bounds)
    }
}
