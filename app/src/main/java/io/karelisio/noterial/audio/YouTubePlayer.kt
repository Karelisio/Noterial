package io.karelisio.noterial.audio

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animate
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import io.karelisio.noterial.ui.confirm
import io.karelisio.noterial.ui.tick
import kotlinx.coroutines.launch
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.karelisio.noterial.ui.click
import io.karelisio.noterial.ui.grab
import kotlin.math.roundToInt

/** Origine https du lecteur intégré : sans elle, YouTube refuse la lecture (erreur 152/153). */
private const val ORIGIN = "https://io.karelisio.noterial"

private val SMALL = 96.dp // vignette 96×54
private val LARGE = 304.dp

/**
 * Mini-lecteur YouTube flottant (IFrame officiel dans une WebView), au-dessus du texte, piloté par [audio].
 * Réduit : vidéo seule ; toucher l'ouvre ailleurs à la seconde en cours, glisser la déplace, appui long l'agrandit,
 * glisser sous le bas de l'écran la ferme.
 */
@Composable
fun YouTubeMiniPlayer(link: String?, audio: AudioViewModel, modifier: Modifier = Modifier) {
    val motion = MaterialTheme.motionScheme
    val id = link?.let(::youTubeId)
    AnimatedVisibility(
        id != null,
        modifier.fillMaxSize(),
        enter = scaleIn(motion.defaultSpatialSpec(), 0.6f) + fadeIn(motion.defaultEffectsSpec()),
        exit = scaleOut(motion.fastSpatialSpec(), 0.6f) + fadeOut(motion.fastEffectsSpec()),
    ) {
        // Dernier id connu : le lecteur reste affiché pendant l'animation de sortie.
        val shown = remember { arrayOf("") }.also { last -> id?.let { last[0] = it } }[0]
        key(shown) { MiniPlayer(shown, audio) } // autre lien : nouvelle page
    }
}

