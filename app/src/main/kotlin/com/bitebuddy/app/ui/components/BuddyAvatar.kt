package com.bitebuddy.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bitebuddy.app.domain.BuddyMood
import com.bitebuddy.app.ui.theme.BiteBuddyTheme
import com.bitebuddy.app.ui.theme.Coral
import com.bitebuddy.app.ui.theme.Cream
import com.bitebuddy.app.ui.theme.GreenBright
import com.bitebuddy.app.ui.theme.Ink
import com.bitebuddy.app.ui.theme.LeafDeep
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlinx.coroutines.delay

data class HeadphoneColors(
    val band: Color,
    val cup: Color,
    val cupDark: Color
)

fun headphoneColors(key: String): HeadphoneColors = when (key) {
    "mint" -> HeadphoneColors(Color(0xFF9AD9BF), Color(0xFF59B492), Color(0xFF3C8D71))
    "coral" -> HeadphoneColors(Color(0xFFF2AF9A), Color(0xFFDD7059), Color(0xFFB9523E))
    "sky" -> HeadphoneColors(Color(0xFFA6CEEA), Color(0xFF6BA3D2), Color(0xFF4B7FAB))
    else -> HeadphoneColors(Color(0xFFB7A0EC), Color(0xFF8C6FD6), Color(0xFF6E53B8))
}

/**
 * A hand-drawn Compose buddy. No bitmap assets: every mood is drawn,
 * which keeps the APK small and the animation flexible.
 */
