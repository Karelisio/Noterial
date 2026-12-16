package io.karelisio.noterial.audio

import android.os.SystemClock
import android.view.View
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import io.karelisio.noterial.ui.click
import io.karelisio.noterial.ui.confirm
import io.karelisio.noterial.ui.reject
import io.karelisio.noterial.ui.tick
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
import androidx.compose.material.icons.rounded.MonitorHeart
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
import androidx.compose.runtime.mutableIntStateOf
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
import io.karelisio.noterial.ui.rememberReducedMotion

/**
 * Lecteur compact de l'instru (fichier ou YouTube), sous l'éditeur ; se déplie pour la boucle, la boucle A-B, la vitesse et le tempo tapé.
 * [onOpen] : ouvrir la vidéo YouTube ailleurs, libellé [openLabel].
 */
@Composable
fun InstruBar(
    audio: AudioViewModel,
    bpm: Int?,
    onBpm: (Int) -> Unit,
    onReplace: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    onOpen: (() -> Unit)? = null,
    openLabel: String = "",
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val view = LocalView.current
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
                    ToggleButton(audio.repeat, { view.click(); audio.toggleRepeat() }) {
                        Icon(Icons.Rounded.Repeat, null, Modifier.size(18.dp))
                        Text("Boucle", Modifier.padding(start = 6.dp))
                    }
                    val loop = audio.loop
                    FilledTonalButton({ loopStep(audio, view) }, enabled = audio.ready) {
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
                    InstruMenu(onReplace, onRemove, onOpen, openLabel)
                }
                if (!audio.loop.active) Text(
                    "Appui long sur la barre : poser A puis B",
                    Modifier.padding(start = 12.dp, top = 4.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(Modifier.padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Speed, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(
                        audio.speed,
                        { if (snapSpeed(it) != audio.speed) view.tick(); audio.changeSpeed(it) },
                        Modifier.weight(1f).padding(horizontal = 12.dp).semantics { contentDescription = "Vitesse de l'instru" },
                        valueRange = MIN_SPEED..MAX_SPEED,
                        steps = 19, // crans de 0,05
                    )
                    TextButton({ audio.changeSpeed(1f) }, Modifier.width(76.dp), enabled = audio.speed != 1f) { Text(formatSpeed(audio.speed)) }
                }
                TapTempo(bpm, onBpm)
            }
        }
    }
}

/** Tempo tapé : chaque appui rebondit ; le BPM (moyenne des derniers appuis) est gardé avec le texte. */
@Composable
private fun TapTempo(bpm: Int?, onBpm: (Int) -> Unit) {
    val view = LocalView.current
    val taps = remember { mutableListOf<Long>() }
    val bounce = remember { Animatable(1f) }
    val spec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val reduced = rememberReducedMotion()
    var hit by remember { mutableIntStateOf(0) }
    LaunchedEffect(hit) {
        if (hit == 0 || reduced) return@LaunchedEffect
        bounce.snapTo(0.9f)
        bounce.animateTo(1f, spec)
    }
    Row(Modifier.padding(start = 8.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.MonitorHeart, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            bpm?.let { "$it BPM" } ?: "Tempo",
            Modifier.weight(1f).padding(horizontal = 12.dp),
            style = MaterialTheme.typography.titleMedium,
        )
        FilledTonalButton(
            {
                view.tick()
                hit++
                val now = SystemClock.uptimeMillis()
                if (taps.isNotEmpty() && now - taps.last() > TAP_GAP_MS) taps.clear()
                taps += now
                tapTempo(taps)?.let(onBpm)
            },
            Modifier.graphicsLayer { scaleX = bounce.value; scaleY = bounce.value },
        ) { Text("Taper le tempo") }
    }
}

@Composable
internal fun InstruMenu(onReplace: () -> Unit, onRemove: () -> Unit, onOpen: (() -> Unit)? = null, openLabel: String = "") {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton({ open = true }) { Icon(Icons.Rounded.MoreVert, "Options de l'instru") }
        DropdownMenu(open, { open = false }) {
            if (onOpen != null) DropdownMenuItem({ Text(openLabel) }, { open = false; onOpen() })
            DropdownMenuItem({ Text("Remplacer l'instru") }, { open = false; onReplace() })
            DropdownMenuItem({ Text("Retirer l'instru") }, { open = false; onRemove() })
        }
    }
}

