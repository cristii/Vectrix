package com.vectrix.geometry

import com.vectrix.document.RectNode
import com.vectrix.document.VectorDocument
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HitTestingTest {
    @Test
    fun returnsTopmostNodeByReverseDrawingOrder() {
        val document = VectorDocument(
            width = 100f,
            height = 100f,
            nodes = listOf(
                RectNode("back", 0f, 0f, 50f, 50f),
                RectNode("front", 0f, 0f, 50f, 50f),
            ),
        )

        assertEquals("front", HitTesting.hitTest(document, Vec2(10f, 10f))?.id)
    }

    @Test
    fun ignoresEmptySpace() {
        val document = VectorDocument(100f, 100f, nodes = listOf(RectNode("r", 0f, 0f, 10f, 10f)))

        assertNull(HitTesting.hitTest(document, Vec2(50f, 50f)))
    }
}
