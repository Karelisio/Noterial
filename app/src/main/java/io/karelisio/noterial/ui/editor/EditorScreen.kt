package io.karelisio.noterial.ui.editor

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import io.karelisio.noterial.data.BlockEntity
import io.karelisio.noterial.data.BlockType
import io.karelisio.noterial.data.blockLabel
import io.karelisio.noterial.markdown.MarkdownCodec
import io.karelisio.noterial.ui.SaveStatus
import io.karelisio.noterial.ui.SaveStatusChip
import io.karelisio.noterial.ui.sharedContainer
import io.karelisio.noterial.ui.theme.cardColor
import kotlinx.coroutines.delay
import sh.calvin.reorderable.ReorderableCollectionItemScope
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import java.io.File

/** Corps des paroles : grand, aéré (interligne 1,6). */
private val LyricsSize = 20.sp
private val LyricsLineHeight = 32.sp

@Composable
fun EditorScreen(id: String, isNew: Boolean, onBack: () -> Unit) {
    val vm = viewModel { EditorViewModel(id) }
    val doc = vm.doc
    val context = LocalContext.current
    val dir = LocalLayoutDirection.current
    val list = rememberLazyListState()
    val reorder = rememberReorderableLazyListState(list) { from, to -> vm.move(from.key, to.key) }

    // Les outils s'effacent pendant la frappe et reviennent après une pause ou quand on fait défiler.
    var typing by remember { mutableStateOf(false) }
    var keystrokes by remember { mutableIntStateOf(0) }
    LaunchedEffect(keystrokes) {
        if (keystrokes == 0) return@LaunchedEffect
        typing = true
        delay(1500)
        typing = false
    }
    val dragged by list.interactionSource.collectIsDraggedAsState()
    LaunchedEffect(dragged) { if (dragged) typing = false }
    val onTyped: () -> Unit = { keystrokes++ }

    LaunchedEffect(vm.focusBlock) {
        val target = vm.focusBlock ?: return@LaunchedEffect
        val i = vm.doc?.blocks?.indexOfFirst { it.id == target } ?: -1
        if (i >= 0) list.animateScrollToItem(i + 1)
    }

    val color = doc?.text?.color ?: 0
    val background = if (color == 0) MaterialTheme.colorScheme.surface else cardColor(color)
    Scaffold(
        modifier = Modifier.sharedContainer(if (isNew) "new" else "text-$id", RoundedCornerShape(24.dp)),
        containerColor = background,
        contentWindowInsets = WindowInsets.safeDrawing, // inclut le clavier
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Retour") } },
                actions = { SaveStatusChip(SaveStatus.SAVED) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = background),
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize()) {
            if (doc != null) LazyColumn(
                state = list,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = padding.calculateStartPadding(dir) + 20.dp,
                    end = padding.calculateEndPadding(dir) + 20.dp,
                    top = padding.calculateTopPadding(),
                    bottom = padding.calculateBottomPadding() + 112.dp,
                ),
            ) {
                item(key = TITLE) { TitleField(vm, onTyped) }
                items(doc.blocks, key = { it.id }) { block ->
                    ReorderableItem(reorder, key = block.id) { dragging ->
                        BlockItem(block, dragging, vm, onTyped)
                    }
                }
                if (doc.blocks.isEmpty()) item(key = "add") {
                    TextButton({ vm.addAfter(null) }) {
                        Icon(Icons.Rounded.Add, null)
                        Text("Ajouter un bloc", Modifier.padding(start = 8.dp))
                    }
                }
            }

            AnimatedVisibility(
                visible = doc != null && !typing,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = padding.calculateBottomPadding() + 16.dp),
                enter = slideInVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) { it } + fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
                exit = slideOutVertically(MaterialTheme.motionScheme.fastSpatialSpec()) { it } + fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
            ) {
                HorizontalFloatingToolbar(
                    expanded = true,
                    floatingActionButton = {
                        FloatingToolbarDefaults.VibrantFloatingActionButton({ vm.addAfter(null) }) { Icon(Icons.Rounded.Add, "Ajouter un bloc") }
                    },
                    colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
                ) {
                    IconButton({ vm.undo() }, enabled = vm.canUndo) { Icon(Icons.AutoMirrored.Rounded.Undo, "Annuler") }
                    IconButton({ vm.redo() }, enabled = vm.canRedo) { Icon(Icons.AutoMirrored.Rounded.Redo, "Rétablir") }
                    IconButton({ vm.doc?.let { shareTxt(context, it) } }) { Icon(Icons.Rounded.Share, "Partager en .txt") }
                }
            }
        }
    }
}

@Composable
private fun TitleField(vm: EditorViewModel, onTyped: () -> Unit) {
    val focus = remember { FocusRequester() }
    if (vm.focusBlock == TITLE) LaunchedEffect(Unit) {
        focus.requestFocus()
        vm.focusBlock = null
    }
    val style = MaterialTheme.typography.headlineLarge.copy(color = MaterialTheme.colorScheme.onSurface)
    BasicTextField(
        state = vm.title,
        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 20.dp).focusRequester(focus),
        // Pas de saut de ligne dans un titre : Entrée passe au premier bloc.
        inputTransformation = {
            val text = asCharSequence().toString()
            if ('\n' in text) {
                replace(0, length, text.replace('\n', ' ').trimEnd())
                vm.focusFirstBlock()
            }
            if (!asCharSequence().contentEquals(originalText)) {
                vm.setTitle(asCharSequence().toString())
                onTyped()
            }
        },
        textStyle = style,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        decorator = { inner ->
            Box {
                if (vm.title.text.isEmpty()) Text("Titre", style = style, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                inner()
            }
        },
    )
}

