package com.vectrix.svg

import com.vectrix.document.PaintValue

object SvgColorParser {
    private val named = mapOf(
        "black" to 0xFF000000,
        "white" to 0xFFFFFFFF,
        "red" to 0xFFFF0000,
        "green" to 0xFF008000,
        "blue" to 0xFF0000FF,
        "yellow" to 0xFFFFFF00,
        "transparent" to 0x00000000,
    )

    fun parse(value: String?): PaintValue {
        val text = value?.trim()?.lowercase().orEmpty()
        if (text.isEmpty() || text == "none") return PaintValue.None
        val argb = when {
            text.startsWith("#") -> parseHex(text)
            text.startsWith("rgb(") -> parseRgb(text)
            else -> named[text]
        }
        return argb?.let { PaintValue.Color(it) } ?: PaintValue.None
    }

    fun toSvg(paint: PaintValue): String = when (paint) {
        is PaintValue.Color -> {
            val rgb = paint.argb and 0x00FFFFFF
            "#${rgb.toString(16).padStart(6, '0')}"
        }
        PaintValue.None -> "none"
    }

    private fun parseHex(text: String): Long? = when (text.length) {
        4 -> {
            val r = text[1].digitToIntOrNull(16) ?: return null
            val g = text[2].digitToIntOrNull(16) ?: return null
            val b = text[3].digitToIntOrNull(16) ?: return null
            0xFF000000 or (r * 17L shl 16) or (g * 17L shl 8) or (b * 17L)
        }
        7 -> text.drop(1).toLongOrNull(16)?.let { 0xFF000000 or it }
        else -> null
    }

    private fun parseRgb(text: String): Long? {
        val parts = text.removePrefix("rgb(").removeSuffix(")").split(",").map { it.trim().toIntOrNull() }
        if (parts.size != 3 || parts.any { it == null }) return null
        val (r, g, b) = parts.map { it!!.coerceIn(0, 255) }
        return 0xFF000000 or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()
    }
}
