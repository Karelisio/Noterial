package io.karelisio.noterial.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.karelisio.noterial.AppGraph
import io.karelisio.noterial.ui.EmptyState
import io.karelisio.noterial.ui.click
import kotlinx.coroutines.launch

@Composable
fun ArchiveScreen(onOpen: (String) -> Unit, onBack: () -> Unit) {
    val dao = AppGraph.dao
    val items by remember { dao.observeArchive() }.collectAsStateWithLifecycle(null)
    val view = LocalView.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Archives") },
                navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Retour") } },
            )
        },
    ) { padding ->
        val list = items ?: return@Scaffold
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (list.isEmpty()) item(key = "empty") {
                EmptyState(Icons.Outlined.Archive, "Aucune archive", "Les textes archivés quittent la bibliothèque sans être supprimés. Ils t'attendent ici.")
            }
            items(list, key = { it.text.id }) { item ->
                TextCard(item, onClick = { onOpen(item.text.id) }, maxLines = 4, modifier = Modifier.animateItem()) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        TextButton({ view.click(); AppGraph.scope.launch { dao.update(item.text.copy(archivedAt = null)) } }) {
                            Icon(Icons.Outlined.Unarchive, null, Modifier.size(18.dp))
                            Text("Désarchiver", Modifier.padding(start = 6.dp))
                        }
                    }
                }
            }
        }
    }
}
