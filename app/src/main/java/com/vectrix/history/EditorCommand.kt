package com.vectrix.history

import com.vectrix.document.DocumentOps
import com.vectrix.document.Transform
import com.vectrix.document.VectorDocument
import com.vectrix.document.VectorNode
import com.vectrix.document.VectorStyle

interface EditorCommand {
    fun apply(document: VectorDocument): VectorDocument
    fun revert(document: VectorDocument): VectorDocument
}

data class AddNodeCommand(val node: VectorNode) : EditorCommand {
    override fun apply(document: VectorDocument): VectorDocument = DocumentOps.addNode(document, node)
    override fun revert(document: VectorDocument): VectorDocument = DocumentOps.deleteNode(document, node.id).first
}

data class DeleteNodeCommand(val node: VectorNode) : EditorCommand {
    override fun apply(document: VectorDocument): VectorDocument = DocumentOps.deleteNode(document, node.id).first
    override fun revert(document: VectorDocument): VectorDocument = DocumentOps.addNode(document, node)
}

data class MoveNodeCommand(val nodeId: String, val dx: Float, val dy: Float) : EditorCommand {
    override fun apply(document: VectorDocument): VectorDocument = move(document, dx, dy)
    override fun revert(document: VectorDocument): VectorDocument = move(document, -dx, -dy)

    private fun move(document: VectorDocument, offsetX: Float, offsetY: Float): VectorDocument =
        DocumentOps.updateNode(document, nodeId) { node ->
            val t = node.transform
            node.withTransform(t.copy(translateX = t.translateX + offsetX, translateY = t.translateY + offsetY))
        }
}

data class UpdateStyleCommand(
    val nodeId: String,
    val oldStyle: VectorStyle,
    val newStyle: VectorStyle,
) : EditorCommand {
    override fun apply(document: VectorDocument): VectorDocument =
        DocumentOps.updateNode(document, nodeId) { it.withStyle(newStyle) }

    override fun revert(document: VectorDocument): VectorDocument =
        DocumentOps.updateNode(document, nodeId) { it.withStyle(oldStyle) }
}

fun VectorNode.withTransform(transform: Transform): VectorNode = when (this) {
    is com.vectrix.document.GroupNode -> copy(transform = transform)
    is com.vectrix.document.PathNode -> copy(transform = transform)
    is com.vectrix.document.RectNode -> copy(transform = transform)
    is com.vectrix.document.EllipseNode -> copy(transform = transform)
    is com.vectrix.document.LineNode -> copy(transform = transform)
}

fun VectorNode.withStyle(style: VectorStyle): VectorNode = when (this) {
    is com.vectrix.document.GroupNode -> copy(style = style)
    is com.vectrix.document.PathNode -> copy(style = style)
    is com.vectrix.document.RectNode -> copy(style = style)
    is com.vectrix.document.EllipseNode -> copy(style = style)
    is com.vectrix.document.LineNode -> copy(style = style)
}
