package com.duoc.rotompedia.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.duoc.rotompedia.data.reference.ReferencePresentation
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Original geometry for the conventional impact / concentric waves / split-circle symbols. */
@Composable
fun MoveCategoryIcon(category: String, modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current, description: String? = ReferencePresentation.category(category)) {
    Canvas(modifier.semantics { if (description != null) contentDescription = description }) {
        val unit = minOf(size.width, size.height) / 24f
        val center = Offset(size.width / 2, size.height / 2)
        when (category) {
            "physical" -> {
                val impact = Path().apply {
                    fillType = PathFillType.EvenOdd
                    listOf(11f to 6.8f, 6.5f to 4.1f).forEach { (outer, inner) ->
                        repeat(20) { point ->
                            val angle = point * PI / 10 - PI / 2
                            val radius = (if (point % 2 == 0) outer else inner) * unit
                            val x = center.x + cos(angle).toFloat() * radius
                            val y = center.y + sin(angle).toFloat() * radius
                            if (point == 0) moveTo(x, y) else lineTo(x, y)
                        }
                        close()
                    }
                }
                drawPath(impact, tint)
            }
            "special" -> listOf(22f to 16f, 14.5f to 10f, 7f to 4f).forEach { (w, h) ->
                val oval = Size(w * unit, h * unit)
                drawOval(tint, Offset(center.x - oval.width / 2, center.y - oval.height / 2), oval,
                    style = Stroke(1.7f * unit))
            }
            "status" -> {
                drawCircle(tint, 10f * unit, center, style = Stroke(1.7f * unit))
                val split = Path().apply {
                    moveTo(center.x, center.y - 10f * unit)
                    cubicTo(center.x - 13.3f * unit, center.y - 10f * unit,
                        center.x - 13.3f * unit, center.y + 10f * unit, center.x, center.y + 10f * unit)
                    cubicTo(center.x - 7f * unit, center.y + 4f * unit,
                        center.x + 7f * unit, center.y - 4f * unit, center.x, center.y - 10f * unit)
                    close()
                }
                drawPath(split, tint)
            }
            else -> drawCircle(tint, 8f * unit, center, style = Stroke(1.7f * unit))
        }
    }
}
