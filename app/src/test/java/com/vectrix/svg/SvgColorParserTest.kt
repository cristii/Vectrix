package com.vectrix.svg

import com.vectrix.document.PaintValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SvgColorParserTest {
    @Test
    fun parsesHexAndNamedColors() {
        assertEquals(PaintValue.Color(0xFFFF0000), SvgColorParser.parse("#f00"))
        assertEquals(PaintValue.Color(0xFF0000FF), SvgColorParser.parse("blue"))
    }

    @Test
    fun parsesNoneSafely() {
        assertTrue(SvgColorParser.parse("none") is PaintValue.None)
        assertTrue(SvgColorParser.parse("not-a-color") is PaintValue.None)
    }
}
