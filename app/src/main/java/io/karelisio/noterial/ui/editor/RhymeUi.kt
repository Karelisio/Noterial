package io.karelisio.noterial.ui.editor

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import io.karelisio.noterial.AppGraph
import io.karelisio.noterial.rhyme.Rhyme
import io.karelisio.noterial.rhyme.RhymeQuality
import io.karelisio.noterial.rhyme.WORD
import io.karelisio.noterial.ui.cascade
import io.karelisio.noterial.ui.tick
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt

/** Largeur de la marge des syllabes, à gauche des vers. */
val Gutter = 28.dp

/**
 * Une couleur par groupe de rimes : teintes réparties autour de la primaire (angle d'or),
 * posées en transparence pour rester lisibles sur la surface comme sur les fonds colorés.
 */
@Composable
fun rhymeColors(groups: Map<String, Int>): Map<String, Color> {
    val primary = MaterialTheme.colorScheme.primary
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    return remember(groups, primary, dark) {
        val hsv = FloatArray(3).also { android.graphics.Color.colorToHSV(primary.toArgb(), it) }
        groups.mapValues { (_, i) ->
            val hue = (hsv[0] + i * 137.508f) % 360f
            if (dark) Color.hsl(hue, 0.70f, 0.62f, alpha = 0.30f) else Color.hsl(hue, 0.90f, 0.55f, alpha = 0.26f)
        }
    }
}

/** Fond arrondi derrière chaque mot de [colors] (mots en minuscules), d'après la mise en page affichée. */
@Composable
fun Modifier.rhymeHighlights(layout: TextLayoutResult?, colors: Map<String, Color>, fontSize: TextUnit): Modifier {
    // Les mots sont relus dans le texte mis en page : jamais de décalage pendant la frappe.
    val marks = remember(layout, colors) {
        if (layout == null || colors.isEmpty()) emptyList()
        else WORD.findAll(layout.layoutInput.text).mapNotNull { m -> colors[m.value.lowercase()]?.let { m.range to it } }.toList()
    }
    return drawBehind {
        val l = layout ?: return@drawBehind
        val size = fontSize.toPx()
        val pad = 3.dp.toPx()
        val radius = CornerRadius(8.dp.toPx())
        marks.forEach { (range, color) ->
            val line = l.getLineForOffset(range.first)
            if (l.getLineForOffset(range.last) != line) return@forEach
            val start = l.getHorizontalPosition(range.first, true)
            val end = l.getHorizontalPosition(range.last + 1, true)
            val baseline = l.getLineBaseline(line)
            drawRoundRect(
                color,
                topLeft = Offset(minOf(start, end) - pad, baseline - size * 0.95f),
                size = Size(abs(end - start) + 2 * pad, size * 1.25f),
                cornerRadius = radius,
            )
        }
    }
}

/** Syllabes de chaque vers, en face de sa première ligne visuelle ; le chiffre glisse quand il change. */
@Composable
fun SyllableGutter(counts: List<Int>?, layout: TextLayoutResult?) {
    val density = LocalDensity.current
    val motion = MaterialTheme.motionScheme
    // Décoratif : le compte n'est pas lu par TalkBack (il couperait chaque vers).
    Box(Modifier.width(Gutter).clearAndSetSemantics {}) {
        val l = layout ?: return@Box
        var start = 0
        l.layoutInput.text.text.split('\n').forEachIndexed { i, line ->
            val visual = l.getLineForOffset(start)
            val top = l.getLineTop(visual)
            val height = with(density) { (l.getLineBottom(visual) - top).toDp() }
            val count = if (line.isBlank()) 0 else counts?.getOrNull(i) ?: 0
            start += line.length + 1
            key(i) {
                AnimatedContent(
                    count,
                    Modifier.offset { IntOffset(0, top.roundToInt()) }.height(height).width(Gutter).padding(end = 8.dp),
                    transitionSpec = {
                        val up = targetState > initialState
                        (slideInVertically(motion.fastSpatialSpec()) { if (up) it / 2 else -it / 2 } + fadeIn(motion.fastEffectsSpec())) togetherWith
                            (slideOutVertically(motion.fastSpatialSpec()) { if (up) -it / 2 else it / 2 } + fadeOut(motion.fastEffectsSpec()))
                    },
                    contentAlignment = Alignment.CenterEnd,
                    label = "syllabes",
                ) { n ->
                    if (n > 0) Text(
                        "$n",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    )
                }
            }
        }
    }
}

/** Rimes de [word] hors du thread UI (null pendant la recherche). */
@Composable
private fun rhymesOf(word: String, syll: Int?): List<Rhyme>? =
    produceState<List<Rhyme>?>(null, word, syll) {
        value = null
        value = withContext(Dispatchers.IO) { AppGraph.lexique.rhymes(word, syll) }
    }.value

