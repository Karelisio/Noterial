package io.karelisio.noterial.backup

import androidx.annotation.Keep
import androidx.compose.ui.platform.LocalView
import io.karelisio.noterial.ui.OnChange
import io.karelisio.noterial.ui.confirm
import io.karelisio.noterial.ui.reject
import android.content.Intent
import android.text.format.DateUtils
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.automirrored.rounded.MergeType
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import io.karelisio.noterial.AppGraph
import io.karelisio.noterial.ui.SaveStatusChip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException

/** Étapes de la connexion guidée. Gardée par R8 : la navigation retrouve l'enum d'une route par son nom. */
@Keep
enum class ConnectStep(val title: String) {
    REPO("Crée un dépôt privé"),
    TOKEN("Crée un jeton d'accès"),
    PASTE("Colle le jeton"),
    CHOOSE("Choisis le dépôt"),
    RECOVER("Synchronise"),
}

data class RepoItem(val name: String, val private: Boolean)

class GitHubConnectViewModel(start: ConnectStep) : ViewModel() {
    var step by mutableStateOf(start)
    val token = TextFieldState()
    val manual = TextFieldState()
    var repos by mutableStateOf<List<RepoItem>>(emptyList())
    var selected by mutableStateOf<String?>(null)
    var busy by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var done by mutableStateOf(false)

    init {
        // Changer de dépôt : le jeton enregistré sert directement.
        if (start == ConnectStep.CHOOSE) {
            Backup.savedToken()?.let { token.setTextAndPlaceCursorAtEnd(it) }
            checkToken()
        }
    }

    private fun gh() = GitHub(token.text.trim().toString())

    private fun work(block: suspend () -> Unit) {
        if (busy) return
        viewModelScope.launch {
            busy = true
            error = null
            try {
                block()
            } catch (e: GitHubError) {
                error = e.message
            } catch (_: IOException) {
                error = "Impossible de joindre GitHub : vérifie ta connexion."
            } catch (e: Exception) {
                error = e.message ?: "Erreur inattendue."
            } finally {
                busy = false
            }
        }
    }

    fun checkToken() = work {
        if (token.text.isBlank()) throw IllegalStateException("Colle d'abord le jeton.")
        repos = withContext(Dispatchers.IO) { gh().repos() }.map { RepoItem(it.getString("full_name"), it.optBoolean("private")) }
        selected = selected ?: repos.firstOrNull { it.private }?.name
        step = ConnectStep.CHOOSE
    }

    fun connect() = work {
        val name = manual.text.trim().toString().removePrefix("https://github.com/").trim('/').ifEmpty { selected.orEmpty() }
        if (!Regex("[\\w.-]+/[\\w.-]+").matches(name)) throw IllegalStateException("Choisis un dépôt, ou écris-le sous la forme compte/dépôt.")
        val gh = gh()
        withContext(Dispatchers.IO) {
            val r = gh.get("/repos/$name") as JSONObject
            if (!r.optBoolean("private")) throw IllegalStateException("Ce dépôt est public : tout le monde pourrait lire tes textes. Choisis un dépôt privé.")
            val repo = r.getString("full_name")
            Backup.checkWrite(gh, repo, r.getString("default_branch"))
            Backup.connect(token.text.trim().toString(), repo)
        }
        Backup.sendNow() // hors de l'écran : le quitter n'interrompt pas la récupération
        step = ConnectStep.RECOVER
    }

    /** Jeton trop large : il ouvrirait plus que le dépôt des textes s'il fuitait. Null si tout va bien. */
    val tokenWarning
        get() = when {
            !token.text.trim().startsWith("github_pat_") -> "Ce jeton donne accès à tout ton compte GitHub. Mieux vaut un jeton « fine-grained » limité à un seul dépôt (étape 2)."
            repos.count { it.private } > 1 -> "Ce jeton ouvre ${repos.count { it.private }} dépôts privés. Mieux vaut le limiter à celui de tes textes (« Only select repositories »)."
            else -> null
        }
}

/**
 * Connexion guidée à GitHub, réutilisable (Réglages, accueil) : dépôt privé, jeton fine-grained,
 * choix du dépôt vérifié (privé, écriture), puis première synchro. [onDone] une fois connecté.
 */
