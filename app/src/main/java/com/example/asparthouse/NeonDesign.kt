
package com.example.asparthouse

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

val NeonPurple = Color(0xFF9B5CFF)
val NeonBlue = Color(0xFF45C8FF)
val NeonPink = Color(0xFFDA55FF)
val DarkBackground = Color(0xFF090817)

@Composable
fun NeonBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "neonBackground")

    val animation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 9000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowMovement"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF090817),
                        Color(0xFF17102F),
                        Color(0xFF0B1028),
                        Color(0xFF090817)
                    ),
                    start = Offset(
                        x = animation * 900f,
                        y = 0f
                    ),
                    end = Offset(
                        x = 900f,
                        y = 1600f
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Большое фиолетовое свечение
            drawCircle(
                color = NeonPurple.copy(alpha = 0.13f),
                radius = w * 0.48f,
                center = Offset(
                    x = w * (0.12f + animation * 0.18f),
                    y = h * 0.18f
                )
            )

            // Голубое свечение
            drawCircle(
                color = NeonBlue.copy(alpha = 0.10f),
                radius = w * 0.38f,
                center = Offset(
                    x = w * (0.85f - animation * 0.16f),
                    y = h * 0.55f
                )
            )

            // Розовое свечение
            drawCircle(
                color = NeonPink.copy(alpha = 0.08f),
                radius = w * 0.32f,
                center = Offset(
                    x = w * 0.75f,
                    y = h * 0.92f
                )
            )

            // Декоративное неоновое кольцо
            drawCircle(
                color = NeonPurple.copy(alpha = 0.22f),
                radius = w * 0.20f,
                center = Offset(w * 0.92f, h * 0.23f),
                style = Stroke(width = 2.dp.toPx())
            )

            // Второе кольцо
            drawCircle(
                color = NeonBlue.copy(alpha = 0.16f),
                radius = w * 0.12f,
                center = Offset(w * 0.08f, h * 0.72f),
                style = Stroke(width = 1.5.dp.toPx())
            )
        }

        content()
    }
}

@Composable
fun NeonCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                BorderStroke(
                    1.dp,
                    Brush.linearGradient(
                        colors = listOf(
                            NeonPurple.copy(alpha = 0.65f),
                            NeonBlue.copy(alpha = 0.30f),
                            Color.White.copy(alpha = 0.08f)
                        )
                    )
                ),
                RoundedCornerShape(22.dp)
            ),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF171329).copy(alpha = 0.88f)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}