@Composable
private fun ReorderableCollectionItemScope.BlockItem(block: BlockEntity, dragging: Boolean, vm: EditorViewModel, onTyped: () -> Unit) {
    val elevation by animateDpAsState(if (dragging) 8.dp else 0.dp, label = "drag")
    val focus = remember { FocusRequester() }
    if (vm.focusBlock == block.id && !block.collapsed) LaunchedEffect(Unit) {
        focus.requestFocus()
        vm.focusBlock = null
    }
    Surface(
        Modifier.padding(vertical = 4.dp),
        shape = RoundedCornerShape(20.dp),
        color = if (dragging) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent,
        shadowElevation = elevation,
    ) {
        Column(Modifier.animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()).padding(bottom = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TypeLabel(block, vm)
                Spacer(Modifier.weight(1f))
                IconButton({}, Modifier.draggableHandle(onDragStarted = { vm.beginDrag() })) {
                    Icon(Icons.Rounded.DragHandle, "Glisser pour déplacer le bloc", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                }
                BlockMenu(block, vm)
            }
            if (block.collapsed) {
                Text(
                    block.content.lineSequence().firstOrNull { it.isNotBlank() } ?: "…",
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClickLabel = "Déplier") { vm.toggleCollapsed(block.id) }.padding(horizontal = 8.dp),
                    style = lyricsStyle().copy(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                BlockField(vm.field(block), { vm.setContent(block.id, it); onTyped() }, Modifier.padding(horizontal = 8.dp).focusRequester(focus))
            }
        }
    }
}

@Composable
private fun TypeLabel(block: BlockEntity, vm: EditorViewModel) {
    var open by remember { mutableStateOf(false) }
    Box {
        Text(
            blockLabel(block.type).uppercase(),
            Modifier.clip(CircleShape).clickable(onClickLabel = "Changer le type de bloc") { open = true }.padding(horizontal = 8.dp, vertical = 10.dp),
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.5.sp),
            color = MaterialTheme.colorScheme.primary,
        )
        DropdownMenu(open, { open = false }) {
            BlockType.entries.forEach { t ->
                DropdownMenuItem(
                    text = { Text(t.label) },
                    onClick = { vm.setType(block.id, t); open = false },
                    trailingIcon = { if (t.name == block.type) Icon(Icons.Rounded.Check, "Type actuel") },
                )
            }
        }
    }
}

@Composable
private fun BlockMenu(block: BlockEntity, vm: EditorViewModel) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton({ open = true }) { Icon(Icons.Rounded.MoreVert, "Options du bloc", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) }
        DropdownMenu(open, { open = false }) {
            DropdownMenuItem({ Text("Ajouter un bloc après") }, { open = false; vm.addAfter(block.id) }, leadingIcon = { Icon(Icons.Rounded.Add, null) })
            DropdownMenuItem({ Text("Dupliquer") }, { open = false; vm.duplicate(block.id) }, leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) })
            DropdownMenuItem(
                { Text(if (block.collapsed) "Déplier" else "Replier") },
                { open = false; vm.toggleCollapsed(block.id) },
                leadingIcon = { Icon(if (block.collapsed) Icons.Rounded.UnfoldMore else Icons.Rounded.UnfoldLess, null) },
            )
            DropdownMenuItem(
                { Text("Supprimer", color = MaterialTheme.colorScheme.error) },
                { open = false; vm.delete(block.id) },
                leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = MaterialTheme.colorScheme.error) },
            )
        }
    }
}

@Composable
private fun lyricsStyle() = MaterialTheme.typography.bodyLarge.copy(
    fontSize = LyricsSize,
    lineHeight = LyricsLineHeight,
    color = MaterialTheme.colorScheme.onSurface,
)

/** Champ de saisie d'un bloc, isolé pour être décoré plus tard (rimes, syllabes en marge). */
@Composable
fun BlockField(state: TextFieldState, onChange: (String) -> Unit, modifier: Modifier = Modifier, textStyle: TextStyle = lyricsStyle()) {
    BasicTextField(
        state = state,
        modifier = modifier.fillMaxWidth(),
        // Appelé pour les frappes seulement (pas pour annuler/rétablir, qui modifient l'état directement).
        inputTransformation = { if (!asCharSequence().contentEquals(originalText)) onChange(asCharSequence().toString()) },
        textStyle = textStyle,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        decorator = { inner ->
            Box {
                if (state.text.isEmpty()) Text("Écris ici…", style = textStyle, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                inner()
            }
        },
    )
}

/** Partage un vrai fichier .txt (FileProvider) : titre puis blocs sous leur libellé. */
private fun shareTxt(context: Context, doc: Doc) {
    val name = doc.text.title.trim().replace(Regex("""[\\/:*?"<>|\n\r]"""), "_").take(60).ifEmpty { "texte" }
    val file = File(context.cacheDir, "partage").apply { mkdirs() }.resolve("$name.txt")
    file.writeText(MarkdownCodec.toPlainText(doc.text, doc.blocks))
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_STREAM, uri)
        .putExtra(Intent.EXTRA_TITLE, "$name.txt")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    send.clipData = ClipData.newRawUri(name, uri)
    context.startActivity(Intent.createChooser(send, "Partager le texte"))
}