@Composable
fun BuddyAvatar(
    mood: BuddyMood,
    modifier: Modifier = Modifier,
    headphoneColor: String = "lilac"
) {
    val headphones = remember(headphoneColor) { headphoneColors(headphoneColor) }
    val motion = rememberInfiniteTransition(label = "buddy-motion")
    val bob by motion.animateFloat(
        initialValue = 0f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    val sparkle by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkle"
    )

    var blink by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(3200)
            blink = true
            delay(120)
            blink = false
            delay(900)
        }
    }

    Canvas(
        modifier = modifier.semantics {
            contentDescription = "Buddy is ${mood.label.lowercase()}"
        }
    ) {
        val unit = min(size.width / 220f, size.height / 240f)
        val ox = (size.width - 220f * unit) / 2f
        val oy = (size.height - 240f * unit) / 2f

        fun p(x: Float, y: Float) = Offset(ox + x * unit, oy + y * unit)
        fun s(w: Float, h: Float) = Size(w * unit, h * unit)

        // ground shadow
        drawOval(
            color = Color(0xFF2C4A16).copy(alpha = 0.18f),
            topLeft = p(58f, 214f),
            size = s(104f, 15f)
        )

        withTransform({ translate(0f, bob * unit) }) {
            // feet
            drawOval(Color(0xFF3D6319), p(71f, 200f), s(32f, 19f))
            drawOval(Color(0xFF2A4513), p(71f, 200f), s(32f, 19f), style = Stroke(2f * unit))
            drawOval(Color(0xFF3D6319), p(117f, 200f), s(32f, 19f))
            drawOval(Color(0xFF2A4513), p(117f, 200f), s(32f, 19f), style = Stroke(2f * unit))

            val body = Path().apply {
                moveTo(p(110f, 30f).x, p(110f, 30f).y)
                cubicTo(p(146f, 30f).x, p(146f, 30f).y, p(174f, 56f).x, p(174f, 56f).y, p(176f, 96f).x, p(176f, 96f).y)
                cubicTo(p(178f, 134f).x, p(178f, 134f).y, p(168f, 174f).x, p(168f, 174f).y, p(142f, 196f).x, p(142f, 196f).y)
                cubicTo(p(128f, 208f).x, p(128f, 208f).y, p(92f, 208f).x, p(92f, 208f).y, p(78f, 196f).x, p(78f, 196f).y)
                cubicTo(p(52f, 174f).x, p(52f, 174f).y, p(42f, 134f).x, p(42f, 134f).y, p(44f, 96f).x, p(44f, 96f).y)
                cubicTo(p(46f, 56f).x, p(46f, 56f).y, p(74f, 30f).x, p(74f, 30f).y, p(110f, 30f).x, p(110f, 30f).y)
                close()
            }
            drawPath(
                path = body,
                brush = Brush.verticalGradient(
                    colors = listOf(GreenBright, Color(0xFF63962B), Color(0xFF47711C)),
                    startY = p(0f, 30f).y,
                    endY = p(0f, 208f).y
                )
            )
            drawPath(body, LeafDeep, style = Stroke(2.8f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round))

            val flesh = Path().apply {
                moveTo(p(110f, 40f).x, p(110f, 40f).y)
                cubicTo(p(141f, 40f).x, p(141f, 40f).y, p(165f, 62f).x, p(165f, 62f).y, p(167f, 97f).x, p(167f, 97f).y)
                cubicTo(p(169f, 131f).x, p(169f, 131f).y, p(160f, 166f).x, p(160f, 166f).y, p(137f, 187f).x, p(137f, 187f).y)
                cubicTo(p(125f, 198f).x, p(125f, 198f).y, p(95f, 198f).x, p(95f, 198f).y, p(83f, 187f).x, p(83f, 187f).y)
                cubicTo(p(60f, 166f).x, p(60f, 166f).y, p(51f, 131f).x, p(51f, 131f).y, p(53f, 97f).x, p(53f, 97f).y)
                cubicTo(p(55f, 62f).x, p(55f, 62f).y, p(79f, 40f).x, p(79f, 40f).y, p(110f, 40f).x, p(110f, 40f).y)
                close()
            }
            drawPath(
                path = flesh,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFAF6D6), Color(0xFFF1E9B7), Color(0xFFE6DB9C)),
                    startY = p(0f, 40f).y,
                    endY = p(0f, 198f).y
                )
            )

            // pit
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFB06B36), Color(0xFF7F421F), Color(0xFF54250F)),
                    center = p(98f, 146f),
                    radius = 42f * unit
                ),
                topLeft = p(77f, 124f),
                size = s(66f, 70f)
            )
            withTransform({ rotate(-22f, p(99f, 146f)) }) {
                drawOval(
                    color = Color.White.copy(alpha = 0.16f),
                    topLeft = p(90f, 134f),
                    size = s(16f, 25f)
                )
            }

            // arms
            drawOval(Color(0xFF5B8A25), p(38f, 143f), s(18f, 36f))
            drawOval(LeafDeep, p(38f, 143f), s(18f, 36f), style = Stroke(2.2f * unit))
            drawOval(Color(0xFF5B8A25), p(164f, 143f), s(18f, 36f))
            drawOval(LeafDeep, p(164f, 143f), s(18f, 36f), style = Stroke(2.2f * unit))

            drawFace(
                mood = mood,
                blink = blink,
                p = { x, y -> p(x, y) },
                s = { w, h -> s(w, h) },
                unit = unit
            )

            // leaf
            val leaf = Path().apply {
                moveTo(p(112f, 31f).x, p(112f, 31f).y)
                cubicTo(p(115f, 15f).x, p(115f, 15f).y, p(128f, 8f).x, p(128f, 8f).y, p(142f, 8f).x, p(142f, 8f).y)
                cubicTo(p(140f, 23f).x, p(140f, 23f).y, p(127f, 30f).x, p(127f, 30f).y, p(112f, 31f).x, p(112f, 31f).y)
                close()
            }
            drawPath(leaf, Color(0xFF78AD34))
            drawPath(leaf, Color(0xFF41661C), style = Stroke(2.2f * unit, join = StrokeJoin.Round))
            drawLine(
                color = Color(0xFF4C7A20),
                start = p(118f, 29f),
                end = p(133f, 14f),
                strokeWidth = 1.8f * unit,
                cap = StrokeCap.Round
            )

            // headphones
            val band = Path().apply {
                moveTo(p(56f, 104f).x, p(56f, 104f).y)
                cubicTo(p(54f, 58f).x, p(54f, 58f).y, p(78f, 27f).x, p(78f, 27f).y, p(110f, 27f).x, p(110f, 27f).y)
                cubicTo(p(142f, 27f).x, p(142f, 27f).y, p(166f, 58f).x, p(166f, 58f).y, p(164f, 104f).x, p(164f, 104f).y)
            }
            drawPath(band, headphones.band, style = Stroke(13f * unit, cap = StrokeCap.Round))
            drawPath(
                band,
                Color.White.copy(alpha = 0.28f),
                style = Stroke(3f * unit, cap = StrokeCap.Round)
            )
            drawHeadphoneCup(p(43f, 90f), s(23f, 43f), headphones, unit)
            drawHeadphoneCup(p(154f, 90f), s(23f, 43f), headphones, unit)

            if (mood == BuddyMood.HAPPY || mood == BuddyMood.EXCITED) {
                val alpha = 0.28f + sparkle * 0.35f
                drawPath(heartPath(p(50f, 76f), 7f * unit), Coral.copy(alpha = alpha))
                drawPath(heartPath(p(176f, 62f), 5.5f * unit), Coral.copy(alpha = alpha * 0.8f))
                drawPath(heartPath(p(164f, 94f), 4f * unit), Coral.copy(alpha = alpha * 0.6f))
            }
        }
    }
}

