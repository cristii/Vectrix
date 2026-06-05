package com.vectrix.tools

import com.vectrix.editor.EditorState
import com.vectrix.editor.EditorViewModel
import com.vectrix.geometry.HitTesting
import com.vectrix.geometry.Vec2
import com.vectrix.history.MoveNodeCommand
import kotlin.math.abs

class SelectTool : EditorTool {
    private var start: Vec2? = null
    private var last: Vec2? = null
    private var movingNodeId: String? = null

    override fun onDragStart(documentPoint: Vec2, state: EditorState, viewModel: EditorViewModel) {
        val document = state.document ?: return
        val hit = HitTesting.hitTest(document, documentPoint)
        if (hit == null) {
            viewModel.setSelection(emptySet())
            movingNodeId = null
        } else {
            viewModel.setSelection(setOf(hit.id))
            movingNodeId = hit.id
        }
        start = documentPoint
        last = documentPoint
    }

    override fun onDrag(documentPoint: Vec2, state: EditorState, viewModel: EditorViewModel) {
        last = documentPoint
    }

    override fun onDragEnd(documentPoint: Vec2, state: EditorState, viewModel: EditorViewModel) {
        val origin = start ?: return
        val nodeId = movingNodeId ?: return
        val dx = documentPoint.x - origin.x
        val dy = documentPoint.y - origin.y
        if (abs(dx) > 0.5f || abs(dy) > 0.5f) {
            viewModel.execute(MoveNodeCommand(nodeId, dx, dy), nodeId)
        }
        start = null
        last = null
        movingNodeId = null
    }
}
