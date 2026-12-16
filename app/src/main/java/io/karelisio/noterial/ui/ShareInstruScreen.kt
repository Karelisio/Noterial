package io.karelisio.noterial.ui

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.karelisio.noterial.AppGraph
import io.karelisio.noterial.audio.isYouTube
import io.karelisio.noterial.data.BlockEntity
import io.karelisio.noterial.data.BlockType
import io.karelisio.noterial.data.TextEntity
import io.karelisio.noterial.ui.library.TextCard
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Instru reçue par Partager ([source] : lien YouTube ou fichier audio content://) :
 * nouveau texte avec cette instru, ou instru d'un texte existant. [onOpen] ouvre le texte choisi.
 */
@Composable
fun ShareInstruScreen(source: String, onOpen: (String) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val youTube = isYouTube(source)
    val name = remember(source) { if (youTube) source else displayName(context, source.toUri()) ?: "Fichier audio" }
    val texts by remember { AppGraph.dao.observeLibrary() }.collectAsStateWithLifecycle(null)
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }

    // textId null : nouveau texte.
    fun attach(textId: String?) {
        if (busy) return
        busy = true
        scope.launch {
            val uri = if (youTube) source else withContext(Dispatchers.IO) { runCatching { copyInstru(context, source.toUri(), name) }.getOrNull() }
            if (uri == null) {
                view.reject()
                failed = true
                busy = false
                return@launch
            }
            val id = textId ?: UUID.randomUUID().toString()
            AppGraph.writeLock.withLock {
                val dao = AppGraph.dao
                if (textId == null) {
                    val now = System.currentTimeMillis()
                    dao.save(
                        TextEntity(id = id, createdAt = now, updatedAt = now, instruUri = uri),
                        listOf(BlockEntity(UUID.randomUUID().toString(), id, BlockType.COUPLET.name, 0)),
                    )
                } else dao.text(id)?.let { dao.update(it.copy(instruUri = uri)) }
            }
            view.confirm()
            onOpen(id)
        }
    }

    Scaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text("Nouvelle instru") },
                navigationIcon = { IconButton(onBack) { Icon(Icons.Rounded.Close, "Fermer") } },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "instru") {
                ListItem(
                    leadingContent = { Icon(if (youTube) Icons.Rounded.SmartDisplay else Icons.Rounded.LibraryMusic, null) },
                    supportingContent = { Text(if (youTube) "Lien YouTube : Morphe ou mini-lecteur" else "Fichier audio : copié dans Noterial") },
                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    modifier = Modifier.padding(bottom = 4.dp),
                ) { Text(name, maxLines = 2, overflow = TextOverflow.Ellipsis) }
            }
            item(key = "erreur") {
                AnimatedVisibility(failed, enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()), exit = fadeOut()) {
                    Text("Impossible de lire ce fichier.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
            item(key = "nouveau") {
                Button({ attach(null) }, Modifier.fillMaxWidth().heightIn(min = 56.dp), enabled = !busy) {
                    Icon(Icons.Rounded.Add, null)
                    Text("Nouveau texte avec cette instru", Modifier.padding(start = 8.dp))
                }
            }
            val list = texts.orEmpty().sortedByDescending { it.text.updatedAt }
            if (list.isNotEmpty()) item(key = "titre") {
                Text(
                    "Ou l'attacher à un texte",
                    Modifier.padding(top = 12.dp, start = 4.dp),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(list, key = { it.text.id }) { item ->
                TextCard(item, onClick = { attach(item.text.id) }.takeUnless { busy }, Modifier.animateItem(), maxLines = 3) {
                    if (item.text.instruUri != null) Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MusicNote, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "A déjà une instru : elle sera remplacée",
                            Modifier.padding(start = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

private fun displayName(context: Context, uri: Uri): String? = runCatching {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
}.getOrNull()

/**
 * Un fichier partagé n'est lisible que le temps du partage : copie dans `filesDir/instrus`, rendue en file://.
 * shortcut: la copie reste si le texte est supprimé (une même instru peut servir à plusieurs textes).
 */
private fun copyInstru(context: Context, uri: Uri, name: String): String {
    val dir = File(context.filesDir, "instrus").apply { mkdirs() }
    val safe = name.replace(Regex("""[/\\:*?"<>|]"""), "_")
    val target = File(dir, safe).takeUnless { it.exists() } ?: File(dir, "${System.currentTimeMillis()}_$safe")
    context.contentResolver.openInputStream(uri)!!.use { input -> target.outputStream().use { input.copyTo(it) } }
    return Uri.fromFile(target).toString()
}
