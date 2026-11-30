package com.example.cipherappproject.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.ui.theme.StarlitColors

@Composable
fun Sparkle(
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    color: Color = MaterialTheme.colorScheme.secondary
) {
    Canvas(modifier.size(size)) { sparkle(center, this.size.minDimension / 2, color) }
}

fun DrawScope.sparkle(at: Offset, radius: Float, color: Color) {
    val pinch = radius * 0.16f
    val path = Path().apply {
        moveTo(at.x, at.y - radius)
        quadraticTo(at.x + pinch, at.y - pinch, at.x + radius, at.y)
        quadraticTo(at.x + pinch, at.y + pinch, at.x, at.y + radius)
        quadraticTo(at.x - pinch, at.y + pinch, at.x - radius, at.y)
        quadraticTo(at.x - pinch, at.y - pinch, at.x, at.y - radius)
        close()
    }
    drawPath(path, color)
}

fun DrawScope.crescent(at: Offset, radius: Float, color: Color) {
    val full = Path().apply { addOval(androidx.compose.ui.geometry.Rect(at, radius)) }
    val bite = Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                Offset(at.x + radius * 0.55f, at.y - radius * 0.3f), radius * 0.85f
            )
        )
    }
    drawPath(Path.combine(PathOperation.Difference, full, bite), color)
}

private fun DrawScope.polygon(color: Color, vararg points: Pair<Float, Float>) {
    val path = Path().apply {
        points.forEachIndexed { i, (x, y) ->
            val px = x * size.width
            val py = y * size.height
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(path, color)
}

@Composable
fun CampsiteScene(modifier: Modifier = Modifier) {
    val hill = MaterialTheme.colorScheme.secondary
    val water = MaterialTheme.colorScheme.primary
    val tent = MaterialTheme.colorScheme.tertiary
    Canvas(modifier.clipToBounds()) {
        drawRect(StarlitColors.sky)
        drawCircle(
            StarlitColors.moon,
            radius = size.height * 0.12f,
            center = Offset(size.width * 0.82f, size.height * 0.26f)
        )
        polygon(hill, 0f to 0.78f, 0.26f to 0.38f, 0.5f to 0.76f, 0.72f to 0.48f, 1f to 0.8f, 1f to 1f, 0f to 1f)
        drawOval(
            water,
            topLeft = Offset(-size.width * 0.3f, size.height * 0.76f),
            size = Size(size.width * 1.4f, size.height * 0.7f)
        )
        val half = minOf(size.height * 0.28f, size.width * 0.2f) / size.width
        polygon(tent, 0.46f - half to 0.9f, 0.46f to 0.55f, 0.46f + half to 0.9f)
    }
}

@Composable
fun TentArt(modifier: Modifier = Modifier) {
    val tent = MaterialTheme.colorScheme.primary
    val door = MaterialTheme.colorScheme.tertiary
    Canvas(modifier.size(96.dp, 72.dp)) {
        crescent(Offset(size.width * 0.72f, size.height * 0.26f), size.height * 0.24f, door)
        polygon(tent, 0.08f to 0.92f, 0.42f to 0.32f, 0.76f to 0.92f)
        polygon(door, 0.32f to 0.92f, 0.42f to 0.62f, 0.52f to 0.92f)
        drawLine(
            tent,
            Offset(0f, size.height * 0.92f),
            Offset(size.width, size.height * 0.92f),
            strokeWidth = 2.dp.toPx()
        )
    }
}

@Composable
fun RatingLine(text: String, modifier: Modifier = Modifier) {
    Text(
        buildAnnotatedString {
            append(text)
            if (text.startsWith("★")) addStyle(SpanStyle(color = StarlitColors.star), 0, 1)
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

@Composable
fun NightSky(modifier: Modifier = Modifier) {
    val accent = MaterialTheme.colorScheme.onPrimaryContainer
    Canvas(modifier.size(180.dp, 120.dp)) {
        crescent(Offset(size.width * 0.5f, size.height * 0.5f), size.height * 0.42f, StarlitColors.moon)
        sparkle(Offset(size.width * 0.12f, size.height * 0.18f), 12.dp.toPx(), accent)
        sparkle(Offset(size.width * 0.82f, size.height * 0.25f), 16.dp.toPx(), StarlitColors.moon)
        drawCircle(accent, 3.dp.toPx(), Offset(size.width * 0.08f, size.height * 0.8f))
        drawCircle(accent, 4.dp.toPx(), Offset(size.width * 0.9f, size.height * 0.72f))
    }
}

@Composable
fun Hills(modifier: Modifier = Modifier) {
    val hill = MaterialTheme.colorScheme.secondary
    val ground = MaterialTheme.colorScheme.background
    val tent = MaterialTheme.colorScheme.tertiary
    Canvas(modifier) {
        polygon(hill, 0f to 0.82f, 0.23f to 0.18f, 0.41f to 0.66f, 0.64f to 0.02f, 1f to 0.78f, 1f to 1f, 0f to 1f)
        val wave = Path().apply {
            moveTo(0f, size.height * 0.86f)
            cubicTo(
                size.width * 0.35f, size.height * 0.46f,
                size.width * 0.7f, size.height * 1.16f,
                size.width, size.height * 0.78f
            )
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(wave, ground)
        polygon(tent, 0.73f to 0.76f, 0.795f to 0.4f, 0.86f to 0.76f, 0.815f to 0.76f, 0.795f to 0.6f, 0.775f to 0.76f)
    }
}
