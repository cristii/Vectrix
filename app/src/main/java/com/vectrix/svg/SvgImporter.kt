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
import com.vectrix.document.ViewBox
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

data class SvgImportResult(
    val document: VectorDocument?,
    val error: String? = null,
)

object SvgImporter {
    fun import(svg: String): SvgImportResult = runCatching {
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = false
            isExpandEntityReferences = false
        }
        val dom = factory.newDocumentBuilder().parse(ByteArrayInputStream(svg.toByteArray()))
        val root = dom.documentElement
        if (root.tagName.substringAfterLast(':') != "svg") {
            return SvgImportResult(null, "File is not an SVG document.")
        }
        val viewBox = parseViewBox(root.attr("viewBox"))
        val width = root.floatAttr("width") ?: viewBox?.width ?: 1024f
        val height = root.floatAttr("height") ?: viewBox?.height ?: 768f
        val finalViewBox = viewBox ?: ViewBox(0f, 0f, width, height)
        SvgImportResult(
            document = VectorDocument(
                width = width,
                height = height,
                viewBox = finalViewBox,
                nodes = parseChildren(root),
            ),
        )
    }.getOrElse { SvgImportResult(null, it.message ?: "Unable to parse SVG.") }

    private fun parseChildren(element: Element): List<VectorNode> {
        val nodes = mutableListOf<VectorNode>()
        val children = element.childNodes
        for (i in 0 until children.length) {
            val child = children.item(i)
            if (child is Element) parseNode(child)?.let(nodes::add)
        }
        return nodes
    }

    private fun parseNode(element: Element): VectorNode? {
        val tag = element.tagName.substringAfterLast(':')
        val id = element.attr("id").ifBlank { "svg-${tag}-${System.nanoTime()}" }
        val style = parseStyle(element)
        val transform = SvgTransformParser.parse(element.attr("transform"))
        return when (tag) {
            "g" -> GroupNode(id = id, children = parseChildren(element), style = style, transform = transform)
            "path" -> SvgPathParser.parse(element.attr("d")).getOrNull()?.let {
                PathNode(id = id, commands = it, style = style, transform = transform)
            }
            "rect" -> RectNode(
                id = id,
                x = element.floatAttr("x") ?: 0f,
                y = element.floatAttr("y") ?: 0f,
                width = element.floatAttr("width") ?: 0f,
                height = element.floatAttr("height") ?: 0f,
                style = style,
                transform = transform,
            )
            "circle" -> {
                val r = element.floatAttr("r") ?: 0f
                EllipseNode(
                    id = id,
                    cx = element.floatAttr("cx") ?: 0f,
                    cy = element.floatAttr("cy") ?: 0f,
                    rx = r,
                    ry = r,
                    style = style,
                    transform = transform,
                )
            }
            "ellipse" -> EllipseNode(
                id = id,
                cx = element.floatAttr("cx") ?: 0f,
                cy = element.floatAttr("cy") ?: 0f,
                rx = element.floatAttr("rx") ?: 0f,
                ry = element.floatAttr("ry") ?: 0f,
                style = style,
                transform = transform,
            )
            "line" -> LineNode(
                id = id,
                x1 = element.floatAttr("x1") ?: 0f,
                y1 = element.floatAttr("y1") ?: 0f,
                x2 = element.floatAttr("x2") ?: 0f,
                y2 = element.floatAttr("y2") ?: 0f,
                style = style.copy(fill = PaintValue.None),
                transform = transform,
            )
            "polyline", "polygon" -> pointsToPath(id, element.attr("points"), tag == "polygon", style, transform)
            else -> null
        }
    }

    private fun pointsToPath(
        id: String,
        points: String,
        closed: Boolean,
        style: VectorStyle,
        transform: com.vectrix.document.Transform,
    ): PathNode? {
        val values = Regex("""[-+]?(?:\d*\.\d+|\d+)(?:[eE][-+]?\d+)?""")
            .findAll(points)
            .map { it.value.toFloat() }
            .toList()
        if (values.size < 4) return null
        val commands = mutableListOf<PathCommand>(PathCommand.MoveTo(values[0], values[1]))
        var index = 2
        while (index + 1 < values.size) {
            commands += PathCommand.LineTo(values[index], values[index + 1])
            index += 2
        }
        if (closed) commands += PathCommand.Close
        return PathNode(id = id, commands = commands, style = style, transform = transform)
    }

    private fun parseStyle(element: Element): VectorStyle {
        val styleMap = element.attr("style")
            .split(";")
            .mapNotNull {
                val pair = it.split(":", limit = 2)
                if (pair.size == 2) pair[0].trim() to pair[1].trim() else null
            }
            .toMap()
        fun value(name: String) = element.attr(name).ifBlank { styleMap[name].orEmpty() }

        return VectorStyle(
            fill = SvgColorParser.parse(value("fill").ifBlank { "#79d6c4" }),
            stroke = SvgColorParser.parse(value("stroke").ifBlank { "#e9edf1" }),
            strokeWidth = value("stroke-width").toFloatOrNull() ?: 1.5f,
            opacity = value("opacity").toFloatOrNull()?.coerceIn(0f, 1f) ?: 1f,
        )
    }

    private fun parseViewBox(value: String): ViewBox? {
        val nums = value.split(Regex("""[\s,]+""")).mapNotNull { it.toFloatOrNull() }
        return if (nums.size == 4) ViewBox(nums[0], nums[1], nums[2], nums[3]) else null
    }

    private fun Element.attr(name: String): String =
        if (hasAttribute(name)) getAttribute(name) else ""

    private fun Element.floatAttr(name: String): Float? =
        attr(name).trim().removeSuffix("px").toFloatOrNull()
}
