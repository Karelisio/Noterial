package io.karelisio.noterial.ui.editor

import androidx.activity.compose.LocalActivity
import io.karelisio.noterial.ui.SaveStatus
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.drop
import androidx.compose.animation.expandVertically
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.isImeVisible
import io.karelisio.noterial.audio.BeatButton
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TimerOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.widthIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.core.net.toUri
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.produceState
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import io.karelisio.noterial.audio.YouTubeMiniPlayer
import io.karelisio.noterial.audio.isYouTube
import io.karelisio.noterial.audio.hasMorphe
import io.karelisio.noterial.audio.openYouTube
import io.karelisio.noterial.audio.formatDuration
import io.karelisio.noterial.audio.instruDisplayName
import io.karelisio.noterial.audio.youTubeLink
import io.karelisio.noterial.rhyme.endWords
import io.karelisio.noterial.rhyme.repeatedEnds
import io.karelisio.noterial.rhyme.rhymePairs
import io.karelisio.noterial.rhyme.usedElsewhere
import io.karelisio.noterial.ui.PREF_REPEATS
import io.karelisio.noterial.ui.confirm
import android.app.Application
import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Highlight
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.core.content.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.karelisio.noterial.AppGraph
import io.karelisio.noterial.audio.AudioViewModel
import io.karelisio.noterial.audio.BlockMemos
import io.karelisio.noterial.audio.InstruBar
import io.karelisio.noterial.audio.PrompterOverlay
import io.karelisio.noterial.ui.PREF_RHYME_BAR
import io.karelisio.noterial.ui.rememberReducedMotion
import io.karelisio.noterial.backup.Backup
import io.karelisio.noterial.data.BlockEntity
import io.karelisio.noterial.data.BlockType
import io.karelisio.noterial.data.blockLabel
import io.karelisio.noterial.markdown.MarkdownCodec
import io.karelisio.noterial.rhyme.Analysis
import io.karelisio.noterial.rhyme.RhymeEngine
import io.karelisio.noterial.ui.SaveStatusChip
import io.karelisio.noterial.ui.RATURE_MS
import io.karelisio.noterial.ui.click
import io.karelisio.noterial.ui.grab
import io.karelisio.noterial.ui.rature
import io.karelisio.noterial.ui.sharedContainer
import io.karelisio.noterial.ui.theme.cardColor
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import sh.calvin.reorderable.ReorderableCollectionItemScope
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