@Composable
fun GitHubConnectFlow(onDone: () -> Unit, modifier: Modifier = Modifier, start: ConnectStep = ConnectStep.REPO) {
    val vm = viewModel(key = "connect-$start") { GitHubConnectViewModel(start) }
    if (vm.done) {
        val latest by rememberUpdatedState(onDone)
        val view = LocalView.current
        LaunchedEffect(Unit) {
            view.confirm()
            latest()
        }
    }
    val uri = LocalUriHandler.current
    Column(modifier.animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ConnectStep.entries.forEach { s ->
            StepCard(s, vm) {
                when (s) {
                    ConnectStep.REPO -> {
                        Illustrated(Icons.Rounded.Lock, "Sur GitHub, le lien remplit le nom « noterial-textes » et coche « Private ». Garde-le privé, puis touche « Create repository ».")
                        StepActions {
                            Button({ uri.openUri(GitHub.NEW_REPO_URL) }) { LinkLabel("Créer le dépôt") }
                            TextButton({ vm.step = ConnectStep.TOKEN }) { Text("C'est fait") }
                        }
                    }
                    ConnectStep.TOKEN -> {
                        Illustrated(
                            Icons.Rounded.Key,
                            "Le lien prépare un jeton « Noterial » valable un an, avec « Contents » en lecture et écriture.\n" +
                                "Dans « Repository access », choisis « Only select repositories » puis ton dépôt. " +
                                "Touche « Generate token », puis copie le jeton (il commence par github_pat_).",
                        )
                        StepActions {
                            Button({ uri.openUri(GitHub.NEW_TOKEN_URL) }) { LinkLabel("Créer le jeton") }
                            TextButton({ vm.step = ConnectStep.PASTE }) { Text("Je l'ai copié") }
                        }
                    }
                    ConnectStep.PASTE -> PasteStep(vm)
                    ConnectStep.CHOOSE -> ChooseStep(vm)
                    ConnectStep.RECOVER -> RecoverStep(vm)
                }
            }
        }
    }
}

