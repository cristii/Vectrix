package com.vectrix.geometry

object MatrixMath {
    fun screenToDocument(screen: Vec2, zoom: Float, pan: Vec2): Vec2 =
        Vec2((screen.x - pan.x) / zoom, (screen.y - pan.y) / zoom)

    fun documentToScreen(document: Vec2, zoom: Float, pan: Vec2): Vec2 =
        Vec2(document.x * zoom + pan.x, document.y * zoom + pan.y)
}