/** Corps des paroles : grand, aéré (interligne 1,6). */
private val LyricsSize = 20.sp
private val LyricsLineHeight = 32.sp
private const val PREF_RHYMES = "surligner_rimes"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditorScreen(id: String, isNew: Boolean, onBack: () -> Unit, onHistory: () -> Unit) {
    val vm = viewModel { EditorViewModel(id) }
    val doc = vm.doc
    val context = LocalContext.current
    val app = context.applicationContext as Application
    val activity = LocalActivity.current
    val audio = viewModel { AudioViewModel(app, id) }
    val instru = doc?.text?.instruUri
    LaunchedEffect(instru) { audio.setInstru(instru) }
    // En quittant l'éditeur (arrière-plan, historique, retour), le son s'arrête : pas de lecture en tâche de fond.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { if (activity?.isChangingConfigurations != true) audio.stopAll() } // une rotation ne coupe rien
    val pickInstru = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        // shortcut: la permission n'est jamais rendue (une même instru peut servir à plusieurs textes) ; plafond Android de 512 fichiers.
        runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        vm.setInstru(uri.toString())
    }
    var prompter by rememberSaveable { mutableStateOf(false) }
    var linkDialog by rememberSaveable { mutableStateOf(false) }
    val keyboard = WindowInsets.isImeVisible
    // Un texte s'ouvre toujours seul ; un bouton affiche ou range tous les outils.
    var tools by rememberSaveable { mutableStateOf(false) }
    val pure = !tools
    val showInstruBar = instru != null && !keyboard && !pure
    val focusManager = LocalFocusManager.current
    var instruHeight by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current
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

    // Rimes : mot touché (bandeau), surlignage mémorisé, analyse du texte hors du thread UI.
    var tapped by remember { mutableStateOf<Pair<String, String>?>(null) } // id du bloc, mot
    var barOpen by remember { mutableStateOf(false) }
    var highlight by remember { mutableStateOf(AppGraph.prefs.getBoolean(PREF_RHYMES, true)) }
    var analysis by remember { mutableStateOf(Analysis()) }
    var settled by remember { mutableStateOf<Map<String, Int>?>(null) } // groupes déjà « allumés »
    var wave by remember { mutableStateOf<RhymeWave?>(null) }
    val placed = remember { HashMap<String, Placed>() }
    val reduced = rememberReducedMotion()
    val contents = doc?.blocks?.associate { it.id to it.content }
    // Répétitions et rimes déjà utilisées : fins de vers des autres textes, lues une fois à l'ouverture.
    val repeatsOn = remember { AppGraph.prefs.getBoolean(PREF_REPEATS, true) }
    val others by produceState<List<Pair<String, Set<String>>>?>(null) {
        if (repeatsOn) value = withContext(Dispatchers.IO) {
            AppGraph.dao.otherBlocks(id).map { it.title.ifBlank { "Sans titre" } to endWords(it.content).toSet() }.filter { it.second.size >= 2 }
        }
    }
    // Instrus des autres textes (menu), lues une fois à l'ouverture : uri → libellé.
    val recentInstrus by produceState<List<Pair<String, String>>>(emptyList()) {
        value = withContext(Dispatchers.IO) {
            AppGraph.dao.recentInstrus(id, 6).map { r ->
                r.uri to if (isYouTube(r.uri)) "YouTube · ${r.title.ifBlank { "Sans titre" }}" else instruDisplayName(context, r.uri.toUri())
            }
        }
    }
    var hints by remember { mutableStateOf<Map<String, List<Hint>>>(emptyMap()) }
    LaunchedEffect(contents, others) {
        contents ?: return@LaunchedEffect
        delay(150) // debounce léger : on analyse quand la frappe marque une pause
        analysis = withContext(Dispatchers.Default) { RhymeEngine.analyze(contents, AppGraph.lexique.phonetizer) }
        if (repeatsOn) hints = withContext(Dispatchers.Default) { repeatHints(contents, others.orEmpty()) }
        if (settled == null) settled = analysis.groups // chargement du texte : rien ne s'allume
    }
    // « La rime s'allume » : après une vraie pause d'écriture (pas au milieu d'un mot), chaque sonorité qui vient d'atteindre deux mots.
    LaunchedEffect(analysis) {
        val before = settled ?: return@LaunchedEffect
        delay(600)
        val fresh = RhymeEngine.newRhymes(before, analysis.groups)
        settled = analysis.groups
        if (fresh.isNotEmpty() && !reduced && highlight && !pure) wave = RhymeWave(fresh) // surlignage coupé : pas de vague
    }
    val groupColors = rhymeColors(analysis.groups)
    val colors = if (highlight && !pure) groupColors else emptyMap()
    val onWord: (String, String?) -> Unit = { blockId, word ->
        if (word != null) tapped = blockId to word
        barOpen = word != null && AppGraph.prefs.getBoolean(PREF_RHYME_BAR, true) // lu au toucher : suit le réglage
    }
    val onTyped: () -> Unit = { keystrokes++; barOpen = false }
    val view = LocalView.current
    val barSpace by animateDpAsState(if (barOpen) 68.dp else 0.dp, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "bandeau")

    LaunchedEffect(vm.focusBlock) {
        val target = vm.focusBlock ?: return@LaunchedEffect
        val i = vm.doc?.blocks?.indexOfFirst { it.id == target } ?: -1
        if (i >= 0) list.animateScrollToItem(i + 1)
    }

    val backup by Backup.state.collectAsStateWithLifecycle()
    val status = when {
        vm.saveFailed -> SaveStatus.UNSAVED
        backup.status == SaveStatus.PENDING && vm.savedAt <= backup.sentUpTo -> SaveStatus.SENT // ce texte-ci est déjà envoyé
        else -> backup.status
    }
    val color = doc?.text?.color ?: 0
    val background = if (color == 0) MaterialTheme.colorScheme.surface else cardColor(color)
    Box {
        Scaffold(
            modifier = Modifier.sharedContainer(if (isNew) "new" else "text-$id", RoundedCornerShape(24.dp)),
            containerColor = background,
            contentWindowInsets = WindowInsets.safeDrawing, // inclut le clavier
            topBar = {
                AnimatedVisibility(
                    !pure,
                    enter = expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
                    exit = shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
                ) {
                    TopAppBar(
                        title = {},
                        navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Retour") } },
                        actions = { SaveStatusChip(status, Modifier.padding(end = 56.dp)) }, // place du bouton des outils
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = background),
                    )
                }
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
                        bottom = padding.calculateBottomPadding() + if (pure) 24.dp else 112.dp + barSpace + if (showInstruBar) instruHeight else 0.dp,
                    ),
                ) {
                    item(key = TITLE) { TitleField(vm, if (pure) 56.dp else 8.dp, onTyped) } // place du bouton des outils
                    items(doc.blocks, key = { it.id }) { block ->
                        ReorderableItem(reorder, key = block.id) { dragging ->
                            BlockItem(block, dragging, vm, audio, instru != null, pure, onTyped, colors, analysis.syllables[block.id], onWord, placed.getOrPut(block.id) { Placed() }, hints[block.id].orEmpty())
                        }
                    }
                    if (doc.blocks.isEmpty()) item(key = "add") {
                        TextButton({ vm.addAfter(null) }) {
                            Icon(Icons.Rounded.Add, null)
                            Text("Ajouter un bloc", Modifier.padding(start = 8.dp))
                        }
                    }
                }
                RhymeWaveOverlay(wave, placed, groupColors, Modifier.fillMaxSize())
                YouTubeMiniPlayer(instru.takeIf { audio.youTubeOpen }, audio, Modifier.padding(padding))

                Column(
                    Modifier.align(Alignment.BottomCenter).padding(bottom = padding.calculateBottomPadding() + 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AnimatedVisibility(
                        visible = barOpen && !pure,
                        enter = slideInVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) { it / 2 } + fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
                        exit = slideOutVertically(MaterialTheme.motionScheme.fastSpatialSpec()) { it / 2 } + fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
                    ) {
                        tapped?.let { (blockId, word) ->
                            RhymeBar(word, onPick = { view.click(); vm.insertWord(blockId, it); barOpen = false }, onClose = { barOpen = false })
                        }
                    }
                    // Clavier ouvert : le bandeau s'efface, l'instru se lance depuis la barre d'outils.
                    AnimatedVisibility(
                        visible = showInstruBar,
                        enter = expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
                        exit = shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
                    ) {
                        val measure = Modifier.onSizeChanged { instruHeight = with(density) { it.height.toDp() + 12.dp } }
                        // YouTube : même bandeau, lu dans le mini-lecteur intégré ; Morphe ou YouTube (plein écran) depuis le menu.
                        val youTube = isYouTube(instru)
                        if (instru != null) InstruBar(
                            audio,
                            bpm = doc.text.bpm,
                            onBpm = vm::setBpm,
                            onReplace = { if (youTube) linkDialog = true else pickInstru.launch(arrayOf("audio/*")) },
                            onRemove = { vm.setInstru(null) },
                            modifier = measure,
                            onOpen = { audio.pause(); openYouTube(context, instru, audio.position); Unit }.takeIf { youTube },
                            openLabel = if (remember { hasMorphe(context) }) "Ouvrir dans Morphe" else "Ouvrir dans YouTube",
                        )
                    }
                    AnimatedVisibility(
                        visible = doc != null && !typing && !pure,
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
                            IconToggleButton(
                                highlight,
                                { on -> view.click(); highlight = on; AppGraph.prefs.edit { putBoolean(PREF_RHYMES, on) } },
                                colors = IconButtonDefaults.iconToggleButtonVibrantColors(),
                            ) { Icon(Icons.Rounded.Highlight, "Surligner les rimes") }
                            AnimatedVisibility(
                                visible = instru != null && keyboard,
                                enter = expandHorizontally(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
                                exit = shrinkHorizontally(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
                            ) {
                                BeatButton(audio, Modifier.padding(horizontal = 4.dp), size = 40.dp)
                            }
                            IconButton({ focusManager.clearFocus(); prompter = true }, enabled = doc?.blocks?.any { it.content.isNotBlank() } == true) {
                                Icon(Icons.Rounded.Slideshow, "Mode prompteur")
                            }
                            EditorMoreMenu(
                                hasInstru = instru != null,
                                onShare = { vm.doc?.let { shareTxt(context, it) } },
                                onHistory = onHistory,
                                onPickInstru = { pickInstru.launch(arrayOf("audio/*")) },
                                onLinkInstru = { linkDialog = true },
                                onRemoveInstru = { vm.setInstru(null) },
                                recent = recentInstrus.filter { it.first != instru }.take(5),
                                onRecent = { vm.setInstru(it) },
                            )
                        }
                    }
                }
            }
        }
        ToolsButton(
            tools,
            playing = audio.playing,
            alert = status == SaveStatus.ERROR || status == SaveStatus.UNSAVED,
            Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.End)).padding(8.dp),
        ) {
            view.click()
            if (!tools && audio.playing) audio.pause() else tools = !tools
        }
        PrompterOverlay(prompter, doc?.blocks.orEmpty(), audio) { prompter = false }
        if (linkDialog) InstruLinkDialog(onDismiss = { linkDialog = false }) { vm.setInstru(it); linkDialog = false }
    }
}

