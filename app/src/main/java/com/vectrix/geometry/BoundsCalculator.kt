package com.vectrix.geometry

import com.vectrix.document.EllipseNode
import com.vectrix.document.GroupNode
import com.vectrix.document.LineNode
import com.vectrix.document.PathCommand
import com.vectrix.document.PathNode
import com.vectrix.document.RectNode
import com.vectrix.document.VectorNode
import kotlin.math.max
import kotlin.math.min

object BoundsCalculator {
    fun boundsOf(node: VectorNode): Bounds? {
        val raw = when (node) {
            is GroupNode -> Bounds.union(node.children.mapNotNull(::boundsOf))
            is RectNode -> Bounds(node.x, node.y, node.x + node.width, node.y + node.height)
            is EllipseNode -> Bounds(node.cx - node.rx, node.cy - node.ry, node.cx + node.rx, node.cy + node.ry)
            is LineNode -> Bounds.fromPoints(Vec2(node.x1, node.y1), Vec2(node.x2, node.y2))
            is PathNode -> pathBounds(node.commands)
        }?.normalized()

        return raw?.let { applyTranslateOnly(it, node.transform.translateX, node.transform.translateY) }
    }

    private fun pathBounds(commands: List<PathCommand>): Bounds? {
        var left = Float.POSITIVE_INFINITY
        var top = Float.POSITIVE_INFINITY
        var right = Float.NEGATIVE_INFINITY
        var bottom = Float.NEGATIVE_INFINITY

        fun include(x: Float, y: Float) {
            left = min(left, x)
            top = min(top, y)
            right = max(right, x)
            bottom = max(bottom, y)
        }

        commands.forEach { command ->
            when (command) {
                is PathCommand.MoveTo -> include(command.x, command.y)
                is PathCommand.LineTo -> include(command.x, command.y)
                is PathCommand.QuadTo -> {
                    include(command.x1, command.y1)
                    include(command.x, command.y)
                }
                is PathCommand.CubicTo -> {
                    include(command.x1, command.y1)
                    include(command.x2, command.y2)
                    include(command.x, command.y)
                }
                PathCommand.Close -> Unit
            }
        }

        return if (left.isFinite()) Bounds(left, top, right, bottom) else null
    }

    private fun applyTranslateOnly(bounds: Bounds, dx: Float, dy: Float): Bounds =
        bounds.translated(dx, dy)
}