private fun DrawScope.drawHeadphoneCup(
    topLeft: Offset,
    size: Size,
    colors: HeadphoneColors,
    unit: Float
) {
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(colors.band, colors.cup),
            start = topLeft,
            end = Offset(topLeft.x + size.width, topLeft.y + size.height)
        ),
        topLeft = topLeft,
        size = size,
        cornerRadius = CornerRadius(11.5f * unit)
    )
    drawRoundRect(
        color = colors.cupDark,
        topLeft = topLeft,
        size = size,
        cornerRadius = CornerRadius(11.5f * unit),
        style = Stroke(2f * unit)
    )
    drawOval(
        color = Color.White.copy(alpha = 0.22f),
        topLeft = Offset(topLeft.x + size.width * 0.3f, topLeft.y + size.height * 0.2f),
        size = Size(size.width * 0.22f, size.height * 0.26f)
    )
}

private fun DrawScope.drawFace(
    mood: BuddyMood,
    blink: Boolean,
    p: (Float, Float) -> Offset,
    s: (Float, Float) -> Size,
    unit: Float
) {
    fun eyeClosed(cx: Float, cy: Float) {
        val path = Path().apply {
            moveTo(p(cx - 9f, cy).x, p(cx - 9f, cy).y)
            quadraticTo(p(cx, cy - 10f).x, p(cx, cy - 10f).y, p(cx + 9f, cy).x, p(cx + 9f, cy).y)
        }
        drawPath(path, Ink, style = Stroke(4.2f * unit, cap = StrokeCap.Round))
    }

    fun eyeOpen(cx: Float, cy: Float) {
        drawOval(Ink, p(cx - 4.4f, cy - 5.2f), s(8.8f, 10.4f))
        drawCircle(Color.White.copy(alpha = 0.85f), 1.8f * unit, p(cx - 2.7f, cy - 2.8f))
    }

    fun smile(width: Float = 20f, depth: Float = 10f) {
        val path = Path().apply {
            moveTo(p(110f - width / 2f, 112f).x, p(110f - width / 2f, 112f).y)
            quadraticTo(
                p(110f, 112f + depth).x, p(110f, 112f + depth).y,
                p(110f + width / 2f, 112f).x, p(110f + width / 2f, 112f).y
            )
        }
        drawPath(path, Color(0xFF4A2C18), style = Stroke(3.7f * unit, cap = StrokeCap.Round))
    }

    // blush
    drawOval(Color(0xFFEDA18F).copy(alpha = 0.44f), p(59f, 103f), s(19f, 10f))
    drawOval(Color(0xFFEDA18F).copy(alpha = 0.44f), p(142f, 103f), s(19f, 10f))

    when (mood) {
        BuddyMood.EXCITED -> {
            drawStarEye(p(86f, 96f), 10f * unit, unit)
            drawStarEye(p(134f, 96f), 10f * unit, unit)
            val mouth = Path().apply {
                moveTo(p(96f, 108f).x, p(96f, 108f).y)
                quadraticTo(p(110f, 126f).x, p(110f, 126f).y, p(124f, 108f).x, p(124f, 108f).y)
                close()
            }
            drawPath(mouth, Color(0xFF5A3118))
            drawOval(Color(0xFFF09A97), p(104f, 116f), s(12f, 7f))
        }

        BuddyMood.HAPPY -> {
            eyeClosed(86f, 96f)
            eyeClosed(134f, 96f)
            smile()
        }

        BuddyMood.CONTENT -> {
            if (blink) {
                eyeClosed(86f, 96f)
                eyeClosed(134f, 96f)
            } else {
                eyeOpen(86f, 96f)
                eyeOpen(134f, 96f)
            }
            smile(18f, 8f)
        }

        BuddyMood.WORRIED -> {
            drawLine(Ink, p(76f, 86f), p(94f, 81f), 3.2f * unit, StrokeCap.Round)
            drawLine(Ink, p(126f, 81f), p(144f, 86f), 3.2f * unit, StrokeCap.Round)
            if (blink) {
                eyeClosed(86f, 97f)
                eyeClosed(134f, 97f)
            } else {
                eyeOpen(86f, 97f)
                eyeOpen(134f, 97f)
            }
            drawOval(Ink, p(106f, 112f), s(8f, 10f))
            drawOval(Color(0xFF93C9E8), p(151f, 82f), s(6f, 9f))
        }

        BuddyMood.SAD -> {
            drawLine(Ink, p(76f, 89f), p(94f, 84f), 3.2f * unit, StrokeCap.Round)
            drawLine(Ink, p(126f, 84f), p(144f, 89f), 3.2f * unit, StrokeCap.Round)
            eyeOpen(86f, 97f)
            eyeOpen(134f, 97f)
            val mouth = Path().apply {
                moveTo(p(99f, 120f).x, p(99f, 120f).y)
                quadraticTo(p(110f, 112f).x, p(110f, 112f).y, p(121f, 120f).x, p(121f, 120f).y)
            }
            drawPath(mouth, Color(0xFF4A2C18), style = Stroke(3.4f * unit, cap = StrokeCap.Round))
            drawOval(Color(0xFF93C9E8).copy(alpha = 0.9f), p(145f, 104f), s(6f, 11f))
        }
    }
}