/** Bandeau compact au-dessus du clavier : meilleures rimes du mot touché, extensible en feuille. */
@Composable
fun RhymeBar(word: String, onPick: (String) -> Unit, onClose: () -> Unit, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val motion = MaterialTheme.motionScheme
    val best = rhymesOf(word, null)
    Surface(
        modifier.padding(horizontal = 12.dp).fillMaxWidth().height(56.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 3.dp,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                word,
                Modifier.padding(start = 20.dp, end = 4.dp).widthIn(max = 110.dp),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            AnimatedContent(
                best,
                Modifier.weight(1f),
                transitionSpec = { fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()) },
                contentKey = { it?.isEmpty() },
                contentAlignment = Alignment.CenterStart,
                label = "rimes",
            ) { list ->
                when {
                    list == null -> LoadingIndicator(Modifier.padding(start = 8.dp).size(32.dp))
                    list.isEmpty() -> Text("Aucune rime trouvée", Modifier.padding(start = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    else -> LazyRow(contentPadding = PaddingValues(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(list.take(12), key = { _, r -> r.word }) { i, r -> RhymeChip(r, onPick, Modifier.animateItem().cascade(i)) }
                    }
                }
            }
            IconButton({ expanded = true }) { Icon(Icons.Rounded.ExpandLess, "Toutes les rimes") }
            IconButton(onClose, Modifier.padding(end = 4.dp)) { Icon(Icons.Rounded.Close, "Fermer les rimes") }
        }
    }
    if (expanded) RhymeSheet(word, onPick = { expanded = false; onPick(it) }, onDismiss = { expanded = false })
}

private val SyllableFilters = listOf(null to "Toutes", 1 to "1 syllabe", 2 to "2 syllabes", 3 to "3 syllabes", 4 to "4 et +")

@Composable
private fun RhymeSheet(word: String, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    var syll by rememberSaveable { mutableStateOf<Int?>(null) }
    val motion = MaterialTheme.motionScheme
    val rhymes = rhymesOf(word, syll)
    val view = LocalView.current
    ModalBottomSheet(onDismiss) {
        Text("Rimes pour « $word »", Modifier.padding(horizontal = 24.dp), style = MaterialTheme.typography.headlineSmall)
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SyllableFilters.forEach { (n, label) ->
                FilterChip(
                    selected = syll == n,
                    onClick = { if (syll != n) view.tick(); syll = n },
                    label = { Text(label) },
                    leadingIcon = if (syll == n) { { Icon(Icons.Rounded.Check, null, Modifier.size(FilterChipDefaults.IconSize)) } } else null,
                )
            }
        }
        AnimatedContent(
            rhymes,
            Modifier.fillMaxWidth().heightIn(min = 240.dp),
            transitionSpec = { fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()) },
            contentKey = { it?.isEmpty() },
            contentAlignment = Alignment.TopCenter,
            label = "feuille",
        ) { list ->
            when {
                list == null -> Box(Modifier.fillMaxWidth().height(240.dp), contentAlignment = Alignment.Center) { LoadingIndicator() }
                list.isEmpty() -> Text(
                    if (syll == null) "Aucune rime trouvée pour ce mot." else "Aucune rime avec ce nombre de syllabes.",
                    Modifier.padding(24.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                else -> LazyColumn(contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 32.dp)) {
                    RhymeQuality.entries.forEach { q ->
                        val group = list.filter { it.quality == q }.take(60)
                        if (group.isNotEmpty()) {
                            item(key = q.name) {
                                Text(
                                    "${q.label} · ${group.size}",
                                    Modifier.padding(top = 16.dp, bottom = 8.dp),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            item(key = "${q.name}-mots") {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    group.forEachIndexed { i, r -> key(r.word) { RhymeChip(r, onPick, Modifier.cascade(i)) } }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Rime riche en couleur primaire, suffisante en secondaire, assonance discrète. */
@Composable
private fun RhymeChip(rhyme: Rhyme, onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val (container, label) = when (rhyme.quality) {
        RhymeQuality.RICHE -> scheme.primaryContainer to scheme.onPrimaryContainer
        RhymeQuality.SUFFISANTE -> scheme.secondaryContainer to scheme.onSecondaryContainer
        else -> Color.Transparent to scheme.onSurfaceVariant
    }
    SuggestionChip(
        onClick = { onPick(rhyme.word) },
        label = { Text(rhyme.word) },
        modifier = modifier,
        colors = SuggestionChipDefaults.suggestionChipColors(containerColor = container, labelColor = label),
        border = if (rhyme.quality == RhymeQuality.ASSONANCE) SuggestionChipDefaults.suggestionChipBorder(true) else null,
    )
}
