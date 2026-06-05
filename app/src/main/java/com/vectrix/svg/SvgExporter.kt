package com.vectrix.svg

import com.vectrix.document.EllipseNode
import com.vectrix.document.GroupNode
import com.vectrix.document.LineNode
import com.vectrix.document.PaintValue
import com.vectrix.document.PathCommand
import com.vectrix.document.PathNode
import com.vectrix.document.RectNode
import com.vectrix.document.VectorDocument
import com.vectrix.document.VectorNode
import com.vectrix.document.VectorStyle

object SvgExporter {
    fun export(document: VectorDocument): String = buildString {
        append("""<svg xmlns="http://www.w3.org/2000/svg" """)
        append("""width="${fmt(document.width)}" height="${fmt(document.height)}" """)
        append("""viewBox="${fmt(document.viewBox.x)} ${fmt(document.viewBox.y)} ${fmt(document.viewBox.width)} ${fmt(document.viewBox.height)}">""")
        append('\n')
        document.nodes.forEach { appendNode(it, 1) }
        append("</svg>\n")
    }

    private fun StringBuilder.appendNode(node: VectorNode, indent: Int) {
        if (!node.visible) return
        val pad = "  ".repeat(indent)
        when (node) {
            is GroupNode -> {
                append(pad).append("""<g id="${esc(node.id)}"""")
                appendStyle(node.style)
                appendTransform(node)
                append(">\n")
                node.children.forEach { appendNode(it, indent + 1) }
                append(pad).append("</g>\n")
            }
            is PathNode -> {
                append(pad).append("""<path id="${esc(node.id)}" d="${pathData(node.commands)}"""")
                appendStyle(node.style)
                appendTransform(node)
                append(" />\n")
            }
            is RectNode -> {
                append(pad).append("""<rect id="${esc(node.id)}" x="${fmt(node.x)}" y="${fmt(node.y)}" width="${fmt(node.width)}" height="${fmt(node.height)}"""")
                appendStyle(node.style)
                appendTransform(node)
                append(" />\n")
            }
            is EllipseNode -> {
                append(pad).append("""<ellipse id="${esc(node.id)}" cx="${fmt(node.cx)}" cy="${fmt(node.cy)}" rx="${fmt(node.rx)}" ry="${fmt(node.ry)}"""")
                appendStyle(node.style)
                appendTransform(node)
                append(" />\n")
            }
            is LineNode -> {
                append(pad).append("""<line id="${esc(node.id)}" x1="${fmt(node.x1)}" y1="${fmt(node.y1)}" x2="${fmt(node.x2)}" y2="${fmt(node.y2)}"""")
                appendStyle(node.style)
                appendTransform(node)
                append(" />\n")
            }
        }
    }

    private fun StringBuilder.appendStyle(style: VectorStyle) {
        append(""" fill="${SvgColorParser.toSvg(style.fill)}"""")
        append(""" stroke="${SvgColorParser.toSvg(style.stroke)}"""")
        append(""" stroke-width="${fmt(style.strokeWidth)}"""")
        if (style.opacity != 1f) append(""" opacity="${fmt(style.opacity)}"""")
    }

    private fun StringBuilder.appendTransform(node: VectorNode) {
        SvgTransformParser.toSvg(node.transform)?.let { append(""" transform="${esc(it)}"""") }
    }

    private fun pathData(commands: List<PathCommand>): String = commands.joinToString(" ") { command ->
        when (command) {
            is PathCommand.MoveTo -> "M ${fmt(command.x)} ${fmt(command.y)}"
            is PathCommand.LineTo -> "L ${fmt(command.x)} ${fmt(command.y)}"
            is PathCommand.QuadTo -> "Q ${fmt(command.x1)} ${fmt(command.y1)} ${fmt(command.x)} ${fmt(command.y)}"
            is PathCommand.CubicTo -> "C ${fmt(command.x1)} ${fmt(command.y1)} ${fmt(command.x2)} ${fmt(command.y2)} ${fmt(command.x)} ${fmt(command.y)}"
            PathCommand.Close -> "Z"
        }
    }

    private fun fmt(value: Float): String =
        if (value % 1f == 0f) value.toInt().toString() else value.toString()

    private fun esc(value: String): String =
        value.replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;").replace(">", "&gt;")
}
