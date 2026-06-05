package com.vectrix.geometry

import com.vectrix.document.GroupNode
import com.vectrix.document.VectorDocument
import com.vectrix.document.VectorNode

object HitTesting {
    fun hitTest(document: VectorDocument, point: Vec2): VectorNode? =
        hitNodes(document.nodes.asReversed(), point)

    private fun hitNodes(nodes: List<VectorNode>, point: Vec2): VectorNode? {
        for (node in nodes) {
            if (!node.visible || node.locked) continue
            if (node is GroupNode) {
                val child = hitNodes(node.children.asReversed(), point)
                if (child != null) return child
            }
            val bounds = BoundsCalculator.boundsOf(node)?.inflate(4f)
            if (bounds?.contains(point) == true) return node
        }
        return null
    }
}
