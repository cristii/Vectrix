package com.vectrix.history

import com.vectrix.document.RectNode
import com.vectrix.document.VectorDocument
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HistoryManagerTest {
    @Test
    fun executesUndoAndRedo() {
        val history = HistoryManager()
        val node = RectNode("rect", 0f, 0f, 10f, 10f)
        val document = VectorDocument(100f, 100f)

        val added = history.execute(document, AddNodeCommand(node))
        assertEquals(1, added.nodes.size)
        assertTrue(history.canUndo)

        val undone = history.undo(added)
        assertEquals(0, undone.nodes.size)
        assertTrue(history.canRedo)

        val redone = history.redo(undone)
        assertEquals(1, redone.nodes.size)
        assertFalse(history.canRedo)
    }
}
