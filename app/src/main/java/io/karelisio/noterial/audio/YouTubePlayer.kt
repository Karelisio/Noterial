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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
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

/** Bandeau de l'instru YouTube, à la place du lecteur de fichier : ▶ ouvre Morphe ou le mini-lecteur. */
@Composable
fun YouTubeBar(onPlay: () -> Unit, onReplace: () -> Unit, onRemove: () -> Unit, modifier: Modifier = Modifier) {
    val view = LocalView.current
    val press = remember { MutableInteractionSource() }
    val pressed by press.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.88f else 1f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "appui")
    Surface(
        modifier.fillMaxWidth().padding(horizontal = 12.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 3.dp,
    ) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp)
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .clip(MaterialShapes.Cookie9Sided.toShape())
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(press, null, onClickLabel = "Lancer l'instru YouTube") { view.click(); onPlay() },
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Rounded.PlayArrow, "Lecture", tint = MaterialTheme.colorScheme.onPrimary) }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text("Instru YouTube", style = MaterialTheme.typography.labelLarge)
                Text(
                    "S'ouvre dans Morphe, sinon dans le mini-lecteur",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            InstruMenu(onReplace, onRemove)
        }
    }
}

/**
 * Mini-lecteur YouTube flottant (IFrame officiel dans une WebView), au-dessus du texte :
 * déplaçable par sa poignée, réductible en vignette, en pause quand l'appli passe en arrière-plan.
 */
@Composable
fun YouTubeMiniPlayer(link: String?, onClose: () -> Unit, modifier: Modifier = Modifier) {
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
        key(shown) { MiniPlayer(shown, onClose) } // autre lien : nouvelle page
    }
}

@Composable
private fun MiniPlayer(id: String, onClose: () -> Unit) {
    val view = LocalView.current
    val density = LocalDensity.current
    var small by rememberSaveable { mutableStateOf(false) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    val width by animateDpAsState(if (small) 168.dp else 304.dp, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "taille du lecteur")
    var web by remember { mutableStateOf<WebView?>(null) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { web?.evaluateJavascript("player && player.pauseVideo && player.pauseVideo()", null) }

    BoxWithConstraints(Modifier.fillMaxSize().padding(12.dp)) {
        val maxX = with(density) { maxWidth.toPx() } - size.width
        val maxY = with(density) { maxHeight.toPx() } - size.height
        fun clamp(o: Offset) = Offset(o.x.coerceIn(0f, maxX.coerceAtLeast(0f)), o.y.coerceIn(0f, maxY.coerceAtLeast(0f)))
        // Première place : en haut à droite, sous la barre d'application.
        if (offset == Offset.Zero && size != IntSize.Zero) offset = clamp(Offset(maxX, with(density) { 72.dp.toPx() }))
        Surface(
            Modifier.offset { clamp(offset).let { IntOffset(it.x.roundToInt(), it.y.roundToInt()) } }.onSizeChanged { size = it },
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            shadowElevation = 8.dp,
        ) {
            Column(Modifier.width(width).padding(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.DragIndicator,
                        "Glisser pour déplacer le lecteur",
                        Modifier.size(40.dp).padding(8.dp).pointerInput(maxX, maxY) { // bornes à jour (taille du lecteur, clavier)
                            detectDragGestures(onDragStart = { view.grab() }) { change, drag ->
                                change.consume()
                                offset = clamp(offset + drag)
                            }
                        },
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton({ view.click(); small = !small }, Modifier.size(40.dp)) {
                        Icon(if (small) Icons.Rounded.OpenInFull else Icons.Rounded.CloseFullscreen, if (small) "Agrandir le lecteur" else "Réduire le lecteur")
                    }
                    IconButton({ view.click(); onClose() }, Modifier.size(40.dp)) { Icon(Icons.Rounded.Close, "Fermer le lecteur") }
                }
                AndroidView(
                    factory = { context -> playerView(context, id).also { web = it } },
                    modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(18.dp)),
                    onRelease = { it.destroy(); web = null },
                )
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
