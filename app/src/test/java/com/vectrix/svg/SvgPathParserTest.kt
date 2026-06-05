package com.vectrix.svg

import com.vectrix.document.PathCommand
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SvgPathParserTest {
    @Test
    fun parsesRelativeCommandsAsAbsolute() {
        val commands = SvgPathParser.parse("M 10 10 l 5 0 h 5 v 10 z").getOrThrow()

        assertEquals(PathCommand.MoveTo(10f, 10f), commands[0])
        assertEquals(PathCommand.LineTo(15f, 10f), commands[1])
        assertEquals(PathCommand.LineTo(20f, 10f), commands[2])
        assertEquals(PathCommand.LineTo(20f, 20f), commands[3])
        assertTrue(commands.last() is PathCommand.Close)
    }

    @Test
    fun parsesCubicAndQuadraticCurves() {
        val commands = SvgPathParser.parse("M0 0 C 1 2 3 4 5 6 Q 7 8 9 10").getOrThrow()

        assertEquals(PathCommand.CubicTo(1f, 2f, 3f, 4f, 5f, 6f), commands[1])
        assertEquals(PathCommand.QuadTo(7f, 8f, 9f, 10f), commands[2])
    }
}
