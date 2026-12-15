package io.karelisio.noterial.ui.editor

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import io.karelisio.noterial.rhyme.WORD
import kotlin.math.hypot

/** Où un champ de bloc est affiché (écrit par [BlockField]) : de quoi placer l'onde sur ses mots. */
class Placed {
    var coords: LayoutCoordinates? = null
    var layout: TextLayoutResult? = null
}

/** Rimes à faire briller une fois : chaque groupe de mots (en minuscules) vient de naître. */
class RhymeWave(val groups: List<Set<String>>)

private const val WAVE_MS = 780
private const val TRAVEL = 0.55f // part de l'animation pendant laquelle l'onde se propage ; le reste, elle s'estompe

/**
 * « La rime s'allume » : une onde lumineuse, de la couleur de la sonorité, court d'un mot à l'autre
 * de chaque nouvelle rime puis s'estompe. Dessinée par-dessus les champs de [fields] ; [colors] : mot → couleur.
 */
@Composable
fun RhymeWaveOverlay(wave: RhymeWave?, fields: Map<String, Placed>, colors: Map<String, Color>, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(1f) }
    val origin = remember { arrayOfNulls<LayoutCoordinates>(1) }
    LaunchedEffect(wave) {
        if (wave == null) return@LaunchedEffect
        progress.snapTo(0f)
        progress.animateTo(1f, tween(WAVE_MS, easing = LinearEasing)) // chronologie : course puis fondu, chacun avec sa courbe
    }
    Spacer(
        modifier.clearAndSetSemantics {}.clipToBounds().onGloballyPositioned { origin[0] = it }.drawBehind {
            val p = progress.value
            val w = wave ?: return@drawBehind
            val o = origin[0]?.takeIf { it.isAttached } ?: return@drawBehind
            if (p >= 1f) return@drawBehind
            w.groups.forEach { words ->
                val color = colors[words.first()]?.copy(alpha = 1f) ?: return@forEach
                val points = fields.values.flatMap { wordCenters(it, words, o) }.sortedWith(compareBy({ it.y }, { it.x }))
                if (points.size >= 2) drawWave(points, color, p)
            }
        },
    )
}

/** Centre de chaque occurrence des [words] affichée dans le champ [f], dans le repère de [origin]. */
private fun wordCenters(f: Placed, words: Set<String>, origin: LayoutCoordinates): List<Offset> {
    val c = f.coords?.takeIf { it.isAttached } ?: return emptyList()
    val l = f.layout ?: return emptyList()
    return WORD.findAll(l.layoutInput.text).filter { it.value.lowercase() in words }.map { m ->
        val line = l.getLineForOffset(m.range.first)
        val x = (l.getHorizontalPosition(m.range.first, true) + l.getHorizontalPosition(m.range.last + 1, true)) / 2
        origin.localPositionOf(c, Offset(x, (l.getLineTop(line) + l.getLineBottom(line)) / 2))
    }.toList()
}

private fun DrawScope.drawWave(points: List<Offset>, color: Color, p: Float) {
    // Arcs d'un mot au suivant, bombés alternativement d'un côté puis de l'autre : une onde.
    val path = Path().apply { moveTo(points[0].x, points[0].y) }
    val reachedAt = FloatArray(points.size) // longueur parcourue en arrivant à chaque mot
    val measure = PathMeasure()
    for (i in 1..points.lastIndex) {
        val a = points[i - 1]
        val b = points[i]
        val d = hypot(b.x - a.x, b.y - a.y).coerceAtLeast(1f)
        val bend = (if (i % 2 == 0) 1 else -1) * minOf(d * 0.3f, 48.dp.toPx())
        val mid = Offset((a.x + b.x) / 2, (a.y + b.y) / 2)
        path.quadraticTo(mid.x - (b.y - a.y) / d * bend, mid.y + (b.x - a.x) / d * bend, b.x, b.y)
        measure.setPath(path, false)
        reachedAt[i] = measure.length
    }
    val total = reachedAt.last()
    val travel = (p / TRAVEL).coerceAtMost(1f).let { 1 - (1 - it) * (1 - it) } // décélère en arrivant
    val head = total * travel
    val fade = if (p < TRAVEL) 1f else 1 - (p - TRAVEL) / (1 - TRAVEL)
    val trail = Path()
    measure.getSegment(0f, head, trail, true)
    drawPath(trail, color.copy(alpha = 0.22f * fade), style = Stroke(14.dp.toPx(), cap = StrokeCap.Round))
    drawPath(trail, color.copy(alpha = 0.95f * fade), style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
    // Chaque mot atteint s'allume : halo qui s'ouvre puis s'éteint avec l'onde.
    points.forEachIndexed { i, pt ->
        if (reachedAt[i] > head) return@forEachIndexed
        val age = ((head - reachedAt[i]) / total.coerceAtLeast(1f)).coerceIn(0f, 1f)
        drawCircle(color.copy(alpha = 0.3f * fade), (14 + 10 * age).dp.toPx(), pt)
        drawCircle(color.copy(alpha = 0.9f * fade), 3.5.dp.toPx(), pt)
    }
    if (travel < 1f) drawCircle(color.copy(alpha = fade), 5.dp.toPx(), measure.getPosition(head))
}
