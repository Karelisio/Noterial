package io.karelisio.noterial.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.karelisio.noterial.AppGraph
import io.karelisio.noterial.audio.deleteOrphanMemos
import io.karelisio.noterial.audio.memoDir
import io.karelisio.noterial.data.LibraryItem
import io.karelisio.noterial.ui.EmptyState
import kotlinx.coroutines.launch

private const val DAY = 24L * 3600 * 1000

@Composable
fun TrashScreen(onBack: () -> Unit) {
    val dao = AppGraph.dao
    val items by remember { dao.observeTrash() }.collectAsStateWithLifecycle(null)
    var confirmEmpty by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<LibraryItem?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Corbeille") },
                navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Retour") } },
                actions = { if (!items.isNullOrEmpty()) TextButton({ confirmEmpty = true }) { Text("Vider") } },
            )
        },
    ) { padding ->
        val list = items ?: return@Scaffold
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (list.isEmpty()) {
                item { EmptyState(Icons.Outlined.DeleteOutline, "La corbeille est vide", "Les textes supprimés y restent 30 jours avant de disparaître.") }
            } else item {
                Text(
                    "Les textes sont supprimés définitivement 30 jours après leur mise à la corbeille.",
                    Modifier.padding(4.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(list, key = { it.text.id }) { item ->
                TextCard(item, onClick = null, maxLines = 4, modifier = Modifier.animateItem()) {
                    val left = 30 - (System.currentTimeMillis() - (item.text.deletedAt ?: 0)) / DAY
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (left <= 1) "Supprimé demain" else "Encore $left jours",
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton({ confirmDelete = item }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                            Text("Supprimer")
                        }
                        TextButton({ AppGraph.scope.launch { dao.update(item.text.copy(deletedAt = null, updatedAt = System.currentTimeMillis())) } }) {
                            Icon(Icons.Rounded.Restore, null, Modifier.size(18.dp))
                            Text("Restaurer", Modifier.padding(start = 6.dp))
                        }
                    }
                }
            }
        }
    }

    if (confirmEmpty) ConfirmDialog(
        "Vider la corbeille ?",
        "Tous les textes de la corbeille seront supprimés définitivement.",
        "Vider",
        onDismiss = { confirmEmpty = false },
    ) {
        AppGraph.scope.launch {
            dao.purge(Long.MAX_VALUE)
            deleteOrphanMemos()
        }
    }
    confirmDelete?.let { item ->
        ConfirmDialog(
            "Supprimer définitivement ?",
            "« ${item.text.title.ifBlank { "Sans titre" }} » sera perdu pour de bon.",
            "Supprimer",
            onDismiss = { confirmDelete = null },
        ) {
            AppGraph.scope.launch {
                dao.hardDelete(item.text.id)
                memoDir(item.text.id).deleteRecursively()
            }
        }
    }
}

@Composable
private fun ConfirmDialog(title: String, body: String, action: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.DeleteForever, null) },
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = {
            TextButton({ onConfirm(); onDismiss() }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text(action) }
        },
        dismissButton = { TextButton(onDismiss) { Text("Annuler") } },
    )
}
