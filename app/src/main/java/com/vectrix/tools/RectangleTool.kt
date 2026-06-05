package com.vectrix.tools

import com.vectrix.document.PaintValue
import com.vectrix.document.RectNode
import com.vectrix.document.VectorStyle
import com.vectrix.editor.EditorState
import com.vectrix.editor.EditorViewModel
import com.vectrix.geometry.Bounds
import com.vectrix.geometry.Vec2
import com.vectrix.history.AddNodeCommand
import kotlin.math.abs

class RectangleTool : EditorTool {
    private var start: Vec2? = null
    private var end: Vec2? = null

    override fun onDragStart(documentPoint: Vec2, state: EditorState, viewModel: EditorViewModel) {
        start = documentPoint
        end = documentPoint
    }

    override fun onDrag(documentPoint: Vec2, state: EditorState, viewModel: EditorViewModel) {
        end = documentPoint
    }

    override fun onDragEnd(documentPoint: Vec2, state: EditorState, viewModel: EditorViewModel) {
        val a = start ?: return
        val b = documentPoint
        val bounds = Bounds.fromPoints(a, b)
        if (abs(bounds.width) > 2f && abs(bounds.height) > 2f) {
            val node = RectNode(
                id = "rect-${System.currentTimeMillis()}",
                x = bounds.left,
                y = bounds.top,
                width = bounds.width,
                height = bounds.height,
                style = VectorStyle(
                    fill = PaintValue.Color(0xFF2DD4BF),
                    stroke = PaintValue.Color(0xFFF8FAFC),
                    strokeWidth = 2f,
                ),
            )
            viewModel.execute(AddNodeCommand(node), node.id)
        }
        start = null
        end = null
    }

    override fun preview(state: EditorState): ToolPreview? {
        val a = start ?: return null
        val b = end ?: return null
        return ToolPreview.Rect(a, b)
    }
}
