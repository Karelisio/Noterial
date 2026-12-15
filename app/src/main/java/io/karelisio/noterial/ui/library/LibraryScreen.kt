package io.karelisio.noterial.ui.library

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOff
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatColorReset
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumExtendedFloatingActionButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.karelisio.noterial.data.LibraryItem
import io.karelisio.noterial.data.TextEntity
import io.karelisio.noterial.ui.EmptyState
import io.karelisio.noterial.ui.LocalNavScope
import io.karelisio.noterial.ui.SaveStatus
import io.karelisio.noterial.ui.SaveStatusChip
import io.karelisio.noterial.ui.RATURE_MS
import io.karelisio.noterial.ui.cascade
import io.karelisio.noterial.ui.click
import io.karelisio.noterial.ui.rature
import io.karelisio.noterial.ui.rememberReducedMotion
import io.karelisio.noterial.ui.tick
import io.karelisio.noterial.ui.sharedContainer
import io.karelisio.noterial.ui.theme.cardColor
import io.karelisio.noterial.ui.theme.cardColorNames
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val CardShape = RoundedCornerShape(24.dp)

@Composable
fun LibraryScreen(onOpen: (String) -> Unit, onNew: () -> Unit, onTrash: () -> Unit, onSettings: () -> Unit) {
    val vm = viewModel { LibraryViewModel() }
    val texts by vm.texts.collectAsStateWithLifecycle()
    val folders by vm.folders.collectAsStateWithLifecycle()
    val folder by vm.folder.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val grid = rememberLazyStaggeredGridState()
    val appBar = TopAppBarDefaults.pinnedScrollBehavior()
    var actionsId by remember { mutableStateOf<String?>(null) }
    var moving by remember { mutableStateOf<TextEntity?>(null) }
    var striking by remember { mutableStateOf<String?>(null) } // texte en train d'être raturé
    val reduced = rememberReducedMotion()
    val view = LocalView.current
    // Cascade d'entrée au premier affichage seulement (pas au retour de l'éditeur, ni en faisant défiler).
    var cascaded by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(texts != null) {
        if (texts == null) return@LaunchedEffect
        delay(1000)
        cascaded = true
    }

    // Rature puis corbeille, annulable. La mise à la corbeille part tout de suite dans AppGraph.scope (après le délai
    // de l'animation) : elle a lieu même si l'écran est quitté. La carte reste repliée jusqu'à sa disparition.
    fun trash(t: TextEntity) {
        striking = t.id
        val job = vm.trash(t, if (reduced) 0 else RATURE_MS)
        scope.launch {
            job.join()
            striking = null
            if (snackbar.showSnackbar("Texte mis à la corbeille", "Annuler", withDismissAction = true) == SnackbarResult.ActionPerformed) {
                vm.update(t.copy(deletedAt = null))
            }
        }
    }

    // Le dossier filtré a disparu (son dernier texte a été déplacé) : retour à « Tous ».
    LaunchedEffect(folders) { if (folder != null && folder !in folders) vm.folder.value = null }

    Scaffold(
        modifier = Modifier.nestedScroll(appBar.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Noterial", fontWeight = FontWeight.Black) },
                actions = {
                    SaveStatusChip(SaveStatus.SAVED)
                    SortMenu(vm)
                    OverflowMenu(onTrash, onSettings)
                },
                scrollBehavior = appBar,
            )
        },
        floatingActionButton = {
            MediumExtendedFloatingActionButton(
                text = { Text("Nouveau texte") },
                icon = { Icon(Icons.Rounded.Edit, null) },
                onClick = onNew,
                expanded = grid.firstVisibleItemIndex == 0,
                modifier = Modifier.sharedContainer("new", MaterialTheme.shapes.large),
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Adaptive(160.dp),
            state = grid,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + 112.dp),
            verticalItemSpacing = 12.dp,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "search", span = StaggeredGridItemSpan.FullLine) { LibrarySearch(vm, onOpen) }
            if (folders.isNotEmpty()) item(key = "folders", span = StaggeredGridItemSpan.FullLine) {
                FolderChips(folders, folder) { if (it != folder) view.tick(); vm.folder.value = it }
            }
            val list = texts ?: return@LazyVerticalStaggeredGrid
            if (list.isEmpty()) item(key = "empty", span = StaggeredGridItemSpan.FullLine) {
                if (folder != null) EmptyState(
                    Icons.Outlined.FolderOff,
                    "Rien dans ce dossier",
                    "Ce dossier s'est vidé. Tes autres textes t'attendent ailleurs.",
                    action = { FilledTonalButton({ vm.folder.value = null }) { Text("Voir tous les textes") } },
                ) else EmptyState(
                    Icons.Outlined.EditNote,
                    "Ton carnet est vide",
                    "Une rime, une punchline, un thème : pose ici tes premiers mots.",
                    action = {
                        Button(onNew) {
                            Icon(Icons.Rounded.Edit, null, Modifier.size(18.dp))
                            Text("Écrire mon premier texte", Modifier.padding(start = 8.dp))
                        }
                    },
                )
            }
            val (pinned, others) = list.partition { it.text.pinned }
            if (pinned.isNotEmpty()) {
                item(key = "h-pinned", span = StaggeredGridItemSpan.FullLine) { SectionLabel("Épinglés") }
                itemsIndexed(pinned, key = { _, it -> it.text.id }) { i, it ->
                    TextCard(it, onClick = { onOpen(it.text.id) }, onLongClick = { actionsId = it.text.id }, modifier = Modifier.animateItem().cascade(if (cascaded) -1 else i).rature(striking == it.text.id))
                }
                if (others.isNotEmpty()) item(key = "h-others", span = StaggeredGridItemSpan.FullLine) { SectionLabel("Autres textes") }
            }
            itemsIndexed(others, key = { _, it -> it.text.id }) { i, it ->
                TextCard(it, onClick = { onOpen(it.text.id) }, onLongClick = { actionsId = it.text.id }, modifier = Modifier.animateItem().cascade(if (cascaded) -1 else pinned.size + i).rature(striking == it.text.id))
            }
        }
    }

    texts?.find { it.text.id == actionsId }?.let { item ->
        TextActions(
            item.text,
            onDismiss = { actionsId = null },
            onUpdate = vm::update,
            onMove = { moving = item.text },
            onDelete = { trash(item.text) },
        )
    }
    moving?.let { t ->
        MoveDialog(t.folder, folders, onDismiss = { moving = null }, onMove = { vm.update(t.copy(folder = it)); moving = null })
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        Modifier.padding(start = 4.dp, top = 8.dp),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun SortMenu(vm: LibraryViewModel) {
    val sort by vm.sort.collectAsStateWithLifecycle()
    val view = LocalView.current
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton({ open = true }) { Icon(Icons.AutoMirrored.Rounded.Sort, "Trier") }
        DropdownMenu(open, { open = false }) {
            Sort.entries.forEach { s ->
                DropdownMenuItem(
                    text = { Text(s.label) },
                    onClick = { if (s != sort) view.tick(); vm.setSort(s); open = false },
                    trailingIcon = { if (s == sort) Icon(Icons.Rounded.Check, "Sélectionné") },
                )
            }
        }
    }
}

