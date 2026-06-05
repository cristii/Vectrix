package com.vectrix.svg

import com.vectrix.document.Transform

object SvgTransformParser {
    private val commandRegex = Regex("""([a-zA-Z]+)\(([^)]*)\)""")
    private val numberRegex = Regex("""[-+]?(?:\d*\.\d+|\d+)(?:[eE][-+]?\d+)?""")

    fun parse(value: String?): Transform {
        if (value.isNullOrBlank()) return Transform.Identity
        var transform = Transform.Identity
        commandRegex.findAll(value).forEach { match ->
            val name = match.groupValues[1]
            val numbers = numberRegex.findAll(match.groupValues[2]).map { it.value.toFloat() }.toList()
            transform = when (name) {
                "translate" -> transform.copy(
                    translateX = transform.translateX + numbers.getOrElse(0) { 0f },
                    translateY = transform.translateY + numbers.getOrElse(1) { 0f },
                )
                "scale" -> {
                    val sx = numbers.getOrElse(0) { 1f }
                    val sy = numbers.getOrElse(1) { sx }
                    transform.copy(scaleX = transform.scaleX * sx, scaleY = transform.scaleY * sy)
                }
                "rotate" -> transform.copy(
                    rotationDegrees = transform.rotationDegrees + numbers.getOrElse(0) { 0f },
                )
                else -> transform
            }
        }
        return transform
    }

    fun toSvg(transform: Transform): String? {
        if (transform == Transform.Identity) return null
        val parts = buildList {
            if (transform.translateX != 0f || transform.translateY != 0f) {
                add("translate(${fmt(transform.translateX)} ${fmt(transform.translateY)})")
            }
            if (transform.scaleX != 1f || transform.scaleY != 1f) {
                add("scale(${fmt(transform.scaleX)} ${fmt(transform.scaleY)})")
            }
            if (transform.rotationDegrees != 0f) {
                add("rotate(${fmt(transform.rotationDegrees)})")
            }
        }
        return parts.joinToString(" ").ifBlank { null }
    }

    private fun fmt(value: Float): String =
        if (value % 1f == 0f) value.toInt().toString() else value.toString()
}
