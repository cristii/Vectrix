package com.vectrix.geometry

import kotlin.math.max
import kotlin.math.min

data class Vec2(val x: Float, val y: Float) {
    operator fun plus(other: Vec2) = Vec2(x + other.x, y + other.y)
    operator fun minus(other: Vec2) = Vec2(x - other.x, y - other.y)
}

data class Bounds(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top

    fun contains(point: Vec2): Boolean =
        point.x in left..right && point.y in top..bottom

    fun inflate(amount: Float): Bounds =
        Bounds(left - amount, top - amount, right + amount, bottom + amount)

    fun translated(dx: Float, dy: Float): Bounds =
        Bounds(left + dx, top + dy, right + dx, bottom + dy)

    companion object {
        fun fromPoints(a: Vec2, b: Vec2): Bounds =
            Bounds(min(a.x, b.x), min(a.y, b.y), max(a.x, b.x), max(a.y, b.y))

        fun union(bounds: List<Bounds>): Bounds? {
            if (bounds.isEmpty()) return null
            return bounds.reduce { acc, next ->
                Bounds(
                    left = min(acc.left, next.left),
                    top = min(acc.top, next.top),
                    right = max(acc.right, next.right),
                    bottom = max(acc.bottom, next.bottom),
                )
            }
        }
    }
}

fun Bounds.normalized(): Bounds =
    Bounds(min(left, right), min(top, bottom), max(left, right), max(top, bottom))
