package io.karelisio.noterial.ui

import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.ErrorOutline
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import io.karelisio.noterial.audio.MorphShape
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** « Réduire les animations » (échelle d'animation à 0) : pas de pulsation ni d'effets décoratifs. */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember { Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
}

/** Onde aplatie des indicateurs ondulés quand les animations sont réduites. */
val Flat: (Float) -> Float = { 0f }

val LocalSharedScope = staticCompositionLocalOf<SharedTransitionScope?> { null }
val LocalNavScope = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

/** Transformation de conteneur (carte → éditeur) partagée sous [key] ; neutre hors navigation. */
@Composable
fun Modifier.sharedContainer(key: String, shape: Shape = RectangleShape): Modifier {
    val shared = LocalSharedScope.current ?: return this
    val nav = LocalNavScope.current ?: return this
    return with(shared) {
        this@sharedContainer.sharedBounds(
            rememberSharedContentState(key),
            nav,
            resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
            clipInOverlayDuringTransition = OverlayClip(shape),
        )
    }
}

/**
 * Entrée en cascade : l'élément monte et apparaît en ressort, décalé selon son rang [index].
 * Neutre si [index] < 0 (élément arrivé après coup) ou si les animations sont réduites.
 */
@Composable
fun Modifier.cascade(index: Int): Modifier {
    val reduced = rememberReducedMotion()
    val shown = remember { Animatable(if (index < 0 || reduced) 1f else 0f) }
    val spring = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    LaunchedEffect(Unit) {
        if (shown.value == 1f) return@LaunchedEffect
        delay(40L * index.coerceAtMost(8))
        shown.animateTo(1f, spring)
    }
    return graphicsLayer {
        val v = shown.value
        alpha = v.coerceIn(0f, 1f)
        translationY = (1f - v) * 28.dp.toPx()
        scaleX = 0.94f + 0.06f * v
        scaleY = scaleX
    }
}

enum class SaveStatus { SAVED, PENDING, SYNCING, SENT, ERROR, UNSAVED }

/** Indicateur discret d'état de sauvegarde . */
@Composable
fun SaveStatusChip(status: SaveStatus, modifier: Modifier = Modifier) {
    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        status,
        modifier.padding(horizontal = 8.dp),
        transitionSpec = { fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()) },
        label = "saveStatus",
    ) { s ->
        val (icon, label) = when (s) {
            SaveStatus.SAVED -> Icons.Rounded.Check to "Enregistré"
            SaveStatus.PENDING -> Icons.Rounded.CloudUpload to "En attente"
            SaveStatus.SYNCING -> Icons.Rounded.CloudSync to "Synchro…"
            SaveStatus.SENT -> Icons.Rounded.CloudDone to "Sauvegardé"
            SaveStatus.ERROR -> Icons.Rounded.CloudOff to "Erreur de sauvegarde"
            SaveStatus.UNSAVED -> Icons.Rounded.ErrorOutline to "Non enregistré : téléphone plein"
        }
        val color = if (s == SaveStatus.ERROR || s == SaveStatus.UNSAVED) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
        Row(Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(16.dp), tint = color)
            Text(label, Modifier.padding(start = 4.dp), color = color, style = MaterialTheme.typography.labelMedium)
        }
    }
}

/**
 * État vide illustré : forme Material qui tourne et morphe autour de [icon], petites formes qui flottent,
 * bulle-onde de l'icône de l'appli. Statique quand les animations sont réduites.
 */
@Composable
fun EmptyState(icon: ImageVector, title: String, body: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        EmptyIllustration(icon)
        Text(title, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        if (action != null) Box(Modifier.padding(top = 8.dp)) { action() }
    }
}

private const val TAU = 2 * PI.toFloat()
private val WaveBars = floatArrayOf(0.3f, 0.66f, 0.44f, 0.76f, 0.24f) // lignes de la bulle de l'icône

@Composable
private fun EmptyIllustration(icon: ImageVector) {
    val reduced = rememberReducedMotion()
    // Une boucle de 12 s : toutes les oscillations en font un nombre entier de tours (pas de saut au rebouclage).
    val clock = if (reduced) remember { mutableFloatStateOf(0f) }
    else rememberInfiniteTransition(label = "vide").animateFloat(0f, 1f, infiniteRepeatable(tween(12_000, easing = LinearEasing)), label = "horloge")
    val morph = remember { Morph(MaterialShapes.Cookie9Sided, MaterialShapes.Sunny) }
    val clover = MaterialShapes.Clover4Leaf.toShape()
    val scheme = MaterialTheme.colorScheme
    fun wave(turns: Int, phase: Float = 0f) = sin(TAU * (clock.value * turns + phase))

    Box(Modifier.size(width = 208.dp, height = 168.dp).clearAndSetSemantics {}) {
        Box(
            Modifier.align(Alignment.Center).size(128.dp).graphicsLayer {
                rotationZ = clock.value * 360f
                shape = MorphShape(morph, (1 - cos(TAU * clock.value * 3)) / 2)
                clip = true
            }.background(scheme.primaryContainer),
        )
        Icon(
            icon,
            null,
            Modifier.align(Alignment.Center).size(52.dp).graphicsLayer { translationY = wave(4) * 3.dp.toPx() },
            tint = scheme.onPrimaryContainer,
        )
        Box(
            Modifier.align(Alignment.TopEnd).padding(top = 12.dp, end = 18.dp).size(30.dp).graphicsLayer {
                translationY = wave(2, 0.25f) * 6.dp.toPx()
                rotationZ = -clock.value * 360f
            }.background(scheme.tertiaryContainer, clover),
        )
        Box(
            Modifier.align(Alignment.BottomStart).padding(start = 36.dp, bottom = 18.dp).size(14.dp)
                .graphicsLayer { translationY = wave(3, 0.5f) * 5.dp.toPx() }
                .background(scheme.secondary, CircleShape),
        )
        // Bulle-onde : la bulle de l'icône dont les lignes respirent comme un son.
        Canvas(
            Modifier.align(Alignment.TopStart).padding(start = 6.dp, top = 10.dp).size(50.dp, 44.dp)
                .graphicsLayer { translationY = wave(2) * 5.dp.toPx() },
        ) {
            val body = size.height * 0.8f
            drawRoundRect(scheme.secondaryContainer, size = Size(size.width, body), cornerRadius = CornerRadius(body * 0.35f))
            drawPath(
                Path().apply {
                    moveTo(size.width * 0.2f, body - 1)
                    lineTo(size.width * 0.14f, size.height)
                    lineTo(size.width * 0.42f, body - 1)
                    close()
                },
                scheme.secondaryContainer,
            )
            WaveBars.forEachIndexed { i, base ->
                val half = size.width * 0.4f * base * (0.75f + 0.25f * wave(6, i / 5f))
                val y = body * (0.2f + i * 0.15f)
                drawLine(scheme.onSecondaryContainer, Offset(size.width / 2 - half, y), Offset(size.width / 2 + half, y), body * 0.07f, StrokeCap.Round)
            }
        }
    }
}
