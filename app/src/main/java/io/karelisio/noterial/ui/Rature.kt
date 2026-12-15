package io.karelisio.noterial.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import io.karelisio.noterial.audio.rememberReducedMotion
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** Durée totale d'une rature (trait puis repli), pour qui attend la fin sans rappel. */
const val RATURE_MS = 800L
private const val STEPS = 28

/**
 * « La rature » : quand [active] passe à vrai, un trait de stylo manuscrit barre l'élément de gauche à droite,
 * puis l'élément se replie (hauteur, échelle, fondu) ; [onDone] fait alors la vraie suppression.
 * Animations réduites : [onDone] tout de suite.
 */
@Composable
fun Modifier.rature(active: Boolean, onDone: () -> Unit = {}): Modifier {
    val reduced = rememberReducedMotion()
    val done by rememberUpdatedState(onDone)
    val stroke = remember { Animatable(0f) }
    val fold = remember { Animatable(1f) }
    val spring = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val ink = MaterialTheme.colorScheme.error
    // Tremblé de la main : petits écarts fixes pour cet élément.
    val jitter = remember { Random.nextInt().let { seed -> FloatArray(STEPS + 1) { Random(seed + it).nextFloat() - 0.5f } } }
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        if (!reduced) {
            stroke.animateTo(1f, tween(300, easing = FastOutSlowInEasing))
            delay(90)
            fold.animateTo(0f, spring)
        }
        done()
    }
    return this
        .layout { measurable, constraints ->
            val p = measurable.measure(constraints)
            val h = (p.height * fold.value.coerceIn(0f, 1f)).roundToInt()
            layout(p.width, h) { p.place(0, (h - p.height) / 2) }
        }
        .graphicsLayer {
            val f = fold.value.coerceIn(0f, 1f)
            alpha = f
            scaleX = 0.85f + 0.15f * f
            scaleY = scaleX
        }
        .drawWithContent {
            drawContent()
            val progress = stroke.value
            if (progress <= 0f) return@drawWithContent
            // Trait légèrement montant, ondulé, avec le tremblé ; tracé jusqu'à [progress].
            val left = size.width * 0.06f
            val span = size.width * 0.88f
            val mid = size.height / 2
            val rise = minOf(size.height * 0.12f, 14.dp.toPx())
            val amp = 2.dp.toPx()
            val path = Path()
            val last = (STEPS * progress).roundToInt().coerceAtLeast(1)
            for (i in 0..last) {
                val t = i / STEPS.toFloat()
                val x = left + span * t
                val y = mid + rise * (0.5f - t) + sin(t * PI.toFloat() * 3) * amp + jitter[i] * amp
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, ink, style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
}