@Composable
private fun OverflowMenu(onTrash: () -> Unit, onSettings: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton({ open = true }) { Icon(Icons.Rounded.MoreVert, "Plus d'options") }
        DropdownMenu(open, { open = false }) {
            DropdownMenuItem({ Text("Corbeille") }, { open = false; onTrash() }, leadingIcon = { Icon(Icons.Outlined.DeleteOutline, null) })
            DropdownMenuItem({ Text("Réglages") }, { open = false; onSettings() }, leadingIcon = { Icon(Icons.Outlined.Settings, null) })
        }
    }
}

@Composable
private fun LibrarySearch(vm: LibraryViewModel, onOpen: (String) -> Unit) {
    val state = rememberSearchBarState()
    val field = rememberTextFieldState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(field) { snapshotFlow { field.text.toString() }.collect { vm.query.value = it } }
    val input = @Composable {
        SearchBarDefaults.InputField(
            textFieldState = field,
            searchBarState = state,
            onSearch = {},
            placeholder = { Text("Rechercher dans tes textes") },
            leadingIcon = {
                if (state.currentValue == SearchBarValue.Expanded) {
                    IconButton({ scope.launch { state.animateToCollapsed() } }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Fermer la recherche") }
                } else Icon(Icons.Rounded.Search, null)
            },
            trailingIcon = {
                if (field.text.isNotEmpty()) IconButton({ field.clearText() }) { Icon(Icons.Rounded.Close, "Effacer") }
            },
        )
    }
    SearchBar(state, input, Modifier.fillMaxWidth().padding(top = 4.dp))
    ExpandedFullScreenSearchBar(state, input) {
        val results by vm.results.collectAsStateWithLifecycle()
        // Plein écran = autre fenêtre : pas de transition partagée depuis ici.
        CompositionLocalProvider(LocalNavScope provides null) {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when {
                    field.text.isBlank() -> item { EmptyState(Icons.Rounded.Search, "Cherche un mot", "Un titre, une rime, une punchline : la recherche fouille tous tes textes.") }
                    results.isEmpty() -> item {
                        EmptyState(
                            Icons.Outlined.SearchOff,
                            "Aucun texte trouvé",
                            "Rien ne correspond à « ${field.text.trim()} ». Essaie un autre mot, ou juste son début.",
                            action = { FilledTonalButton({ field.clearText() }) { Text("Effacer la recherche") } },
                        )
                    }
                    else -> items(results, key = { it.text.id }) {
                        TextCard(it, maxLines = 4, onClick = {
                            scope.launch {
                                state.animateToCollapsed()
                                onOpen(it.text.id)
                            }
                        })
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderChips(folders: List<String>, selected: String?, onSelect: (String?) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item { FolderChip("Tous", selected == null) { onSelect(null) } }
        items(folders) { f -> FolderChip(f, selected == f) { onSelect(f) } }
    }
}

@Composable
private fun FolderChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = { if (selected) Icon(Icons.Rounded.Check, null, Modifier.size(18.dp)) },
    )
}

/** Carte d'un texte : titre, extrait, dossier. [footer] sert à la corbeille. */
@Composable
fun TextCard(
    item: LibraryItem,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    maxLines: Int = 8,
    footer: @Composable ColumnScope.() -> Unit = {},
) {
    val t = item.text
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "press")
    var m = modifier.sharedContainer("text-${t.id}", CardShape).graphicsLayer { scaleX = scale; scaleY = scale }.clip(CardShape)
    if (onClick != null) {
        m = m.combinedClickable(interaction, ripple(), onLongClickLabel = "Actions", onLongClick = onLongClick, onClick = onClick)
    }
    Surface(m, color = cardColor(t.color), shape = CardShape) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    t.title.ifBlank { "Sans titre" },
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (t.pinned) Icon(Icons.Rounded.PushPin, "Épinglé", Modifier.padding(start = 4.dp).size(16.dp), tint = MaterialTheme.colorScheme.primary)
            }
            val excerpt = item.body.trim()
            if (excerpt.isNotEmpty()) {
                Text(
                    excerpt.take(600),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = maxLines,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (t.folder.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Folder, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(t.folder, Modifier.padding(start = 4.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            footer()
        }
    }
}

@Composable
private fun TextActions(t: TextEntity, onDismiss: () -> Unit, onUpdate: (TextEntity) -> Unit, onMove: () -> Unit, onDelete: () -> Unit) {
    val sheet = rememberBottomSheetState(SheetValue.Hidden)
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    fun closeThen(action: () -> Unit) {
        scope.launch { sheet.hide() }.invokeOnCompletion { onDismiss(); action() }
    }
    ModalBottomSheet(onDismiss, sheetState = sheet) {
        Text(
            t.title.ifBlank { "Sans titre" },
            Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        val itemColors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ListItem(
            onClick = { view.click(); closeThen { onUpdate(t.copy(pinned = !t.pinned)) } },
            leadingContent = { Icon(if (t.pinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin, null) },
            colors = itemColors,
        ) { Text(if (t.pinned) "Désépingler" else "Épingler") }
        ListItem(
            onClick = { closeThen(onMove) },
            supportingContent = { Text(t.folder.ifEmpty { "Sans dossier" }) },
            leadingContent = { Icon(Icons.Outlined.Folder, null) },
            colors = itemColors,
        ) { Text("Déplacer dans un dossier") }
        Text("Couleur", Modifier.padding(start = 24.dp, top = 12.dp, bottom = 8.dp), style = MaterialTheme.typography.labelLarge)
        ColorPicker(t.color) { onUpdate(t.copy(color = it)) }
        ListItem(
            onClick = { closeThen(onDelete) },
            modifier = Modifier.padding(top = 8.dp),
            leadingContent = { Icon(Icons.Outlined.DeleteOutline, null, tint = MaterialTheme.colorScheme.error) },
            colors = itemColors,
        ) { Text("Mettre à la corbeille", color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
private fun ColorPicker(selected: Int, onPick: (Int) -> Unit) {
    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items((0..8).toList()) { i ->
            val isSelected = i == selected
            val ring by animateFloatAsState(if (isSelected) 1f else 0f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "ring")
            Box(
                Modifier
                    .size(44.dp)
                    .graphicsLayer { scaleX = 0.9f + 0.1f * ring; scaleY = scaleX }
                    .clip(CircleShape)
                    .background(cardColor(i))
                    .border(if (isSelected) 3.dp else 1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    .selectable(isSelected, role = Role.RadioButton) { onPick(i) }
                    .semantics { contentDescription = if (i == 0) "Aucune couleur" else cardColorNames[i - 1] },
                contentAlignment = Alignment.Center,
            ) {
                when {
                    isSelected -> Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary)
                    i == 0 -> Icon(Icons.Rounded.FormatColorReset, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun MoveDialog(current: String, folders: List<String>, onDismiss: () -> Unit, onMove: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    val create = { if (name.isNotBlank()) onMove(name.trim()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Déplacer dans…") },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                (listOf("") + folders).forEach { f ->
                    Row(
                        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).selectable(f == current, role = Role.RadioButton) { onMove(f) }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(f == current, null)
                        Text(f.ifEmpty { "Sans dossier" }, Modifier.padding(start = 12.dp))
                    }
                }
                OutlinedTextField(
                    name,
                    { name = it },
                    Modifier.fillMaxWidth().padding(top = 12.dp),
                    label = { Text("Nouveau dossier") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { create() }),
                )
            }
        },
        confirmButton = { TextButton(create, enabled = name.isNotBlank()) { Text("Créer et déplacer") } },
        dismissButton = { TextButton(onDismiss) { Text("Annuler") } },
    )
}
