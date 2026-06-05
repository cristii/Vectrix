package com.vectrix.svg

import org.junit.Assert.assertEquals
import org.junit.Test

class SvgTransformParserTest {
    @Test
    fun parsesTranslateScaleAndRotate() {
        val transform = SvgTransformParser.parse("translate(10 20) scale(2) rotate(45)")

        assertEquals(10f, transform.translateX)
        assertEquals(20f, transform.translateY)
        assertEquals(2f, transform.scaleX)
        assertEquals(2f, transform.scaleY)
        assertEquals(45f, transform.rotationDegrees)
    }
}
