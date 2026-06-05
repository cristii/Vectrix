package com.vectrix.render

import androidx.compose.ui.graphics.Path
import com.vectrix.document.PathCommand

object PathBuilder {
    fun build(commands: List<PathCommand>): Path = Path().apply {
        commands.forEach { command ->
            when (command) {
                is PathCommand.MoveTo -> moveTo(command.x, command.y)
                is PathCommand.LineTo -> lineTo(command.x, command.y)
                is PathCommand.QuadTo -> quadraticBezierTo(command.x1, command.y1, command.x, command.y)
                is PathCommand.CubicTo -> cubicTo(command.x1, command.y1, command.x2, command.y2, command.x, command.y)
                PathCommand.Close -> close()
            }
        }
    }
}
