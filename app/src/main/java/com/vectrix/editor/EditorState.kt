package com.vectrix.editor

import com.vectrix.document.VectorDocument
import com.vectrix.geometry.Vec2

data class EditorState(
    val document: VectorDocument? = null,
    val activeTool: EditorToolType = EditorToolType.Select,
    val selectedNodeIds: Set<String> = emptySet(),
    val zoom: Float = 1f,
    val panOffset: Vec2 = Vec2(0f, 0f),
    val gridVisible: Boolean = true,
    val snapToGrid: Boolean = false,
    val dirty: Boolean = false,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val errorMessage: String? = null,
)
