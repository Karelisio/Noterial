package io.karelisio.noterial.audio

import io.karelisio.noterial.ui.tick
import io.karelisio.noterial.ui.rememberReducedMotion
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import io.karelisio.noterial.AppGraph
import io.karelisio.noterial.data.BlockEntity
import io.karelisio.noterial.data.blockLabel
import kotlin.coroutines.cancellation.CancellationException

private const val PREF_SPEED = "prompteur_vitesse"
private val Ink = Color.White
private val Paper = Color.Black

/** Prompteur par-dessus l'éditeur : [visible] l'ouvre, retour (prédictif) le ferme. */
@Composable
fun PrompterOverlay(visible: Boolean, blocks: List<BlockEntity>, audio: AudioViewModel, onClose: () -> Unit) {
    val reduced = rememberReducedMotion()
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible,
        enter = if (reduced) fadeIn(motion.fastEffectsSpec()) else fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), 0.92f),
        exit = if (reduced) fadeOut(motion.fastEffectsSpec()) else fadeOut(motion.fastEffectsSpec()) + scaleOut(motion.fastSpatialSpec(), 0.92f),
    ) { Prompter(blocks, audio, reduced, onClose) }
}

/**
 * Plein écran immersif, texte très grand qui défile tout seul, écran maintenu allumé.
 * Un appui met en pause ou relance (l'instru aussi, si le texte en a une).
 */
@Composable
private fun Prompter(blocks: List<BlockEntity>, audio: AudioViewModel, reduced: Boolean, onClose: () -> Unit) {
    val view = LocalView.current
    val window = LocalActivity.current?.window
    DisposableEffect(window) {
        view.keepScreenOn = true
        val bars = window?.let { WindowCompat.getInsetsController(it, view) }
        bars?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        bars?.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            view.keepScreenOn = false
            bars?.show(WindowInsetsCompat.Type.systemBars())
            audio.pause()
        }
    }

    var running by remember { mutableStateOf(true) }
    var speed by remember { mutableFloatStateOf(AppGraph.prefs.getFloat(PREF_SPEED, 40f)) } // dp par seconde
    val scroll = rememberScrollState()
    val pxPerDp = LocalDensity.current.density
    LaunchedEffect(Unit) { audio.play() } // sans effet si pas d'instru
    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                scroll.dispatchRawDelta(speed * pxPerDp * (now - last) / 1e9f)
                last = now
            }
        }
    }
    fun toggle() {
        running = !running
        if (running) audio.play() else audio.pause()
    }

    var back by remember { mutableFloatStateOf(0f) }
    PredictiveBackHandler { events ->
        try {
            events.collect { back = it.progress }
            onClose()
        } catch (e: CancellationException) {
            back = 0f
            throw e
        }
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                if (!reduced) {
                    val s = 1f - 0.08f * back
                    scaleX = s
                    scaleY = s
                    shape = RoundedCornerShape(32.dp * back)
                    clip = true
                }
            }
            .background(Paper)
            .clickable(remember { MutableInteractionSource() }, null, onClickLabel = if (running) "Pause" else "Reprendre") { toggle() },
    ) {
        val height = maxHeight
        Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 28.dp)) {
            // Le premier vers part du tiers de l'écran, le dernier peut monter jusqu'en haut.
            Spacer(Modifier.height(height * 0.35f))
            blocks.filter { it.content.isNotBlank() }.forEach { block ->
                Text(
                    blockLabel(block.type).uppercase(),
                    Modifier.padding(top = 32.dp, bottom = 8.dp),
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                    color = Ink.copy(alpha = 0.4f),
                )
                Text(block.content.trimEnd(), style = MaterialTheme.typography.displaySmall.copy(fontSize = 40.sp, lineHeight = 56.sp, fontWeight = FontWeight.Medium), color = Ink)
            }
            Spacer(Modifier.height(height * 0.65f))
        }
        if (!reduced) {
            // Fondu haut et bas : le regard reste sur la ligne de lecture.
            Box(Modifier.fillMaxWidth().height(height * 0.2f).background(Brush.verticalGradient(listOf(Paper, Color.Transparent))))
            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(height * 0.25f).background(Brush.verticalGradient(listOf(Color.Transparent, Paper))))
        }

        AnimatedVisibility(
            !running,
            Modifier.align(Alignment.Center),
            enter = if (reduced) fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()) else fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()) + scaleIn(MaterialTheme.motionScheme.fastSpatialSpec(), 0.6f),
            exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
        ) {
            Surface(Modifier.size(96.dp), shape = CircleShape, color = Ink.copy(alpha = 0.15f), contentColor = Ink) {
                Icon(Icons.Rounded.Pause, "En pause", Modifier.padding(24.dp))
            }
        }

        IconButton(
            onClose,
            Modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(8.dp),
            colors = IconButtonDefaults.iconButtonColors(contentColor = Ink.copy(alpha = 0.7f)),
        ) { Icon(Icons.Rounded.Close, "Quitter le prompteur") }

        Surface(
            Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp).fillMaxWidth(),
            shape = RoundedCornerShape(32.dp),
            color = Color(0xFF1E1E1E),
            contentColor = Ink,
        ) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (audio.instruUri != null) BeatButton(audio, size = 48.dp)
                Icon(Icons.Rounded.Speed, null, tint = Ink.copy(alpha = 0.7f))
                Slider(
                    speed,
                    { if ((it / 10).toInt() != (speed / 10).toInt()) view.tick(); speed = it }, // un cran tous les 10 dp/s
                    Modifier.weight(1f).semantics { contentDescription = "Vitesse de défilement" },
                    valueRange = 10f..150f,
                    onValueChangeFinished = { AppGraph.prefs.edit { putFloat(PREF_SPEED, speed) } },
                    colors = SliderDefaults.colors(thumbColor = Ink, activeTrackColor = Ink, inactiveTrackColor = Ink.copy(alpha = 0.25f)),
                )
            }
        }
    }
}
