package com.vectrix.history

import com.vectrix.document.VectorDocument

class HistoryManager {
    private val undoStack = ArrayDeque<EditorCommand>()
    private val redoStack = ArrayDeque<EditorCommand>()

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    fun execute(document: VectorDocument, command: EditorCommand): VectorDocument {
        val next = command.apply(document)
        undoStack.addLast(command)
        redoStack.clear()
        return next
    }

    fun undo(document: VectorDocument): VectorDocument {
        val command = undoStack.removeLastOrNull() ?: return document
        redoStack.addLast(command)
        return command.revert(document)
    }

    fun redo(document: VectorDocument): VectorDocument {
        val command = redoStack.removeLastOrNull() ?: return document
        undoStack.addLast(command)
        return command.apply(document)
    }

    fun clear() {
        undoStack.clear()
        redoStack.clear()
    }
}
