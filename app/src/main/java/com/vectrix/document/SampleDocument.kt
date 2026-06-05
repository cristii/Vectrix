package com.vectrix.document

object SampleDocument {
    fun create(): VectorDocument = VectorDocument(
        width = 960f,
        height = 640f,
        viewBox = ViewBox(0f, 0f, 960f, 640f),
        nodes = listOf(
            RectNode(
                id = "sample-rect",
                x = 120f,
                y = 120f,
                width = 260f,
                height = 160f,
                style = VectorStyle(
                    fill = PaintValue.Color(0xFF2DD4BF),
                    stroke = PaintValue.Color(0xFFF8FAFC),
                    strokeWidth = 4f,
                ),
            ),
            EllipseNode(
                id = "sample-ellipse",
                cx = 560f,
                cy = 220f,
                rx = 140f,
                ry = 95f,
                style = VectorStyle(
                    fill = PaintValue.Color(0xFFF59E0B),
                    stroke = PaintValue.Color(0xFF111827),
                    strokeWidth = 3f,
                    opacity = 0.9f,
                ),
            ),
            PathNode(
                id = "sample-path",
                commands = listOf(
                    PathCommand.MoveTo(240f, 440f),
                    PathCommand.CubicTo(350f, 330f, 520f, 560f, 680f, 410f),
                    PathCommand.LineTo(720f, 500f),
                ),
                style = VectorStyle(
                    fill = PaintValue.None,
                    stroke = PaintValue.Color(0xFF93C5FD),
                    strokeWidth = 8f,
                ),
            ),
        ),
    )
}
