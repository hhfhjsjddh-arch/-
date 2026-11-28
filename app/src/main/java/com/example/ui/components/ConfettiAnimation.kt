package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandPurpleDark
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.OnGoldContainer
import com.example.ui.theme.SuccessGreen
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class ConfettiShape {
    RIBBON,
    CIRCLE,
    DIAMOND,
    STAR
}

private data class ConfettiPiece(
    val startXFraction: Float,
    val startYFraction: Float,
    val velocityX: Float,
    val velocityY: Float,
    val sizeDp: Float,
    val color: Color,
    val rotationSpeed: Float,
    val flutterAmplitude: Float,
    val flutterFrequency: Float,
    val spinPhase: Float,
    val shape: ConfettiShape
)

@Stable
class ConfettiController {
    var triggerKey by mutableIntStateOf(0)
        private set

    var message by mutableStateOf<String?>(null)
        private set

    fun celebrate(celebrationMessage: String? = null) {
        message = celebrationMessage
        triggerKey += 1
    }
}

@Composable
fun rememberConfettiController(): ConfettiController {
    return remember { ConfettiController() }
}

/**
 * Reusable Compose Animation function that plays a multi-cannon confetti burst
 * with optional celebratory badge whenever [triggerKey] increments.
 */
@Composable
fun ConfettiAnimation(
    triggerKey: Int,
    celebrationMessage: String? = null,
    durationMillis: Int = 2000,
    particleCount: Int = 85,
    onAnimationEnd: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (triggerKey <= 0) return

    val progress = remember(triggerKey) { Animatable(0f) }
    var showBanner by remember(triggerKey) { mutableStateOf(!celebrationMessage.isNullOrBlank()) }

    val particles = remember(triggerKey, particleCount) {
        val palette = listOf(
            BrandPurple,
            BrandPink,
            GoldBright,
            SuccessGreen,
            BrandBlue,
            BrandCyan,
            BrandOrange,
            ErrorRose
        )
        val shapes = ConfettiShape.entries
        val rng = Random(triggerKey * 1009 + 37)

        List(particleCount) { index ->
            when (index % 3) {
                // Left cannon arc
                0 -> {
                    val angle = (-0.35f - rng.nextFloat() * 0.75f)
                    val speed = 420f + rng.nextFloat() * 480f
                    ConfettiPiece(
                        startXFraction = 0.08f + rng.nextFloat() * 0.1f,
                        startYFraction = 0.42f + rng.nextFloat() * 0.12f,
                        velocityX = cos(angle) * speed,
                        velocityY = sin(angle) * speed - 180f,
                        sizeDp = 7f + rng.nextFloat() * 8f,
                        color = palette[rng.nextInt(palette.size)],
                        rotationSpeed = (rng.nextFloat() - 0.5f) * 720f,
                        flutterAmplitude = 18f + rng.nextFloat() * 28f,
                        flutterFrequency = 5f + rng.nextFloat() * 6f,
                        spinPhase = rng.nextFloat() * 6.28f,
                        shape = shapes[rng.nextInt(shapes.size)]
                    )
                }
                // Right cannon arc
                1 -> {
                    val angle = (PI.toFloat() + 0.35f + rng.nextFloat() * 0.75f)
                    val speed = 420f + rng.nextFloat() * 480f
                    ConfettiPiece(
                        startXFraction = 0.82f + rng.nextFloat() * 0.1f,
                        startYFraction = 0.42f + rng.nextFloat() * 0.12f,
                        velocityX = cos(angle) * speed,
                        velocityY = sin(angle) * speed - 180f,
                        sizeDp = 7f + rng.nextFloat() * 8f,
                        color = palette[rng.nextInt(palette.size)],
                        rotationSpeed = (rng.nextFloat() - 0.5f) * 720f,
                        flutterAmplitude = 18f + rng.nextFloat() * 28f,
                        flutterFrequency = 5f + rng.nextFloat() * 6f,
                        spinPhase = rng.nextFloat() * 6.28f,
                        shape = shapes[rng.nextInt(shapes.size)]
                    )
                }
                // Top-center fountain burst
                else -> {
                    val angle = rng.nextFloat() * 2f * PI.toFloat()
                    val speed = 180f + rng.nextFloat() * 440f
                    ConfettiPiece(
                        startXFraction = 0.3f + rng.nextFloat() * 0.4f,
                        startYFraction = 0.22f + rng.nextFloat() * 0.14f,
                        velocityX = cos(angle) * speed,
                        velocityY = sin(angle) * speed - 260f,
                        sizeDp = 7f + rng.nextFloat() * 8.5f,
                        color = palette[rng.nextInt(palette.size)],
                        rotationSpeed = (rng.nextFloat() - 0.5f) * 660f,
                        flutterAmplitude = 14f + rng.nextFloat() * 24f,
                        flutterFrequency = 4f + rng.nextFloat() * 6f,
                        spinPhase = rng.nextFloat() * 6.28f,
                        shape = shapes[rng.nextInt(shapes.size)]
                    )
                }
            }
        }
    }

    LaunchedEffect(triggerKey) {
        showBanner = !celebrationMessage.isNullOrBlank()
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing)
        )
        showBanner = false
        onAnimationEnd()
    }

    val t = progress.value
    Box(modifier = modifier.fillMaxSize()) {
        if (t < 1f) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("confetti_animation_canvas")
            ) {
                val gravity = 1050f
                val alpha = if (t < 0.72f) 1f else ((1f - t) / 0.28f).coerceIn(0f, 1f)

                particles.forEach { piece ->
                    val flutterOffset = sin(t * piece.flutterFrequency + piece.spinPhase) * piece.flutterAmplitude
                    val x = size.width * piece.startXFraction + piece.velocityX * t + flutterOffset
                    val y = size.height * piece.startYFraction + piece.velocityY * t + 0.5f * gravity * t * t

                    if (x in -60f..(size.width + 60f) && y in -60f..(size.height + 60f)) {
                        val baseSize = piece.sizeDp.dp.toPx()
                        val flipScale = (0.35f + 0.65f * abs(cos(t * 9f + piece.spinPhase)))
                        val color = piece.color.copy(alpha = alpha)
                        val angle = piece.rotationSpeed * t

                        rotate(degrees = angle, pivot = Offset(x, y)) {
                            drawConfettiShape(
                                shape = piece.shape,
                                center = Offset(x, y),
                                sizePx = baseSize,
                                flipScale = flipScale,
                                color = color
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showBanner && !celebrationMessage.isNullOrBlank(),
            enter = fadeIn(tween(220)) +
                scaleIn(
                    initialScale = 0.84f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                ) +
                slideInVertically(tween(260)) { -it / 2 },
            exit = fadeOut(tween(260)) + slideOutVertically(tween(260)) { -it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp, start = 20.dp, end = 20.dp)
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.97f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, GoldBright),
                shadowElevation = 10.dp,
                modifier = Modifier.testTag("confetti_celebration_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(GoldAccent, GoldBright))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = celebrationMessage.orEmpty(),
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = BrandPurpleDark,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Surface(
                        color = GoldContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "🎉",
                            color = OnGoldContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawConfettiShape(
    shape: ConfettiShape,
    center: Offset,
    sizePx: Float,
    flipScale: Float,
    color: Color
) {
    when (shape) {
        ConfettiShape.CIRCLE -> {
            drawCircle(
                color = color,
                radius = sizePx * 0.45f,
                center = center
            )
        }
        ConfettiShape.RIBBON -> {
            val h = (sizePx * 0.65f * flipScale).coerceAtLeast(2f)
            drawRect(
                color = color,
                topLeft = Offset(center.x - sizePx * 0.55f, center.y - h * 0.5f),
                size = Size(sizePx * 1.1f, h)
            )
        }
        ConfettiShape.DIAMOND -> {
            val halfW = sizePx * 0.5f
            val halfH = (sizePx * 0.55f * flipScale).coerceAtLeast(2f)
            val path = Path().apply {
                moveTo(center.x, center.y - halfH)
                lineTo(center.x + halfW, center.y)
                lineTo(center.x, center.y + halfH)
                lineTo(center.x - halfW, center.y)
                close()
            }
            drawPath(path = path, color = color)
        }
        ConfettiShape.STAR -> {
            val outer = sizePx * 0.6f
            val inner = outer * 0.36f
            val path = Path().apply {
                moveTo(center.x, center.y - outer)
                lineTo(center.x + inner, center.y - inner)
                lineTo(center.x + outer, center.y)
                lineTo(center.x + inner, center.y + inner)
                lineTo(center.x, center.y + outer)
                lineTo(center.x - inner, center.y + inner)
                lineTo(center.x - outer, center.y)
                lineTo(center.x - inner, center.y - inner)
                close()
            }
            drawPath(path = path, color = color)
        }
    }
}
