package com.vectrix.render

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.vectrix.document.EllipseNode
import com.vectrix.document.GroupNode
import com.vectrix.document.LineNode
import com.vectrix.document.PaintValue
import com.vectrix.document.PathNode
import com.vectrix.document.RectNode
import com.vectrix.document.VectorDocument
import com.vectrix.document.VectorNode
import com.vectrix.document.VectorStyle
import com.vectrix.geometry.Bounds
import com.vectrix.geometry.BoundsCalculator
import com.vectrix.geometry.Vec2
import com.vectrix.tools.ToolPreview
import kotlin.math.max

object VectorRenderer {
    fun DrawScope.render(
        document: VectorDocument,
        zoom: Float,
        pan: Vec2,
        selectedIds: Set<String>,
        preview: ToolPreview?,
    ) {
        drawRect(Color(0xFF111318), size = size)
        drawGrid(zoom, pan)
        withTransform({
            translate(pan.x, pan.y)
            scale(zoom, zoom)
        }) {
            document.nodes.forEach { drawNode(it) }
            preview?.let { drawPreview(it) }
            selectedIds.forEach { selectedId ->
                findNode(document.nodes, selectedId)?.let { node ->
                    BoundsCalculator.boundsOf(node)?.let { drawSelection(it, zoom) }
                }
            }
        }
    }

    private fun DrawScope.drawNode(node: VectorNode) {
        if (!node.visible) return
        withTransform({
            translate(node.transform.translateX, node.transform.translateY)
            scale(node.transform.scaleX, node.transform.scaleY)
            rotate(node.transform.rotationDegrees)
        }) {
            when (node) {
                is GroupNode -> node.children.forEach { drawNode(it) }
                is PathNode -> drawStyledPath(PathBuilder.build(node.commands), node.style)
                is RectNode -> drawStyledRect(node.x, node.y, node.width, node.height, node.style)
                is EllipseNode -> drawStyledOval(node.cx - node.rx, node.cy - node.ry, node.rx * 2f, node.ry * 2f, node.style)
                is LineNode -> drawLineNode(node)
            }
        }
    }

    private fun DrawScope.drawStyledPath(path: Path, style: VectorStyle) {
        paintColor(style.fill, style.opacity)?.let { drawPath(path, it) }
        paintColor(style.stroke, style.opacity)?.let { drawPath(path, it, style = Stroke(style.strokeWidth)) }
    }

    private fun DrawScope.drawStyledRect(x: Float, y: Float, width: Float, height: Float, style: VectorStyle) {
        paintColor(style.fill, style.opacity)?.let { drawRect(it, Offset(x, y), Size(width, height)) }
        paintColor(style.stroke, style.opacity)?.let {
            drawRect(it, Offset(x, y), Size(width, height), style = Stroke(style.strokeWidth))
        }
    }

    private fun DrawScope.drawStyledOval(x: Float, y: Float, width: Float, height: Float, style: VectorStyle) {
        paintColor(style.fill, style.opacity)?.let { drawOval(it, Offset(x, y), Size(width, height)) }
        paintColor(style.stroke, style.opacity)?.let {
            drawOval(it, Offset(x, y), Size(width, height), style = Stroke(style.strokeWidth))
        }
    }

    private fun DrawScope.drawLineNode(node: LineNode) {
        paintColor(node.style.stroke, node.style.opacity)?.let {
            drawLine(it, Offset(node.x1, node.y1), Offset(node.x2, node.y2), strokeWidth = node.style.strokeWidth)
        }
    }

    private fun DrawScope.drawPreview(preview: ToolPreview) {
        val color = Color(0xFF7DD3FC)
        when (preview) {
            is ToolPreview.Rect -> {
                val b = Bounds.fromPoints(preview.start, preview.end)
                drawRect(color.copy(alpha = 0.15f), Offset(b.left, b.top), Size(b.width, b.height))
                drawRect(color, Offset(b.left, b.top), Size(b.width, b.height), style = Stroke(1f))
            }
            is ToolPreview.Ellipse -> {
                val b = Bounds.fromPoints(preview.start, preview.end)
                drawOval(color.copy(alpha = 0.15f), Offset(b.left, b.top), Size(b.width, b.height))
                drawOval(color, Offset(b.left, b.top), Size(b.width, b.height), style = Stroke(1f))
            }
        }
    }

    private fun DrawScope.drawSelection(bounds: Bounds, zoom: Float) {
        val stroke = max(1f / zoom, 0.5f)
        drawRect(
            color = Color(0xFF38BDF8),
            topLeft = Offset(bounds.left, bounds.top),
            size = Size(bounds.width, bounds.height),
            style = Stroke(stroke),
        )
    }

    private fun DrawScope.drawGrid(zoom: Float, pan: Vec2) {
        val spacing = 40f * zoom
        if (spacing < 8f) return
        val color = Color(0xFF2A2F3A)
        var x = pan.x % spacing
        while (x < size.width) {
            drawLine(color, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
            x += spacing
        }
        var y = pan.y % spacing
        while (y < size.height) {
            drawLine(color, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            y += spacing
        }
    }

    private fun paintColor(paint: PaintValue, opacity: Float): Color? = when (paint) {
        is PaintValue.Color -> Color(paint.argb).copy(alpha = ((paint.argb ushr 24) / 255f) * opacity)
        PaintValue.None -> null
    }

    private fun findNode(nodes: List<VectorNode>, id: String): VectorNode? {
        nodes.forEach { node ->
            if (node.id == id) return node
            if (node is GroupNode) findNode(node.children, id)?.let { return it }
        }
        return null
    }
}