@Composable
private fun StepCard(step: ConnectStep, vm: GitHubConnectViewModel, content: @Composable () -> Unit) {
    val current = vm.step == step
    val done = vm.step.ordinal > step.ordinal
    val container by animateColorAsState(
        if (current) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent,
        MaterialTheme.motionScheme.defaultEffectsSpec(), label = "step",
    )
    Surface(shape = RoundedCornerShape(28.dp), color = container) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth().then(if (done && !vm.busy) Modifier.clickable(onClickLabel = "Revenir à cette étape") { vm.step = step } else Modifier),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val shape = when {
                    done -> MaterialShapes.Circle
                    current -> MaterialShapes.Cookie6Sided
                    else -> MaterialShapes.Circle
                }
                Surface(
                    Modifier.size(40.dp),
                    shape = shape.toShape(),
                    color = when {
                        current -> MaterialTheme.colorScheme.primary
                        done -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (done) Icon(Icons.Rounded.Check, "Terminé", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        else Text(
                            "${step.ordinal + 1}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (current) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    step.title,
                    Modifier.padding(start = 16.dp),
                    style = if (current) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                    color = if (current || done) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AnimatedVisibility(
                current,
                enter = expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
                exit = shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
            ) {
                Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    content()
                    ErrorCard(vm.error)
                }
            }
        }
    }
}

/** Petite illustration (pictogramme dans une forme expressive) et son explication. */
@Composable
private fun Illustrated(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Surface(Modifier.size(56.dp), shape = MaterialShapes.Cookie9Sided.toShape(), color = MaterialTheme.colorScheme.tertiaryContainer) {
            Icon(icon, null, Modifier.padding(15.dp), tint = MaterialTheme.colorScheme.onTertiaryContainer)
        }
        Text(text, Modifier.padding(start = 16.dp).weight(1f), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StepActions(content: @Composable () -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
}

@Composable
private fun LinkLabel(text: String) {
    Text(text)
    Spacer(Modifier.width(8.dp))
    Icon(Icons.AutoMirrored.Rounded.OpenInNew, "S'ouvre dans le navigateur", Modifier.size(18.dp))
}

@Composable
private fun BusyButton(label: String, busy: Boolean, onClick: () -> Unit) {
    Button(onClick, enabled = !busy) {
        if (busy) {
            LoadingIndicator(Modifier.size(24.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(label)
    }
}

@Composable
private fun ErrorCard(error: String?) {
    val view = LocalView.current
    OnChange(error) { if (it != null) view.reject() } // jeton refusé, réseau, dossier perdu… (pas une erreur déjà là à l'ouverture)
    AnimatedVisibility(error != null, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.errorContainer) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.ErrorOutline, null, tint = MaterialTheme.colorScheme.onErrorContainer)
                Text(error.orEmpty(), Modifier.padding(start = 12.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
    }
}

@Composable
private fun PasteStep(vm: GitHubConnectViewModel) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    Illustrated(Icons.Rounded.ContentPaste, "Le jeton reste chiffré sur ce téléphone et ne sert qu'à synchroniser tes textes avec ton dépôt.")
    OutlinedSecureTextField(
        state = vm.token,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Jeton GitHub") },
        placeholder = { Text("github_pat_…") },
        trailingIcon = {
            IconButton({
                scope.launch {
                    clipboard.getClipEntry()?.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text
                        ?.let { vm.token.setTextAndPlaceCursorAtEnd(it.toString().trim()) }
                }
            }) { Icon(Icons.Rounded.ContentPaste, "Coller") }
        },
    )
    BusyButton("Vérifier le jeton", vm.busy) { vm.checkToken() }
}

@Composable
private fun ChooseStep(vm: GitHubConnectViewModel) {
    Illustrated(Icons.Rounded.Inventory2, "Voici les dépôts que ce jeton peut ouvrir. Choisis un dépôt privé : l'appli vérifie qu'elle peut y écrire.")
    vm.tokenWarning?.let {
        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.tertiaryContainer) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LockOpen, null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                Text(it, Modifier.padding(start = 12.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onTertiaryContainer)
            }
        }
    }
    if (vm.repos.isEmpty() && !vm.busy) Text(
        "Aucun dépôt visible avec ce jeton : vérifie « Only select repositories », ou écris le dépôt ci-dessous.",
        style = MaterialTheme.typography.bodyMedium,
    )
    Column {
        vm.repos.forEach { r ->
            Row(
                Modifier.fillMaxWidth().selectable(vm.selected == r.name, role = Role.RadioButton) { vm.selected = r.name; vm.manual.clearText() }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(vm.selected == r.name && vm.manual.text.isEmpty(), null)
                Text(r.name, Modifier.padding(start = 12.dp).weight(1f), style = MaterialTheme.typography.bodyLarge)
                Icon(
                    if (r.private) Icons.Rounded.Lock else Icons.Rounded.Public,
                    if (r.private) "Privé" else "Public",
                    Modifier.size(18.dp),
                    tint = if (r.private) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                )
            }
        }
    }
    OutlinedTextField(
        state = vm.manual,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Ou écris-le : compte/dépôt") },
        lineLimits = TextFieldLineLimits.SingleLine,
    )
    BusyButton("Connecter ce dépôt", vm.busy) { vm.connect() }
}

private fun TextFieldState.clearText() = edit { replace(0, length, "") }

@Composable
private fun RecoverStep(vm: GitHubConnectViewModel) {
    val state by Backup.state.collectAsStateWithLifecycle()
    val finished = !state.sending && state.lastSentAt > 0
    Illustrated(
        Icons.AutoMirrored.Rounded.MergeType,
        "Les textes du dépôt arrivent ici, ceux du téléphone partent là-bas. Rien n'est écrasé : un texte changé des deux côtés est gardé en deux versions.",
    )
    ErrorCard(state.error)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!finished && state.error == null) LoadingIndicator(Modifier.size(32.dp))
        Text(
            when {
                state.error != null -> "Pas terminé"
                finished -> "Tout est synchronisé"
                else -> "Synchro en cours… ${state.progress.orEmpty()}"
            },
            style = MaterialTheme.typography.titleMedium,
        )
    }
    Button({ vm.done = true }) { Text(if (finished) "Terminer" else "Continuer en arrière-plan") }
}

/** Écran plein de la connexion guidée (depuis Réglages › Sauvegarde). */
@Composable
fun GitHubConnectScreen(start: ConnectStep, onBack: () -> Unit) {
    val scroll = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(if (start == ConnectStep.REPO) "Connecter GitHub" else "Changer de dépôt") },
                subtitle = { Text("Ta sauvegarde, dans ton propre dépôt privé") },
                navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Retour") } },
                scrollBehavior = scroll,
            )
        },
    ) { padding ->
        GitHubConnectFlow(onBack, Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp), start)
    }
}

