package com.vectrix.svg

import com.vectrix.document.PathCommand

object SvgPathParser {
    private val tokenRegex = Regex("""[AaCcHhLlMmQqSsTtVvZz]|[-+]?(?:\d*\.\d+|\d+)(?:[eE][-+]?\d+)?""")

    fun parse(pathData: String?): Result<List<PathCommand>> = runCatching {
        val tokens = tokenRegex.findAll(pathData.orEmpty()).map { it.value }.toList()
        val commands = mutableListOf<PathCommand>()
        var index = 0
        var command = ' '
        var currentX = 0f
        var currentY = 0f
        var subpathX = 0f
        var subpathY = 0f

        fun hasNumber(): Boolean = index < tokens.size && !tokens[index][0].isLetter()
        fun nextNumber(): Float {
            if (!hasNumber()) error("Expected number at token $index")
            return tokens[index++].toFloat()
        }
        fun absoluteX(value: Float) = if (command.isLowerCase()) currentX + value else value
        fun absoluteY(value: Float) = if (command.isLowerCase()) currentY + value else value

        while (index < tokens.size) {
            if (tokens[index][0].isLetter()) {
                command = tokens[index++][0]
            }

            when (command) {
                'M', 'm' -> {
                    val x = absoluteX(nextNumber())
                    val y = absoluteY(nextNumber())
                    commands += PathCommand.MoveTo(x, y)
                    currentX = x
                    currentY = y
                    subpathX = x
                    subpathY = y
                    command = if (command == 'm') 'l' else 'L'
                    while (hasNumber()) {
                        val lx = absoluteX(nextNumber())
                        val ly = absoluteY(nextNumber())
                        commands += PathCommand.LineTo(lx, ly)
                        currentX = lx
                        currentY = ly
                    }
                }
                'L', 'l' -> while (hasNumber()) {
                    val x = absoluteX(nextNumber())
                    val y = absoluteY(nextNumber())
                    commands += PathCommand.LineTo(x, y)
                    currentX = x
                    currentY = y
                }
                'H', 'h' -> while (hasNumber()) {
                    val x = absoluteX(nextNumber())
                    commands += PathCommand.LineTo(x, currentY)
                    currentX = x
                }
                'V', 'v' -> while (hasNumber()) {
                    val y = absoluteY(nextNumber())
                    commands += PathCommand.LineTo(currentX, y)
                    currentY = y
                }
                'C', 'c' -> while (hasNumber()) {
                    val x1 = absoluteX(nextNumber())
                    val y1 = absoluteY(nextNumber())
                    val x2 = absoluteX(nextNumber())
                    val y2 = absoluteY(nextNumber())
                    val x = absoluteX(nextNumber())
                    val y = absoluteY(nextNumber())
                    commands += PathCommand.CubicTo(x1, y1, x2, y2, x, y)
                    currentX = x
                    currentY = y
                }
                'Q', 'q' -> while (hasNumber()) {
                    val x1 = absoluteX(nextNumber())
                    val y1 = absoluteY(nextNumber())
                    val x = absoluteX(nextNumber())
                    val y = absoluteY(nextNumber())
                    commands += PathCommand.QuadTo(x1, y1, x, y)
                    currentX = x
                    currentY = y
                }
                'Z', 'z' -> {
                    commands += PathCommand.Close
                    currentX = subpathX
                    currentY = subpathY
                    command = ' '
                }
                else -> error("Unsupported path command: $command")
            }
        }
        commands
    }
}