/** Le seul bouton d'un texte ouvert : affiche ou range les outils, ou met en pause l'instru qui joue sans eux. Point rouge : sauvegarde en panne. */
@Composable
private fun ToolsButton(tools: Boolean, playing: Boolean, alert: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val motion = MaterialTheme.motionScheme
    BadgedBox({ if (alert && !tools) Badge(Modifier.semantics { contentDescription = "Problème de sauvegarde" }) }, modifier) {
        FilledTonalIconToggleButton(tools, { onClick() }, shapes = IconButtonDefaults.toggleableShapes()) {
            AnimatedContent(
                when {
                    tools -> Icons.Rounded.Close to "Ranger les outils"
                    playing -> Icons.Rounded.Pause to "Mettre l'instru en pause"
                    else -> Icons.Rounded.Tune to "Afficher les outils"
                },
                transitionSpec = {
                    scaleIn(motion.fastSpatialSpec(), 0.4f) + fadeIn(motion.fastEffectsSpec()) togetherWith scaleOut(motion.fastSpatialSpec(), 0.4f) + fadeOut(motion.fastEffectsSpec())
                },
                label = "outils",
            ) { (icon, label) -> Icon(icon, label) }
        }
    }
}

/** Actions secondaires de l'éditeur, regroupées pour garder la barre d'outils courte. */
@Composable
private fun EditorMoreMenu(
    hasInstru: Boolean,
    onShare: () -> Unit,
    onHistory: () -> Unit,
    onPickInstru: () -> Unit,
    onLinkInstru: () -> Unit,
    onRemoveInstru: () -> Unit,
    recent: List<Pair<String, String>>,
    onRecent: (String) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton({ open = true }) { Icon(Icons.Rounded.MoreVert, "Plus d'options") }
        DropdownMenu(open, { open = false }) {
            DropdownMenuItem(
                { Text(if (hasInstru) "Instru : autre fichier audio" else "Instru : fichier audio") },
                { open = false; onPickInstru() },
                leadingIcon = { Icon(Icons.Rounded.LibraryMusic, null) },
            )
            DropdownMenuItem(
                { Text(if (hasInstru) "Instru : autre lien YouTube" else "Instru : lien YouTube") },
                { open = false; onLinkInstru() },
                leadingIcon = { Icon(Icons.Rounded.SmartDisplay, null) },
            )
            if (hasInstru) DropdownMenuItem({ Text("Retirer l'instru") }, { open = false; onRemoveInstru() }, leadingIcon = { Icon(Icons.Rounded.MusicOff, null) })
            if (recent.isNotEmpty()) {
                HorizontalDivider()
                Text(
                    "Instrus récentes",
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                recent.forEach { (uri, label) ->
                    DropdownMenuItem(
                        { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        { open = false; onRecent(uri) },
                        Modifier.widthIn(max = 280.dp),
                        leadingIcon = { Icon(if (isYouTube(uri)) Icons.Rounded.SmartDisplay else Icons.Rounded.LibraryMusic, null) },
                    )
                }
                HorizontalDivider()
            }
            DropdownMenuItem({ Text("Historique des versions") }, { open = false; onHistory() }, leadingIcon = { Icon(Icons.Rounded.History, null) })
            DropdownMenuItem({ Text("Partager en .txt") }, { open = false; onShare() }, leadingIcon = { Icon(Icons.Rounded.Share, null) })
        }
    }
}

@Composable
private fun TitleField(vm: EditorViewModel, end: Dp, onTyped: () -> Unit) {
    val focus = remember { FocusRequester() }
    if (vm.focusBlock == TITLE) LaunchedEffect(Unit) {
        focus.requestFocus()
        vm.focusBlock = null
    }
    // Ctrl+Z du clavier : le champ change sans passer par inputTransformation.
    LaunchedEffect(vm) { snapshotFlow { vm.title.text.toString() }.drop(1).collect { vm.setTitle(it) } }
    val style = MaterialTheme.typography.headlineLarge.copy(color = MaterialTheme.colorScheme.onSurface)
    BasicTextField(
        state = vm.title,
        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = end, top = 8.dp, bottom = 20.dp).focusRequester(focus),
        // Pas de saut de ligne dans un titre : Entrée passe au premier bloc.
        inputTransformation = {
            val text = asCharSequence().toString()
            if ('\n' in text) {
                replace(0, length, text.replace('\n', ' ').trimEnd())
                vm.focusFirstBlock()
            }
            if (vm.setTitle(asCharSequence().toString())) onTyped()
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
private fun ReorderableCollectionItemScope.BlockItem(
    block: BlockEntity,
    dragging: Boolean,
    vm: EditorViewModel,
    audio: AudioViewModel,
    hasInstru: Boolean,
    pure: Boolean,
    onTyped: () -> Unit,
    rhymes: Map<String, Color>,
    syllables: List<Int>?,
    onWord: (String, String?) -> Unit,
    placed: Placed,
    hints: List<Hint>,
) {
    var striking by remember { mutableStateOf(false) } // rature avant suppression
    val start by animateDpAsState(if (pure) 8.dp else 0.dp, MaterialTheme.motionScheme.defaultEffectsSpec(), label = "marge") // aligné sur le titre
    val elevation by animateDpAsState(if (dragging) 8.dp else 0.dp, label = "drag")
    val view = LocalView.current
    val reduced = rememberReducedMotion()
    val toggle = { view.click(); vm.toggleCollapsed(block.id) }
    val focus = remember { FocusRequester() }
    if (vm.focusBlock == block.id && !block.collapsed) LaunchedEffect(Unit) {
        focus.requestFocus()
        vm.focusBlock = null
    }
    Surface(
        Modifier.rature(striking).padding(vertical = 4.dp),
        shape = if (dragging) RoundedCornerShape(20.dp) else RectangleShape, // l'arrondi rognerait la première lettre
        color = if (dragging) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent,
        shadowElevation = elevation,
    ) {
        Column(Modifier.animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()).padding(bottom = 8.dp)) {
            AnimatedVisibility(
                !pure,
                enter = expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
                exit = shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
            ) { Row(verticalAlignment = Alignment.CenterVertically) {
                TypeLabel(block, vm)
                CueChip(block.cueMs, enabled = hasInstru) { audio.seekTo(it); audio.play() }
                Spacer(Modifier.weight(1f))
                IconButton({}, Modifier.draggableHandle(onDragStarted = { view.grab(); vm.beginDrag() })) {
                    Icon(Icons.Rounded.DragHandle, "Glisser pour déplacer le bloc", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                }
                BlockMenu(block, vm, toggle, onCue = { view.confirm(); vm.setCue(block.id, audio.position) }.takeIf { hasInstru }, onDelete = {
                    striking = true
                    // Va au bout même si l'éditeur est quitté pendant la rature.
                    AppGraph.scope.launch(Dispatchers.Main) {
                        if (!reduced) delay(RATURE_MS)
                        vm.delete(block.id)
                    }
                }) { audio.recorderBlock = block.id }
            } }
            if (block.collapsed) {
                Text(
                    block.content.lineSequence().firstOrNull { it.isNotBlank() } ?: "…",
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClickLabel = "Déplier", onClick = toggle).padding(start = if (pure) 8.dp else Gutter, end = 8.dp),
                    style = lyricsStyle().copy(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                val field = vm.field(block)
                BlockField(
                    field,
                    { if (vm.setContent(block.id, it)) onTyped() },
                    Modifier.padding(start = start, end = 8.dp).focusRequester(focus),
                    rhymes = rhymes,
                    syllables = syllables,
                    gutter = !pure,
                    placed = placed,
                    onCursor = { onWord(block.id, RhymeEngine.wordAt(field.text, it)?.let { r -> field.text.substring(r.first, r.last + 1) }) },
                )
                if (!pure) RepeatHints(hints, Modifier.padding(start = Gutter, end = 8.dp))
                if (!pure || audio.recorderBlock == block.id) { // prise en cours : toujours visible
                    BlockMemos(block.id, audio, onBeforeRecord = vm::ensureSaved, Modifier.padding(start = Gutter, end = 8.dp))
                }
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

/** Repère du bloc dans l'instru (« 0:32 ») : le toucher y fait sauter l'instru. */
@Composable
private fun CueChip(cueMs: Long?, enabled: Boolean, onJump: (Long) -> Unit) {
    val view = LocalView.current
    val motion = MaterialTheme.motionScheme
    // Dernière valeur : la pastille garde son temps pendant sa disparition.
    val last = remember { longArrayOf(0) }.also { l -> cueMs?.let { l[0] = it } }[0]
    AnimatedVisibility(
        cueMs != null,
        enter = scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
        exit = scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
    ) {
        Surface(
            { view.click(); onJump(last) },
            enabled = enabled,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
            Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.PlayArrow, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                Text(
                    formatDuration(last),
                    Modifier.padding(start = 4.dp).semantics { contentDescription = "Aller à ${formatDuration(last)} dans l'instru" },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}

@Composable
private fun BlockMenu(block: BlockEntity, vm: EditorViewModel, onToggle: () -> Unit, onCue: (() -> Unit)?, onDelete: () -> Unit, onRecord: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton({ open = true }) { Icon(Icons.Rounded.MoreVert, "Options du bloc", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) }
        DropdownMenu(open, { open = false }) {
            DropdownMenuItem({ Text("Ajouter un bloc après") }, { open = false; vm.addAfter(block.id) }, leadingIcon = { Icon(Icons.Rounded.Add, null) })
            DropdownMenuItem(
                { Text("Enregistrer un mémo vocal") },
                { open = false; if (block.collapsed) onToggle(); onRecord() },
                leadingIcon = { Icon(Icons.Rounded.Mic, null) },
            )
            if (onCue != null) DropdownMenuItem({ Text("Caler sur l'instru") }, { open = false; onCue() }, leadingIcon = { Icon(Icons.Rounded.Timer, null) })
            if (block.cueMs != null) DropdownMenuItem({ Text("Retirer le repère") }, { open = false; vm.setCue(block.id, null) }, leadingIcon = { Icon(Icons.Rounded.TimerOff, null) })
            if (stanzas(block.content).size > 1) DropdownMenuItem({ Text("Découper aux lignes vides") }, { open = false; vm.split(block.id) }, leadingIcon = { Icon(Icons.Rounded.ContentCut, null) })
            DropdownMenuItem({ Text("Dupliquer") }, { open = false; vm.duplicate(block.id) }, leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) })
            DropdownMenuItem(
                { Text(if (block.collapsed) "Déplier" else "Replier") },
                { open = false; onToggle() },
                leadingIcon = { Icon(if (block.collapsed) Icons.Rounded.UnfoldMore else Icons.Rounded.UnfoldLess, null) },
            )
            DropdownMenuItem(
                { Text("Supprimer", color = MaterialTheme.colorScheme.error) },
                { open = false; onDelete() },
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

/**
 * Champ de saisie d'un bloc : rimes surlignées ([rhymes], mot en minuscules → couleur), syllabes de chaque vers
 * dans la marge, et [onCursor] quand un toucher place le curseur sans changer le texte (un mot touché) :
 * ni la frappe, ni le clavier, ni les flèches ou les poignées ne l'appellent.
 */
@Composable
fun BlockField(
    state: TextFieldState,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = lyricsStyle(),
    rhymes: Map<String, Color> = emptyMap(),
    syllables: List<Int>? = null,
    gutter: Boolean = true,
    placed: Placed? = null,
    onCursor: (Int) -> Unit = {},
) {
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val cursorMoved by rememberUpdatedState(onCursor)
    val scope = rememberCoroutineScope()
    // Ctrl+Z du clavier : le champ change sans passer par inputTransformation.
    val changed by rememberUpdatedState(onChange)
    LaunchedEffect(state) { snapshotFlow { state.text.toString() }.drop(1).collect { changed(it) } }
    BasicTextField(
        state = state,
        // Un appui court (sans glisser) : une image plus tard, le champ a placé le curseur ; texte inchangé = mot touché.
        modifier = modifier.fillMaxWidth().pointerInput(state) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val before = state.text.toString()
                val up = waitForUpOrCancellation(PointerEventPass.Initial) ?: return@awaitEachGesture
                if ((up.position - down.position).getDistance() > viewConfiguration.touchSlop) return@awaitEachGesture
                scope.launch {
                    withFrameNanos {}
                    val selection = state.selection
                    if (selection.collapsed && state.text.toString() == before) cursorMoved(selection.start)
                }
            }
        },
        inputTransformation = { if (!asCharSequence().contentEquals(originalText)) onChange(asCharSequence().toString()) },
        textStyle = textStyle,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        onTextLayout = { layout = it().also { l -> placed?.layout = l } },
        decorator = { inner ->
            Row {
                AnimatedVisibility(
                    gutter,
                    enter = expandHorizontally(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
                    exit = shrinkHorizontally(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
                ) { SyllableGutter(syllables, layout) }
                Box(Modifier.weight(1f).rhymeHighlights(layout, rhymes, textStyle.fontSize).onGloballyPositioned { placed?.coords = it }) {
                    if (state.text.isEmpty()) Text("Écris ici…", style = textStyle, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                    inner()
                }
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

/** Repère sous un bloc : mot répété en fin de vers ([repeat]) ou rime déjà utilisée dans un autre texte. */
data class Hint(val repeat: Boolean, val label: String)

/** Repères de chaque bloc (id → contenu) ; [others] : titre et fins de vers de chaque bloc des autres textes. */
private fun repeatHints(blocks: Map<String, String>, others: List<Pair<String, Set<String>>>): Map<String, List<Hint>> {
    val ph = AppGraph.lexique.phonetizer
    val repeated = repeatedEnds(blocks)
    return blocks.mapValues { (_, text) ->
        endWords(text).distinct().filter { it in repeated }.map { Hint(true, "« $it » ×${repeated[it]} en fin de vers") } +
            usedElsewhere(rhymePairs(text) { RhymeEngine.key(ph.phon(it)) }, others).map { (pair, titles) ->
                Hint(false, "${pair.first} / ${pair.second} · déjà dans ${titles.joinToString { "« $it »" }}")
            }
    }.filterValues { it.isNotEmpty() }
}

@Composable
private fun RepeatHints(hints: List<Hint>, modifier: Modifier = Modifier) {
    val motion = MaterialTheme.motionScheme
    // Derniers repères : ils restent affichés pendant l'animation de sortie.
    val shown = remember { arrayOf(hints) }.also { if (hints.isNotEmpty()) it[0] = hints }[0]
    AnimatedVisibility(
        hints.isNotEmpty(),
        modifier,
        enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
        exit = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
    ) {
        FlowRow(
            Modifier.fillMaxWidth().padding(top = 4.dp).animateContentSize(motion.defaultSpatialSpec()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            shown.forEach { h ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (h.repeat) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = if (h.repeat) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                ) {
                    Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (h.repeat) Icons.Rounded.Repeat else Icons.Rounded.History, null, Modifier.size(14.dp))
                        Text(h.label, Modifier.padding(start = 4.dp), style = MaterialTheme.typography.labelMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

/** Saisie d'un lien YouTube pour l'instru ; validé seulement si c'en est un. */
@Composable
private fun InstruLinkDialog(onDismiss: () -> Unit, onDone: (String) -> Unit) {
    var input by rememberSaveable { mutableStateOf("") }
    val link = input.trim().let { youTubeLink(if (it.startsWith("http")) it else "https://$it") } // « youtu.be/… » tapé à la main
    val view = LocalView.current
    val done = { link?.let { view.confirm(); onDone(it) } }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Instru YouTube") },
        text = {
            OutlinedTextField(
                input,
                { input = it },
                Modifier.fillMaxWidth(),
                label = { Text("Lien YouTube") },
                placeholder = { Text("https://youtu.be/…") },
                supportingText = { Text(if (input.isNotBlank() && link == null) "Ce n'est pas un lien YouTube" else "youtube.com, youtu.be ou music.youtube.com") },
                isError = input.isNotBlank() && link == null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { done() }),
            )
        },
        confirmButton = { TextButton({ done() }, enabled = link != null) { Text("Attacher") } },
        dismissButton = { TextButton(onDismiss) { Text("Annuler") } },
    )
}
