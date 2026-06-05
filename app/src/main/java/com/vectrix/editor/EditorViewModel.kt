package com.vectrix.editor

import androidx.lifecycle.ViewModel
import com.vectrix.document.DocumentOps
import com.vectrix.document.SampleDocument
import com.vectrix.document.VectorDocument
import com.vectrix.document.VectorStyle
import com.vectrix.geometry.Vec2
import com.vectrix.history.EditorCommand
import com.vectrix.history.HistoryManager
import com.vectrix.history.UpdateStyleCommand
import com.vectrix.svg.SvgExporter
import com.vectrix.svg.SvgImporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class EditorViewModel : ViewModel() {
    private val history = HistoryManager()
    private val _state = MutableStateFlow(EditorState(document = SampleDocument.create()))
    val state: StateFlow<EditorState> = _state.asStateFlow()

    fun newDocument() {
        history.clear()
        _state.value = EditorState(document = SampleDocument.create())
    }

    fun setTool(tool: EditorToolType) {
        _state.update { it.copy(activeTool = tool) }
    }

    fun setSelection(ids: Set<String>) {
        _state.update { it.copy(selectedNodeIds = ids) }
    }

    fun setPanZoom(pan: Vec2, zoom: Float) {
        _state.update { it.copy(panOffset = pan, zoom = zoom.coerceIn(0.1f, 12f)) }
    }

    fun execute(command: EditorCommand, selectNodeId: String? = null) {
        val document = _state.value.document ?: return
        val next = history.execute(document, command)
        _state.update {
            it.copy(
                document = next,
                selectedNodeIds = selectNodeId?.let(::setOf) ?: it.selectedNodeIds,
                dirty = true,
                canUndo = history.canUndo,
                canRedo = history.canRedo,
            )
        }
    }

    fun undo() {
        val document = _state.value.document ?: return
        _state.update {
            it.copy(
                document = history.undo(document),
                canUndo = history.canUndo,
                canRedo = history.canRedo,
                dirty = true,
            )
        }
    }

    fun redo() {
        val document = _state.value.document ?: return
        _state.update {
            it.copy(
                document = history.redo(document),
                canUndo = history.canUndo,
                canRedo = history.canRedo,
                dirty = true,
            )
        }
    }

    fun updateSelectedStyle(newStyle: VectorStyle) {
        val document = _state.value.document ?: return
        val nodeId = _state.value.selectedNodeIds.firstOrNull() ?: return
        val oldStyle = DocumentOps.findNode(document, nodeId)?.style ?: return
        if (oldStyle == newStyle) return
        execute(UpdateStyleCommand(nodeId, oldStyle, newStyle))
    }

    fun importSvg(text: String) {
        val result = SvgImporter.import(text)
        val document = result.document
        if (document == null) {
            _state.update { it.copy(errorMessage = result.error ?: "Unable to import SVG.") }
            return
        }
        history.clear()
        _state.update {
            it.copy(
                document = document,
                selectedNodeIds = emptySet(),
                dirty = false,
                canUndo = false,
                canRedo = false,
                errorMessage = null,
            )
        }
    }

    fun exportSvg(): String? = _state.value.document?.let(SvgExporter::export)

    fun markSaved() {
        _state.update { it.copy(dirty = false) }
    }

    fun showError(message: String) {
        _state.update { it.copy(errorMessage = message) }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }
}
