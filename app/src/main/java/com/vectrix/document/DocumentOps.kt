package com.vectrix.document

object DocumentOps {
    fun addNode(document: VectorDocument, node: VectorNode): VectorDocument =
        document.copy(nodes = document.nodes + node)

    fun deleteNode(document: VectorDocument, nodeId: String): Pair<VectorDocument, VectorNode?> {
        var deleted: VectorNode? = null
        val nextNodes = deleteFrom(document.nodes, nodeId) { deleted = it }
        return document.copy(nodes = nextNodes) to deleted
    }

    fun updateNode(document: VectorDocument, nodeId: String, update: (VectorNode) -> VectorNode): VectorDocument =
        document.copy(nodes = updateIn(document.nodes, nodeId, update))

    fun findNode(document: VectorDocument, nodeId: String): VectorNode? = findIn(document.nodes, nodeId)

    private fun deleteFrom(
        nodes: List<VectorNode>,
        nodeId: String,
        onDeleted: (VectorNode) -> Unit,
    ): List<VectorNode> = nodes.mapNotNull { node ->
        when {
            node.id == nodeId -> {
                onDeleted(node)
                null
            }
            node is GroupNode -> node.copy(children = deleteFrom(node.children, nodeId, onDeleted))
            else -> node
        }
    }

    private fun updateIn(
        nodes: List<VectorNode>,
        nodeId: String,
        update: (VectorNode) -> VectorNode,
    ): List<VectorNode> = nodes.map { node ->
        when {
            node.id == nodeId -> update(node)
            node is GroupNode -> node.copy(children = updateIn(node.children, nodeId, update))
            else -> node
        }
    }

    private fun findIn(nodes: List<VectorNode>, nodeId: String): VectorNode? {
        for (node in nodes) {
            if (node.id == nodeId) return node
            if (node is GroupNode) {
                val found = findIn(node.children, nodeId)
                if (found != null) return found
            }
        }
        return null
    }
}
