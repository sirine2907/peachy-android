package com.sirine.peachy.presentation.day.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sirine.peachy.R
import com.sirine.peachy.core.designsystem.BentoTile
import com.sirine.peachy.core.designsystem.PeachyTheme
import com.sirine.peachy.core.util.formatKcal
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** Shown once a day, the first time the kcal target is reached. */
@Composable
fun CelebrationDialog(kcal: Int, onDismiss: () -> Unit) {
    val colors = PeachyTheme.colors
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            FallingConfetti(modifier = Modifier.fillMaxSize())

            // Start hidden, then pop in with a bouncy spring.
            var visible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) { visible = true }
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
            ) {
                BentoTile(
                    color = colors.tilePeach,
                    modifier = Modifier
                        .padding(28.dp)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(24.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_peach),
                        contentDescription = null,
                        modifier = Modifier
                            .size(76.dp)
                            .align(Alignment.CenterHorizontally),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "You did it!",
                        style = MaterialTheme.typography.displaySmall,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    )
                    Text(
                        text = "${kcal.formatKcal()} kcal today. Target reached, your body says thank you.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.inkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = 6.dp),
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.ink, contentColor = colors.page),
                    ) {
                        Text("Yay! 🍑")
                    }
                }
            }
        }
    }
}

private class Confetto(
    val x: Float,
    val startY: Float,
    val speed: Float,
    val sizeDp: Float,
    val spin: Float,
    val isRound: Boolean,
    val color: Color,
)

/**
 * Little pastel pieces falling forever. `withFrameMillis` waits for the next frame
 * (Flutter's Ticker does the same job), and the Canvas redraws from the elapsed time.
 */
@Composable
private fun FallingConfetti(modifier: Modifier = Modifier) {
    val colors = PeachyTheme.colors
    val confetti = remember {
        val palette = listOf(colors.accent, colors.tilePink, colors.tileButter, colors.tileMint, colors.tileLilac, colors.tilePeach)
        List(70) {
            Confetto(
                x = Random.nextFloat(),
                startY = Random.nextFloat(),
                speed = 0.12f + Random.nextFloat() * 0.18f,
                sizeDp = 7f + Random.nextFloat() * 8f,
                spin = Random.nextFloat() * 360f,
                isRound = Random.nextBoolean(),
                color = palette.random(),
            )
        }
    }
    var seconds by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameMillis { it }
        while (true) {
            withFrameMillis { frameTime -> seconds = (frameTime - start) / 1000f }
        }
    }

    Canvas(modifier = modifier) {
        confetti.forEach { piece ->
            val fallen = (piece.startY + seconds * piece.speed) % 1f
            val y = fallen * (size.height + 80f) - 40f
            val x = piece.x * size.width + sin(seconds * 2f * PI.toFloat() * 0.5f + piece.startY * 10f) * 14f
            val px = piece.sizeDp.dp.toPx()
            rotate(degrees = piece.spin + seconds * 120f, pivot = Offset(x, y)) {
                if (piece.isRound) {
                    drawCircle(color = piece.color, radius = px / 2, center = Offset(x, y))
                } else {
                    drawRoundRect(
                        color = piece.color,
                        topLeft = Offset(x - px / 2, y - px / 4),
                        size = Size(px, px / 2),
                        cornerRadius = CornerRadius(px / 4),
                    )
                }
            }
        }
    }
}
