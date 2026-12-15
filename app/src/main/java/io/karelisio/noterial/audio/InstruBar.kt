package io.karelisio.noterial.audio

import android.provider.Settings
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph

/** « Réduire les animations » (échelle d'animation à 0) : pas de pulsation ni d'effets décoratifs. */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember { Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
}

/** Lecteur compact de l'instru, sous l'éditeur ; se déplie pour la boucle, la boucle A-B et la vitesse. */
@Composable
fun InstruBar(audio: AudioViewModel, onReplace: () -> Unit, onRemove: () -> Unit, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Surface(
        modifier.fillMaxWidth().padding(horizontal = 12.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 3.dp,
    ) {
        Column(Modifier.animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()).padding(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BeatButton(audio, size = 48.dp)
                Column(Modifier.weight(1f).padding(start = 12.dp, end = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (audio.error) "Instru illisible" else audio.instruName,
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (audio.error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            "${formatDuration(audio.position)} / ${formatDuration(audio.duration)}",
                            Modifier.padding(start = 8.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    InstruTrack(audio)
                }
                IconButton({ expanded = !expanded }) {
                    Icon(if (expanded) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess, if (expanded) "Replier le lecteur" else "Plus de réglages")
                }
            }
            if (expanded) {
                Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    ToggleButton(audio.repeat, { audio.toggleRepeat() }) {
                        Icon(Icons.Rounded.Repeat, null, Modifier.size(18.dp))
                        Text("Boucle", Modifier.padding(start = 6.dp))
                    }
                    val loop = audio.loop
                    FilledTonalButton({ audio.nextLoopStep() }, enabled = audio.ready) {
                        Icon(if (loop.active) Icons.Rounded.Close else Icons.Rounded.SwapHoriz, null, Modifier.size(18.dp))
                        Text(
                            when {
                                loop.a == null -> "Poser A"
                                loop.b == null -> "Poser B"
                                else -> "Effacer A-B"
                            },
                            Modifier.padding(start = 6.dp),
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    InstruMenu(onReplace, onRemove)
                }
                Row(Modifier.padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Speed, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(
                        audio.speed,
                        audio::changeSpeed,
                        Modifier.weight(1f).padding(horizontal = 12.dp).semantics { contentDescription = "Vitesse de l'instru" },
                        valueRange = MIN_SPEED..MAX_SPEED,
                        steps = 19, // crans de 0,05
                    )
                    TextButton({ audio.changeSpeed(1f) }, Modifier.width(76.dp), enabled = audio.speed != 1f) { Text(formatSpeed(audio.speed)) }
                }
            }
        }
    }
}

@Composable
private fun InstruMenu(onReplace: () -> Unit, onRemove: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton({ open = true }) { Icon(Icons.Rounded.MoreVert, "Options de l'instru") }
        DropdownMenu(open, { open = false }) {
            DropdownMenuItem({ Text("Remplacer l'instru") }, { open = false; onReplace() })
            DropdownMenuItem({ Text("Retirer l'instru") }, { open = false; onRemove() })
        }
    }
}

/** Barre de progression de l'instru, avec la boucle A-B ; toucher ou glisser pour se déplacer. */
@Composable
private fun InstruTrack(audio: AudioViewModel) {
    val duration = audio.duration.coerceAtLeast(1)
    val active = MaterialTheme.colorScheme.primary
    val inactive = MaterialTheme.colorScheme.surfaceVariant
    val range = MaterialTheme.colorScheme.tertiary
    fun seek(x: Float, width: Int) = audio.seekTo((x / width).coerceIn(0f, 1f).times(duration).toLong())
    Canvas(
        Modifier.fillMaxWidth().height(24.dp)
            .pointerInput(duration) { detectTapGestures { seek(it.x, size.width) } }
            .pointerInput(duration) { detectHorizontalDragGestures { change, _ -> seek(change.position.x, size.width) } }
            .semantics {
                contentDescription = "Position dans l'instru"
                progressBarRangeInfo = ProgressBarRangeInfo(audio.position.toFloat(), 0f..duration.toFloat())
                setProgress { audio.seekTo(it.toLong()); true }
            },
    ) {
        val y = size.height / 2
        val h = 4.dp.toPx()
        val x = size.width * (audio.position.toFloat() / duration).coerceIn(0f, 1f)
        drawLine(inactive, Offset(0f, y), Offset(size.width, y), h, StrokeCap.Round)
        drawLine(active, Offset(0f, y), Offset(x, y), h, StrokeCap.Round)
        // Boucle A-B : plage teintée, repères A et B.
        val loop = audio.loop
        loop.a?.let { a ->
            val ax = size.width * a / duration
            val bx = loop.b?.let { size.width * it / duration }
            if (bx != null) drawRoundRect(range.copy(alpha = 0.3f), Offset(ax, y - 8.dp.toPx()), Size(bx - ax, 16.dp.toPx()), CornerRadius(4.dp.toPx()))
            listOfNotNull(ax, bx).forEach { mx -> drawLine(range, Offset(mx, y - 9.dp.toPx()), Offset(mx, y + 9.dp.toPx()), 2.dp.toPx(), StrokeCap.Round) }
        }
        drawCircle(active, 6.dp.toPx(), Offset(x, y))
    }
}

/**
 * « Le beat » : bouton lecture/pause qui change de forme (cercle au chargement, cookie à l'arrêt,
 * éclat pendant la lecture) et pulse au volume de l'instru.
 */
@Composable
fun BeatButton(audio: AudioViewModel, modifier: Modifier = Modifier, size: Dp = 56.dp) {
    val reduced = rememberReducedMotion()
    val target = when {
        !audio.ready || audio.error -> MaterialShapes.Circle
        audio.playing -> MaterialShapes.SoftBurst
        else -> MaterialShapes.Cookie9Sided
    }
    var from by remember { mutableStateOf(target) }
    var to by remember { mutableStateOf(target) }
    val progress = remember { Animatable(1f) }
    val spec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    LaunchedEffect(target) {
        if (target === to) return@LaunchedEffect
        from = to
        to = target
        if (reduced) progress.snapTo(1f) else {
            progress.snapTo(0f)
            progress.animateTo(1f, spec)
        }
    }
    val morph = remember(from, to) { Morph(from, to) }

    // Pulsation : volume rapporté au pic récent (une instru calme bat aussi), montée franche, retombée douce.
    var pulse by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(audio.playing, reduced) {
        pulse = 0f
        if (!audio.playing || reduced) return@LaunchedEffect
        var peak = 0.05f
        while (true) {
            withFrameMillis {}
            val level = audio.meter.level()
            peak = maxOf(level, peak * 0.995f, 0.05f)
            val t = (level / peak).let { it * it }
            pulse = if (t > pulse) t else pulse * 0.85f + t * 0.15f
        }
    }

    val container = if (audio.error) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primary
    val content = if (audio.error) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimary
    Box(
        modifier
            .size(size)
            .graphicsLayer {
                val s = 1f + 0.16f * pulse
                scaleX = s
                scaleY = s
                shape = MorphShape(morph, progress.value)
                clip = true
            }
            .background(container)
            .clickable(onClickLabel = if (audio.playing) "Mettre l'instru en pause" else "Lancer l'instru") { audio.togglePlay() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(if (audio.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, if (audio.playing) "Pause" else "Lecture", tint = content)
    }
}

/** Forme intermédiaire d'un [Morph] (formes Material normalisées sur 0..1). */
private class MorphShape(private val morph: Morph, private val progress: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = morph.toPath(progress)
        path.transform(Matrix().apply { scale(size.width, size.height) })
        return Outline.Generic(path)
    }
}