/** Section « Sauvegarde » des Réglages : GitHub et copie locale. */
@Composable
fun BackupSettings(onConnect: (ConnectStep) -> Unit) {
    val state by Backup.state.collectAsStateWithLifecycle()
    var confirmDisconnect by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsLabel("Sauvegarde GitHub")
        SettingsCard {
            Header(
                icon = if (state.repo != null) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                title = state.repo ?: "Pas de dépôt connecté",
                subtitle = when {
                    state.repo == null -> "Tes textes restent sur ce téléphone. Connecte ton dépôt GitHub privé pour les sauvegarder et les retrouver sur un autre."
                    state.sending -> "Synchro en cours… ${state.progress.orEmpty()}"
                    state.lastSentAt == 0L -> "Pas encore synchronisé"
                    else -> "Dernière synchro ${relative(state.lastSentAt)}"
                },
            ) { SaveStatusChip(state.status, Modifier.padding(top = 4.dp).offset(x = (-8).dp)) }
            ErrorCard(state.error)
            AnimatedVisibility(state.conflicts > 0, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.tertiaryContainer) {
                    Row(Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Rounded.MergeType, null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                        Text(
                            "${state.conflicts} conflit${if (state.conflicts > 1) "s" else ""} : la version GitHub a été gardée comme un nouveau texte « (version GitHub du …) ».",
                            Modifier.padding(start = 12.dp).weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        TextButton(Backup::dismissConflicts) { Text("OK") }
                    }
                }
            }
            StepActions {
                if (state.repo == null) {
                    Button({ onConnect(ConnectStep.REPO) }) { Text("Connecter GitHub") }
                } else {
                    if (state.tokenRefused) Button({ onConnect(ConnectStep.PASTE) }) { Text("Remplacer le jeton") }
                    else FilledTonalButton(Backup::sendNow, enabled = !state.sending) { Text("Synchroniser") }
                    OutlinedButton({ onConnect(ConnectStep.CHOOSE) }) { Text("Changer de dépôt") }
                    TextButton({ confirmDisconnect = true }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Déconnecter") }
                }
            }
        }

        SettingsLabel("Copie locale")
        LocalCopySettings()
    }

    if (confirmDisconnect) AlertDialog(
        onDismissRequest = { confirmDisconnect = false },
        icon = { Icon(Icons.Rounded.CloudSync, null) },
        title = { Text("Déconnecter GitHub ?") },
        text = { Text("Tes textes restent sur ce téléphone et le dépôt n'est pas modifié. Le jeton est effacé de l'appli.") },
        confirmButton = {
            TextButton(
                { confirmDisconnect = false; AppGraph.scope.launch { Backup.disconnect() } },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) { Text("Déconnecter") }
        },
        dismissButton = { TextButton({ confirmDisconnect = false }) { Text("Annuler") } },
    )
}

/** Carte « Copie locale » : dossier du téléphone qui reçoit une copie Markdown (Réglages, accueil). */
@Composable
fun LocalCopySettings() {
    val state by Backup.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        val name = DocumentFile.fromTreeUri(context, uri)?.name ?: "Dossier choisi"
        AppGraph.scope.launch { Backup.setCopyFolder(uri.toString(), name) }
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        AppGraph.scope.launch {
            val message = try {
                val n = Backup.importFolder(uri)
                if (n == 0) "Rien de nouveau dans ce dossier." else "$n texte${if (n > 1) "s" else ""} récupéré${if (n > 1) "s" else ""}."
            } catch (e: Exception) {
                e.message ?: "Dossier illisible."
            }
            withContext(Dispatchers.Main) { Toast.makeText(context.applicationContext, message, Toast.LENGTH_LONG).show() }
        }
    }
    SettingsCard {
        Header(
            icon = Icons.Outlined.Folder,
            title = state.copyFolder ?: "Aucun dossier",
            subtitle = when {
                state.copyFolder == null -> "Une copie Markdown de tes textes (et de leurs mémos) dans un dossier du téléphone, même sans GitHub."
                state.lastCopyAt == 0L -> "Copie en préparation…"
                else -> "Copié ${relative(state.lastCopyAt)}"
            },
        )
        ErrorCard(state.copyError)
        StepActions {
            FilledTonalButton({ picker.launch(null) }) { Text(if (state.copyFolder == null) "Choisir un dossier" else "Changer de dossier") }
            if (state.copyFolder != null) TextButton({ AppGraph.scope.launch { Backup.clearCopyFolder() } }) { Text("Arrêter la copie") }
            TextButton({ importer.launch(null) }) { Text("Récupérer depuis un dossier") }
        }
    }
}

private fun relative(at: Long) = DateUtils.getRelativeTimeSpanString(at, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString().lowercase()

@Composable
private fun SettingsLabel(text: String) {
    Text(text, Modifier.padding(start = 8.dp, top = 8.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(
            Modifier.fillMaxWidth().animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) { content() }
    }
}

@Composable
private fun Header(icon: ImageVector, title: String, subtitle: String, trailing: @Composable () -> Unit = {}) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(Modifier.size(48.dp), shape = MaterialShapes.Cookie7Sided.toShape(), color = MaterialTheme.colorScheme.primaryContainer) {
            Icon(icon, null, Modifier.padding(13.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Column(Modifier.padding(start = 16.dp).weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            trailing() // sous le sous-titre : un statut long n'écrase plus le nom du dépôt
        }
    }
}
