package com.vectrix.tools

import com.vectrix.editor.EditorState
import com.vectrix.editor.EditorViewModel
import com.vectrix.geometry.Vec2

interface EditorTool {
    fun onDragStart(documentPoint: Vec2, state: EditorState, viewModel: EditorViewModel) = Unit
    fun onDrag(documentPoint: Vec2, state: EditorState, viewModel: EditorViewModel) = Unit
    fun onDragEnd(documentPoint: Vec2, state: EditorState, viewModel: EditorViewModel) = Unit
    fun preview(state: EditorState): ToolPreview? = null
}

sealed interface ToolPreview {
    data class Rect(val start: Vec2, val end: Vec2) : ToolPreview
    data class Ellipse(val start: Vec2, val end: Vec2) : ToolPreview
}
