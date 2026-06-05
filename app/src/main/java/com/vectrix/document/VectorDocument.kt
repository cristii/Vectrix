package com.vectrix.document

data class VectorDocument(
    val width: Float,
    val height: Float,
    val viewBox: ViewBox = ViewBox(0f, 0f, width, height),
    val nodes: List<VectorNode> = emptyList(),
)

data class ViewBox(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
)

sealed interface VectorNode {
    val id: String
    val style: VectorStyle
    val transform: Transform
    val visible: Boolean
    val locked: Boolean
}

data class GroupNode(
    override val id: String,
    val children: List<VectorNode>,
    override val style: VectorStyle = VectorStyle(),
    override val transform: Transform = Transform.Identity,
    override val visible: Boolean = true,
    override val locked: Boolean = false,
) : VectorNode

data class PathNode(
    override val id: String,
    val commands: List<PathCommand>,
    override val style: VectorStyle = VectorStyle(),
    override val transform: Transform = Transform.Identity,
    override val visible: Boolean = true,
    override val locked: Boolean = false,
) : VectorNode

data class RectNode(
    override val id: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    override val style: VectorStyle = VectorStyle(),
    override val transform: Transform = Transform.Identity,
    override val visible: Boolean = true,
    override val locked: Boolean = false,
) : VectorNode

data class EllipseNode(
    override val id: String,
    val cx: Float,
    val cy: Float,
    val rx: Float,
    val ry: Float,
    override val style: VectorStyle = VectorStyle(),
    override val transform: Transform = Transform.Identity,
    override val visible: Boolean = true,
    override val locked: Boolean = false,
) : VectorNode

data class LineNode(
    override val id: String,
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    override val style: VectorStyle = VectorStyle(fill = PaintValue.None),
    override val transform: Transform = Transform.Identity,
    override val visible: Boolean = true,
    override val locked: Boolean = false,
) : VectorNode

data class VectorStyle(
    val fill: PaintValue = PaintValue.Color(0xFF79D6C4),
    val stroke: PaintValue = PaintValue.Color(0xFFE9EDF1),
    val strokeWidth: Float = 1.5f,
    val opacity: Float = 1f,
)

sealed interface PaintValue {
    data class Color(val argb: Long) : PaintValue
    data object None : PaintValue
}

data class Transform(
    val translateX: Float = 0f,
    val translateY: Float = 0f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val rotationDegrees: Float = 0f,
) {
    companion object {
        val Identity = Transform()
    }
}

sealed interface PathCommand {
    data class MoveTo(val x: Float, val y: Float) : PathCommand
    data class LineTo(val x: Float, val y: Float) : PathCommand
    data class QuadTo(val x1: Float, val y1: Float, val x: Float, val y: Float) : PathCommand
    data class CubicTo(
        val x1: Float,
        val y1: Float,
        val x2: Float,
        val y2: Float,
        val x: Float,
        val y: Float,
    ) : PathCommand
    data object Close : PathCommand
}
