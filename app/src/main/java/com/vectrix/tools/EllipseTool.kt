package com.vectrix.tools

import com.vectrix.document.EllipseNode
import com.vectrix.document.PaintValue
import com.vectrix.document.VectorStyle
import com.vectrix.editor.EditorState
import com.vectrix.editor.EditorViewModel
import com.vectrix.geometry.Bounds
import com.vectrix.geometry.Vec2
import com.vectrix.history.AddNodeCommand
import kotlin.math.abs

class EllipseTool : EditorTool {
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
        val bounds = Bounds.fromPoints(a, documentPoint)
        if (abs(bounds.width) > 2f && abs(bounds.height) > 2f) {
            val node = EllipseNode(
                id = "ellipse-${System.currentTimeMillis()}",
                cx = bounds.left + bounds.width / 2f,
                cy = bounds.top + bounds.height / 2f,
                rx = bounds.width / 2f,
                ry = bounds.height / 2f,
                style = VectorStyle(
                    fill = PaintValue.Color(0xFFF59E0B),
                    stroke = PaintValue.Color(0xFF111827),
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
        return ToolPreview.Ellipse(a, b)
    }
}