/** Pose l'étape suivante de la boucle A-B, avec son retour haptique (B trop près de A : refus). */
private fun loopStep(audio: AudioViewModel, view: View, ms: Long? = null) {
    val before = audio.loop
    if (ms == null) audio.nextLoopStep() else audio.nextLoopStep(ms)
    val after = audio.loop
    when {
        after == before -> view.reject()
        after.active -> view.confirm()
        after.a != null -> view.click()
        else -> view.tick()
    }
}

/** Barre de progression de l'instru, avec la boucle A-B : toucher ou glisser pour se déplacer, appui long pour poser A puis B. */
@Composable
private fun InstruTrack(audio: AudioViewModel) {
    val view = LocalView.current
    val duration = audio.duration.coerceAtLeast(1)
    val active = MaterialTheme.colorScheme.primary
    val inactive = MaterialTheme.colorScheme.surfaceVariant
    val range = MaterialTheme.colorScheme.tertiary
    val loop = audio.loop
    // Repères : apparition à ressort, disparition en fondu à leur dernière place.
    val spec = if (rememberReducedMotion()) snap() else MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val aShow by animateFloatAsState(if (loop.a != null) 1f else 0f, spec, label = "repère A")
    val bShow by animateFloatAsState(if (loop.b != null) 1f else 0f, spec, label = "repère B")
    val lastA = remember { longArrayOf(0) }.also { last -> loop.a?.let { last[0] = it } }
    val lastB = remember { longArrayOf(0) }.also { last -> loop.b?.let { last[0] = it } }
    val labels = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = range)
    val labelSpace = 12.dp * aShow.coerceIn(0f, 1f)
    fun at(x: Float, width: Int) = (x / width).coerceIn(0f, 1f).times(duration).toLong()
    Canvas(
        Modifier.fillMaxWidth().height(24.dp + labelSpace)
            .pointerInput(duration) {
                detectTapGestures(
                    onTap = { audio.seekTo(at(it.x, size.width)) },
                    onLongPress = { if (audio.ready) loopStep(audio, view, at(it.x, size.width)) },
                )
            }
            .pointerInput(duration) { detectHorizontalDragGestures { change, _ -> audio.seekTo(at(change.position.x, size.width)) } }
            .semantics {
                contentDescription = "Position dans l'instru"
                progressBarRangeInfo = ProgressBarRangeInfo(audio.position.toFloat(), 0f..duration.toFloat())
                setProgress { audio.seekTo(it.toLong()); true }
            },
    ) {
        val y = size.height - 12.dp.toPx()
        val h = 4.dp.toPx()
        val x = size.width * (audio.position.toFloat() / duration).coerceIn(0f, 1f)
        drawLine(inactive, Offset(0f, y), Offset(size.width, y), h, StrokeCap.Round)
        drawLine(active, Offset(0f, y), Offset(x, y), h, StrokeCap.Round)
        val ax = size.width * lastA[0] / duration
        val bx = size.width * lastB[0] / duration
        if (bShow > 0f) {
            drawRoundRect(range.copy(alpha = 0.3f * bShow.coerceIn(0f, 1f)), Offset(ax, y - 8.dp.toPx()), Size(bx - ax, 16.dp.toPx()), CornerRadius(4.dp.toPx()))
        }
        listOf(Triple("A", ax, aShow), Triple("B", bx, bShow)).forEach { (name, mx, show) ->
            if (show <= 0f) return@forEach
            val half = 9.dp.toPx() * show
            drawLine(range, Offset(mx, y - half), Offset(mx, y + half), 2.dp.toPx(), StrokeCap.Round)
            val text = labels.measure(name, labelStyle)
            drawText(
                text,
                topLeft = Offset(
                    (mx - text.size.width / 2f).coerceIn(0f, size.width - text.size.width),
                    y - 9.dp.toPx() - text.size.height,
                ),
                alpha = show.coerceIn(0f, 1f),
            )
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
        audio.error || (!audio.ready && !(audio.youTube && !audio.youTubeOpen)) -> MaterialShapes.Circle // YouTube fermé : prêt à ouvrir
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
class MorphShape(private val morph: Morph, private val progress: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = morph.toPath(progress)
        path.transform(Matrix().apply { scale(size.width, size.height) })
        return Outline.Generic(path)
    }
}