private fun DrawScope.drawStarEye(center: Offset, radius: Float, unit: Float) {
    val star = Path()
    for (i in 0 until 8) {
        val r = if (i % 2 == 0) radius else radius * 0.42f
        val angle = Math.toRadians((i * 45 - 90).toDouble())
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
    }
    star.close()
    drawPath(star, Color(0xFFF2C14E))
    drawPath(star, Color(0xFF8A5D12), style = Stroke(1.2f * unit))
}

private fun heartPath(center: Offset, r: Float): Path = Path().apply {
    moveTo(center.x, center.y + r * 0.8f)
    cubicTo(
        center.x - r * 1.55f, center.y - r * 0.35f,
        center.x - r * 0.65f, center.y - r * 1.45f,
        center.x, center.y - r * 0.5f
    )
    cubicTo(
        center.x + r * 0.65f, center.y - r * 1.45f,
        center.x + r * 1.55f, center.y - r * 0.35f,
        center.x, center.y + r * 0.8f
    )
    close()
}

@Preview(showBackground = true, backgroundColor = 0xFFFCF8EF, widthDp = 220, heightDp = 240)
@Composable
private fun BuddyPreview() {
    BiteBuddyTheme {
        BuddyAvatar(BuddyMood.HAPPY, Modifier.size(200.dp))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFCF8EF, widthDp = 220, heightDp = 240)
@Composable
private fun BuddySadPreview() {
    BiteBuddyTheme {
        BuddyAvatar(BuddyMood.SAD, Modifier.size(200.dp))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFCF8EF, widthDp = 220, heightDp = 240)
@Composable
private fun BuddyWorriedPreview() {
    BiteBuddyTheme {
        BuddyAvatar(BuddyMood.WORRIED, Modifier.size(200.dp))
    }
}
