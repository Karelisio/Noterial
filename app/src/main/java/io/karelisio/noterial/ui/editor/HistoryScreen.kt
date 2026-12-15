package io.karelisio.noterial.ui.editor

import androidx.compose.ui.platform.LocalView
import io.karelisio.noterial.ui.confirm
import android.text.format.DateUtils
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.karelisio.noterial.AppGraph
import io.karelisio.noterial.data.VersionEntity
import io.karelisio.noterial.markdown.MarkdownCodec
import io.karelisio.noterial.ui.EmptyState
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class DiffKind { SAME, ADDED, REMOVED }

data class DiffLine(val kind: DiffKind, val text: String)

/** Diff ligne à ligne de [old] vers [new] (plus longue sous-suite commune). */
fun lineDiff(old: List<String>, new: List<String>): List<DiffLine> {
    // shortcut: tableau n × m, instantané pour des paroles (quelques centaines de lignes) ; à revoir au-delà de ~3 000 lignes.
    val lcs = Array(old.size + 1) { IntArray(new.size + 1) }
    for (i in old.indices.reversed()) for (j in new.indices.reversed()) {
        lcs[i][j] = if (old[i] == new[j]) lcs[i + 1][j + 1] + 1 else maxOf(lcs[i + 1][j], lcs[i][j + 1])
    }
    val out = ArrayList<DiffLine>()
    var i = 0
    var j = 0
    while (i < old.size || j < new.size) when {
        i < old.size && j < new.size && old[i] == new[j] -> out += DiffLine(DiffKind.SAME, old[i++]).also { j++ }
        j >= new.size || (i < old.size && lcs[i + 1][j] >= lcs[i][j + 1]) -> out += DiffLine(DiffKind.REMOVED, old[i++])
        else -> out += DiffLine(DiffKind.ADDED, new[j++])
    }
    return out
}

private val dateFormat = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy 'à' HH:mm", Locale.FRENCH)

private fun formatDate(at: Long) = dateFormat.format(Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault())).replaceFirstChar { it.uppercase() }

private fun plain(markdown: String) = MarkdownCodec.decode(markdown).let { (t, b) -> MarkdownCodec.toPlainText(t, b) }

/** Historique d'un texte : versions, comparaison avec l'actuelle, restauration (annulable dans l'éditeur). */
@Composable
fun HistoryScreen(id: String, vm: EditorViewModel, onBack: () -> Unit) {
    val versions by remember(id) { AppGraph.backup.observeVersions(id) }.collectAsStateWithLifecycle(null)
    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
    val selected = versions?.firstOrNull { it.id == selectedId }
    BackHandler(selected != null) { selectedId = null }
    val scroll = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val motion = MaterialTheme.motionScheme
    val view = LocalView.current

    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(if (selected == null) "Historique" else "Comparer") },
                subtitle = { Text(selected?.let { formatDate(it.createdAt) } ?: (vm.doc?.text?.title?.ifBlank { null } ?: "Sans titre")) },
                navigationIcon = { IconButton({ if (selected != null) selectedId = null else onBack() }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Retour") } },
                scrollBehavior = scroll,
            )
        },
        floatingActionButton = {
            if (selected != null) ExtendedFloatingActionButton(
                onClick = { view.confirm(); vm.restoreVersion(selected.markdown); onBack() },
                icon = { Icon(Icons.Rounded.Restore, null) },
                text = { Text("Restaurer cette version") },
            )
        },
    ) { padding ->
        AnimatedContent(
            selected,
            Modifier.fillMaxSize(),
            transitionSpec = {
                val forward = targetState != null
                (slideInHorizontally(motion.defaultSpatialSpec()) { if (forward) it / 4 else -it / 4 } + fadeIn(motion.defaultEffectsSpec())) togetherWith
                    (slideOutHorizontally(motion.fastSpatialSpec()) { if (forward) -it / 4 else it / 4 } + fadeOut(motion.fastEffectsSpec()))
            },
            contentKey = { it?.id },
            label = "history",
        ) { version ->
            when {
                versions == null -> Box(Modifier.fillMaxSize())
                version != null -> DiffView(version, vm, padding)
                versions!!.isEmpty() -> EmptyState(
                    Icons.Rounded.History,
                    "Pas encore de versions",
                    "Une version est gardée toutes les 5 minutes d'écriture, et à chaque envoi vers GitHub.",
                    Modifier.padding(padding),
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(versions!!, key = { it.id }) { v -> VersionCard(v) { selectedId = v.id } }
                }
            }
        }
    }
}

@Composable
private fun VersionCard(v: VersionEntity, onClick: () -> Unit) {
    val preview = remember(v.id) { runCatching { MarkdownCodec.decode(v.markdown) }.getOrNull() }
    Surface(onClick, Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(Modifier.size(44.dp), shape = MaterialShapes.Clover4Leaf.toShape(), color = MaterialTheme.colorScheme.secondaryContainer) {
                Icon(Icons.Rounded.History, null, Modifier.padding(11.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
            }
            Column(Modifier.padding(start = 16.dp).weight(1f)) {
                Text(
                    DateUtils.getRelativeTimeSpanString(v.createdAt, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString().replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(formatDate(v.createdAt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                preview?.let { (t, b) ->
                    val lines = b.sumOf { it.content.lines().count(String::isNotBlank) }
                    Text(
                        "${t.title.ifBlank { "Sans titre" }} · ${b.size} bloc${if (b.size > 1) "s" else ""} · $lines ligne${if (lines > 1) "s" else ""}",
                        Modifier.padding(top = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun DiffView(version: VersionEntity, vm: EditorViewModel, padding: PaddingValues) {
    val current = vm.doc
    val diff = remember(version.id, current) {
        val now = current?.let { MarkdownCodec.toPlainText(it.text, it.blocks) }.orEmpty()
        runCatching { lineDiff(plain(version.markdown).lines(), now.lines()) }.getOrDefault(emptyList())
    }
    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + 96.dp)) {
        item {
            Row(Modifier.padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Legend("−", "Dans cette version", MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer)
                Legend("+", "Dans l'actuelle", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        if (diff.none { it.kind != DiffKind.SAME }) item {
            Text("Identique à la version actuelle.", Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(diff) { line ->
            val (mark, bg, fg, label) = when (line.kind) {
                DiffKind.SAME -> Quad(" ", Color.Transparent, MaterialTheme.colorScheme.onSurface, "")
                DiffKind.REMOVED -> Quad("−", MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer, "Retiré depuis : ")
                DiffKind.ADDED -> Quad("+", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, "Ajouté depuis : ")
            }
            Surface(Modifier.fillMaxWidth().semantics { contentDescription = label + line.text }, color = bg, shape = RoundedCornerShape(6.dp)) {
                Row(Modifier.padding(horizontal = 8.dp, vertical = 2.dp)) {
                    Text(mark, Modifier.width(20.dp), color = fg, fontFamily = FontFamily.Monospace)
                    Text(
                        line.text.ifEmpty { " " },
                        color = fg,
                        style = MaterialTheme.typography.bodyLarge,
                        textDecoration = if (line.kind == DiffKind.REMOVED) TextDecoration.LineThrough else null,
                    )
                }
            }
        }
    }
}

private data class Quad(val mark: String, val bg: Color, val fg: Color, val label: String)

@Composable
private fun Legend(mark: String, text: String, bg: Color, fg: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(Modifier.size(22.dp), shape = RoundedCornerShape(6.dp), color = bg) {
            Box(contentAlignment = Alignment.Center) { Text(mark, color = fg, fontFamily = FontFamily.Monospace) }
        }
        Text(text, Modifier.padding(start = 8.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
