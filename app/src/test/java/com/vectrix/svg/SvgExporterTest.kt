package com.vectrix.svg

import com.vectrix.document.PaintValue
import com.vectrix.document.RectNode
import com.vectrix.document.VectorDocument
import com.vectrix.document.VectorStyle
import org.junit.Assert.assertTrue
import org.junit.Test

class SvgExporterTest {
    @Test
    fun exportsValidSvgWithRect() {
        val svg = SvgExporter.export(
            VectorDocument(
                width = 100f,
                height = 80f,
                nodes = listOf(
                    RectNode(
                        id = "r1",
                        x = 1f,
                        y = 2f,
                        width = 30f,
                        height = 40f,
                        style = VectorStyle(fill = PaintValue.Color(0xFF112233)),
                    ),
                ),
            ),
        )

        assertTrue(svg.contains("<svg"))
        assertTrue(svg.contains("""viewBox="0 0 100 80""""))
        assertTrue(svg.contains("""<rect id="r1""""))
        assertTrue(svg.contains("""fill="#112233""""))
    }
}
