package com.duoc.rotompedia.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Original 24-unit geometry, not traced or extracted from game artwork. */
internal val originalTypeSymbols: Map<String, ImageVector> = buildMap {
    fun symbol(type: String, draw: ImageVector.Builder.() -> Unit) {
        put(type, ImageVector.Builder("RotomType_$type", 24.dp, 24.dp, 24f, 24f).apply(draw).build())
    }
    val ink = SolidColor(Color.White)
    symbol("grass") {
        path(fill = ink) {
            moveTo(2f, 21f); curveTo(2f, 14f, 5f, 8f, 9f, 5f)
            curveTo(8f, 12f, 6f, 18f, 2f, 21f); close()
            moveTo(8f, 21f); curveTo(9f, 12f, 13f, 5f, 18f, 2f)
            curveTo(17f, 11f, 14f, 18f, 8f, 21f); close()
            moveTo(15f, 21f); curveTo(16f, 16f, 19f, 12f, 23f, 10f)
            curveTo(22f, 16f, 20f, 20f, 15f, 21f); close()
        }
    }
    symbol("flying") {
        path(fill = ink, pathFillType = PathFillType.EvenOdd) {
            moveTo(3f, 22f); lineTo(7f, 12f)
            curveTo(10f, 5f, 17f, 2f, 23f, 2f)
            curveTo(22f, 9f, 18f, 15f, 10f, 17f)
            lineTo(5f, 23f); close()
            moveTo(8f, 15f); lineTo(18f, 6f); lineTo(10f, 16f); close()
            moveTo(12f, 12f); lineTo(20f, 9f); lineTo(13f, 14f); close()
        }
    }
    symbol("poison") {
        path(fill = ink) {
            moveTo(12f, 2f); arcToRelative(4f, 4f, 0f, true, true, 0f, 8f)
            arcToRelative(4f, 4f, 0f, true, true, 0f, -8f); close()
            moveTo(5f, 10f); arcToRelative(3f, 3f, 0f, true, true, 0f, 6f)
            arcToRelative(3f, 3f, 0f, true, true, 0f, -6f); close()
            moveTo(19f, 11f); arcToRelative(2.5f, 2.5f, 0f, true, true, 0f, 5f)
            arcToRelative(2.5f, 2.5f, 0f, true, true, 0f, -5f); close()
            moveTo(2f, 21f); curveTo(3f, 18f, 8f, 20f, 10f, 16f)
            curveTo(13f, 13f, 15f, 19f, 18f, 18f)
            curveTo(21f, 18f, 23f, 20f, 22f, 21f)
            curveTo(17f, 23f, 6f, 23f, 2f, 21f); close()
        }
    }
    symbol("fighting") {
        path(fill = ink) {
            moveTo(6f, 13f); lineTo(6f, 4f); lineTo(9f, 4f); lineTo(9f, 11f)
            lineTo(10f, 11f); lineTo(10f, 2f); lineTo(13f, 2f); lineTo(13f, 11f)
            lineTo(14f, 11f); lineTo(14f, 3f); lineTo(17f, 3f); lineTo(17f, 11f)
            lineTo(18f, 11f); lineTo(18f, 5f); lineTo(21f, 5f); lineTo(21f, 15f)
            lineTo(17f, 19f); lineTo(17f, 23f); lineTo(7f, 23f); lineTo(7f, 19f)
            lineTo(2f, 14f); lineTo(2f, 10f); lineTo(5f, 10f); lineTo(5f, 13f); close()
        }
    }
    symbol("ground") {
        path(fill = ink) {
            moveTo(2f, 17f); lineTo(7f, 11f); lineTo(17f, 11f); lineTo(22f, 17f); close()
            moveTo(2f, 20f); lineTo(22f, 20f); lineTo(22f, 23f); lineTo(2f, 23f); close()
            moveTo(4f, 4f); lineTo(7f, 4f); lineTo(7f, 7f); lineTo(4f, 7f); close()
            moveTo(11f, 2f); lineTo(14f, 2f); lineTo(14f, 5f); lineTo(11f, 5f); close()
            moveTo(18f, 5f); lineTo(21f, 5f); lineTo(21f, 8f); lineTo(18f, 8f); close()
        }
    }
    symbol("psychic") {
        path(stroke = ink, strokeLineWidth = 2.4f) {
            moveTo(12f, 12f)
            curveTo(15f, 8f, 19f, 13f, 15f, 16f)
            curveTo(10f, 20f, 4f, 14f, 7f, 8f)
            curveTo(11f, 1f, 22f, 5f, 22f, 13f)
            curveTo(22f, 22f, 8f, 26f, 2f, 17f)
        }
    }
}
