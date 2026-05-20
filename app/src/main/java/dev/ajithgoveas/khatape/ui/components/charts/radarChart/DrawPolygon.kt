package dev.ajithgoveas.khatape.ui.components.charts.radarChart

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import dev.ajithgoveas.khatape.ui.components.charts.radarChart.model.Polygon

internal fun drawPolygonShape(
    drawScope: DrawScope,
    polygon: Polygon,
    radius: Float,
    scalarValue: Double,
    center: Offset,
    scalarSteps: Int
) {
    val polygonEndPoints =
        getPolygonShapeEndPoints(polygon.values, radius, scalarValue, center, scalarSteps)
    val path = Path().apply {
        drawPolygon(polygonEndPoints)
    }

    drawScope.apply {
        drawPath(
            path,
            color = polygon.style.borderColor,
            style = Stroke(polygon.style.borderStrokeWidth),
            alpha = polygon.style.borderColorAlpha
        )
        drawPath(
            path,
            color = polygon.style.fillColor,
            style = Fill,
            alpha = polygon.style.fillColorAlpha
        )
        // Draw distinct Shadcn-style data dots at each vertex
        polygonEndPoints.forEach { point ->
            drawCircle(
                color = polygon.style.borderColor,
                radius = 4.dp.toPx(),
                center = point,
                alpha = 1.0f // Solid dot for clear visibility
            )
        }
    }
}

private fun Path.drawPolygon(polygonCorners: List<Offset>) {
    moveTo(polygonCorners[0].x, polygonCorners[0].y)
    polygonCorners.forEachIndexed { _, offset ->
        lineTo(offset.x, offset.y)
    }
    close()
}