@Composable
private fun MiniPlayer(id: String, audio: AudioViewModel) {
    val view = LocalView.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Dp>()
    var small by rememberSaveable { mutableStateOf(true) } // vignette d'abord : le texte reste visible
    var offset by remember { mutableStateOf(Offset.Zero) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    var dragging by remember { mutableStateOf(false) } // glissé ou retour en cours : position libre
    var leaving by remember { mutableStateOf(false) } // sous le seuil de fermeture
    val width by animateDpAsState(if (small) SMALL else LARGE, spatial, label = "taille du lecteur")
    val corner by animateDpAsState(if (small) 16.dp else 24.dp, spatial, label = "coins du lecteur")
    val inset by animateDpAsState(if (small) 0.dp else 6.dp, spatial, label = "marge du lecteur")
    val settle = MaterialTheme.motionScheme.defaultSpatialSpec<Offset>()

    BoxWithConstraints(Modifier.fillMaxSize().padding(12.dp)) {
        val maxX = with(density) { maxWidth.toPx() } - size.width
        val maxY = with(density) { maxHeight.toPx() } - size.height
        fun clamp(o: Offset, below: Float = 0f) = Offset(o.x.coerceIn(0f, maxX.coerceAtLeast(0f)), o.y.coerceIn(0f, maxY.coerceAtLeast(0f) + below))
        // Première place : en haut à droite, sous la barre d'application.
        if (offset == Offset.Zero && size != IntSize.Zero) offset = clamp(Offset(maxX, with(density) { 72.dp.toPx() }))
        val over = if (!dragging) 0f else (offset.y - maxY).coerceAtLeast(0f) / size.height.coerceAtLeast(1) // 0 → 1 : sortie par le bas
        fun drag(delta: Offset, close: Boolean) {
            offset = clamp(offset + delta, if (close) size.height.toFloat() else 0f)
            val past = offset.y > maxY + size.height * 0.5f
            if (past != leaving) view.tick()
            leaving = past
        }
        fun release() {
            val from = offset
            if (leaving) {
                view.confirm()
                scope.launch {
                    animate(Offset.VectorConverter, from, Offset(from.x, maxY + size.height * 2f), animationSpec = settle) { v, _ -> offset = v }
                    audio.closeYouTube()
                }
            } else scope.launch {
                animate(Offset.VectorConverter, from, clamp(from), animationSpec = settle) { v, _ -> offset = v }
                dragging = false
            }
        }
        Surface(
            Modifier
                .offset { (if (dragging) offset else clamp(offset)).let { IntOffset(it.x.roundToInt(), it.y.roundToInt()) } }
                .onSizeChanged { size = it }
                .graphicsLayer { alpha = 1f - 0.7f * over.coerceIn(0f, 1f) },
            shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)),
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            shadowElevation = 8.dp,
        ) {
            // Le ressort Expressive dépasse sa cible : bornes à 0 (une marge négative fait planter).
            Column(Modifier.width(width.coerceAtLeast(0.dp)).padding(inset.coerceAtLeast(0.dp))) {
                AnimatedVisibility(
                    !small,
                    enter = expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
                    exit = shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.DragIndicator,
                            "Glisser pour déplacer le lecteur",
                            Modifier.size(40.dp).padding(8.dp).pointerInput(maxX, maxY) { // bornes à jour (taille du lecteur, clavier)
                                detectDragGestures(onDragStart = { view.grab() }) { change, delta ->
                                    change.consume()
                                    offset = clamp(offset + delta)
                                }
                            },
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.weight(1f))
                        IconButton({ view.click(); small = true }, Modifier.size(40.dp)) { Icon(Icons.Rounded.CloseFullscreen, "Réduire le lecteur") }
                        IconButton({ view.click(); audio.closeYouTube() }, Modifier.size(40.dp)) { Icon(Icons.Rounded.Close, "Fermer le lecteur") }
                    }
                }
                Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape((corner - inset.coerceAtLeast(0.dp)).coerceAtLeast(0.dp)))) {
                    AndroidView(
                        factory = { context -> playerView(context, id).also(audio::attachYouTube) },
                        modifier = Modifier.fillMaxSize(),
                        onRelease = { audio.attachYouTube(null); it.destroy() },
                    )
                    // Vignette : une couche transparente prend les gestes à la place de la vidéo.
                    val openOutside = {
                        view.click()
                        audio.pause()
                        openYouTube(context, youTubeWatchUrl(id), audio.position)
                        Unit
                    }
                    val enlarge = { view.confirm(); small = false }
                    if (small) Box(
                        Modifier.matchParentSize()
                            .semantics {
                                contentDescription = "Mini-lecteur YouTube"
                                onClick("Ouvrir à cette seconde") { openOutside(); true }
                                onLongClick("Agrandir") { enlarge(); true }
                            }
                            .pointerInput(Unit) { detectTapGestures(onTap = { openOutside() }, onLongPress = { enlarge() }) }
                            .pointerInput(maxX, maxY) {
                                detectDragGestures(
                                    onDragStart = { view.grab(); offset = clamp(offset); dragging = true }, // clavier ouvert : repart d'une place visible
                                    onDragEnd = ::release,
                                    onDragCancel = ::release,
                                ) { change, delta ->
                                    change.consume()
                                    drag(delta, close = true)
                                }
                            },
                    )
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled") // l'IFrame API de YouTube est en JavaScript ; seule la page ci-dessous est chargée
private fun playerView(context: android.content.Context, id: String) = WebView(context).apply {
    settings.javaScriptEnabled = true
    settings.mediaPlaybackRequiresUserGesture = false
    setBackgroundColor(android.graphics.Color.BLACK)
    loadDataWithBaseURL(
        "$ORIGIN/",
        """
        <!DOCTYPE html><html><head><meta name="viewport" content="width=device-width,initial-scale=1">
        <style>html,body{margin:0;height:100%;background:#000;overflow:hidden}#p{width:100%;height:100%}</style></head>
        <body><div id="p"></div><script>
        var player;
        function onYouTubeIframeAPIReady() {
          player = new YT.Player('p', {
            width: '100%', height: '100%', videoId: '$id',
            playerVars: { playsinline: 1, autoplay: 1, rel: 0, origin: '$ORIGIN' },
            events: { onReady: function (e) { e.target.playVideo(); } }
          });
        }
        </script><script src="https://www.youtube.com/iframe_api"></script></body></html>
        """.trimIndent(),
        "text/html",
        "utf-8",
        null,
    )
}
