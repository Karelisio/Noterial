package io.karelisio.noterial.importer

import androidx.compose.material3.WavyProgressIndicatorDefaults
import io.karelisio.noterial.ui.Flat
import io.karelisio.noterial.ui.rememberReducedMotion
import androidx.compose.ui.platform.LocalView
import io.karelisio.noterial.ui.OnChange
import io.karelisio.noterial.ui.confirm
import io.karelisio.noterial.ui.reject
import android.content.ContentResolver
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.MoveToInbox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import io.karelisio.noterial.AppGraph
import io.karelisio.noterial.importer.ColorNoteImport.Failure
import io.karelisio.noterial.importer.ColorNoteImport.Reason
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

sealed interface ImportState {
    data object Idle : ImportState
    data object Reading : ImportState
    data class AskPassword(val wrong: Boolean) : ImportState
    data class Writing(val progress: Float) : ImportState
    data class Done(val result: ColorNoteImport.Result) : ImportState
    data class Failed(val message: String) : ImportState
}

class ColorNoteImportViewModel : ViewModel() {
    var state by mutableStateOf<ImportState>(ImportState.Idle)
        private set
    private var data: ByteArray? = null

    fun open(resolver: ContentResolver, uri: Uri) = work {
        data = withContext(Dispatchers.IO) {
            resolver.openInputStream(uri)?.use(ColorNoteImport::read) ?: throw IOException()
        }
        decodeAndSave(ColorNoteImport.DEFAULT_PASSWORD)
    }

    fun unlock(password: String) = work { decodeAndSave(password) }

    fun cancel() {
        data = null
        state = ImportState.Idle
    }

    private suspend fun decodeAndSave(password: String) {
        val notes = try {
            withContext(Dispatchers.Default) { ColorNoteImport.decode(data!!, password) }
        } catch (e: Failure) {
            if (e.reason != Reason.WRONG_PASSWORD) throw e
            state = ImportState.AskPassword(wrong = password != ColorNoteImport.DEFAULT_PASSWORD)
            return
        }
        data = null
        state = ImportState.Writing(0f)
        val result = withContext(Dispatchers.IO) {
            ColorNoteImport.import(AppGraph.dao, notes) { state = ImportState.Writing(it) }
        }
        state = ImportState.Done(result)
    }

    private fun work(block: suspend () -> Unit) {
        viewModelScope.launch {
            state = ImportState.Reading
            try {
                block()
            } catch (e: Failure) {
                data = null
                state = ImportState.Failed(e.message!!)
            } catch (_: IOException) {
                data = null
                state = ImportState.Failed("Impossible de lire ce fichier.")
            } catch (_: SecurityException) {
                data = null
                state = ImportState.Failed("Noterial n'a pas accès à ce fichier : choisis-le depuis l'appli.")
            }
        }
    }
}

/**
 * Import ColorNote réutilisable (Réglages, partage, accueil) : choix du fichier si [uri] est nul,
 * mot de passe maître seulement si « 0000 » échoue, progression puis bilan. [onDone] sur « Terminé ».
 */
@Composable
fun ColorNoteImportFlow(uri: Uri?, onDone: () -> Unit, modifier: Modifier = Modifier) {
    val vm = viewModel { ColorNoteImportViewModel() }
    val resolver = LocalContext.current.contentResolver
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { it?.let { u -> vm.open(resolver, u) } }
    LaunchedEffect(uri) { if (uri != null && vm.state == ImportState.Idle) vm.open(resolver, uri) }
    val choose = { pick.launch(arrayOf("*/*")) } // .backup/.doc : extensions inconnues d'Android
    val view = LocalView.current
    val reduced = rememberReducedMotion()
    OnChange(vm.state::class) {
        when (val s = vm.state) {
            is ImportState.Done -> view.confirm()
            is ImportState.Failed -> view.reject()
            is ImportState.AskPassword -> if (s.wrong) view.reject()
            else -> {}
        }
    }

    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        vm.state,
        modifier.fillMaxWidth(),
        transitionSpec = { (fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), 0.92f)) togetherWith fadeOut(motion.fastEffectsSpec()) },
        contentKey = { it::class }, // la progression ne relance pas la transition
        label = "import",
    ) { s ->
        when (s) {
            ImportState.Idle, is ImportState.AskPassword -> Panel(
                Icons.Rounded.MoveToInbox,
                "Retrouve tes textes ColorNote",
                "Dans ColorNote, « Paramètres › Sauvegarde » crée un fichier .backup (ou .doc). Choisis-le ici : " +
                    "chaque note devient un texte, avec sa couleur et ses dates. Relancer l'import ne crée pas de doublon.",
            ) { Button(choose) { Text("Choisir la sauvegarde") } }
            ImportState.Reading -> Busy("Déchiffrement de la sauvegarde…") { ContainedLoadingIndicator(Modifier.size(72.dp)) }
            is ImportState.Writing -> Busy("Import des textes…") {
                val shown by animateFloatAsState(s.progress, motion.defaultEffectsSpec(), label = "progress")
                LinearWavyProgressIndicator({ shown }, Modifier.fillMaxWidth(0.7f), amplitude = if (reduced) Flat else WavyProgressIndicatorDefaults.indicatorAmplitude)
            }
            is ImportState.Done -> Panel(
                Icons.Rounded.Check,
                s.result.summary().replaceFirstChar { it.uppercase() },
                if (s.result.imported > 0) "Tes textes sont dans la bibliothèque, dans le bloc Vrac." else "Rien de nouveau dans cette sauvegarde.",
            ) { Button(onDone) { Text("Terminé") } }
            is ImportState.Failed -> Panel(Icons.Rounded.ErrorOutline, "Import impossible", s.message, error = true) {
                FilledTonalButton(choose) { Text("Choisir un autre fichier") }
            }
        }
    }
    (vm.state as? ImportState.AskPassword)?.let { PasswordDialog(it.wrong, vm::unlock, vm::cancel) }
}

@Composable
private fun PasswordDialog(wrong: Boolean, onSubmit: (String) -> Unit, onCancel: () -> Unit) {
    val field = remember { TextFieldState() }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val submit = { if (field.text.isNotEmpty()) onSubmit(field.text.toString()) }
    AlertDialog(
        onDismissRequest = onCancel,
        icon = { Icon(Icons.Rounded.Key, null) },
        title = { Text("Mot de passe ColorNote") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Cette sauvegarde est protégée par le mot de passe maître de ColorNote.")
                OutlinedSecureTextField(
                    field,
                    Modifier.fillMaxWidth().focusRequester(focus),
                    label = { Text("Mot de passe") },
                    isError = wrong,
                    supportingText = if (wrong) ({ Text("Mot de passe incorrect.") }) else null,
                    onKeyboardAction = { submit() },
                )
            }
        },
        confirmButton = { TextButton(submit) { Text("Importer") } },
        dismissButton = { TextButton(onCancel) { Text("Annuler") } },
    )
}

@Composable
private fun Panel(icon: ImageVector, title: String, body: String, error: Boolean = false, action: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val scheme = MaterialTheme.colorScheme
        Surface(
            Modifier.size(112.dp),
            shape = (if (error) MaterialShapes.Clover4Leaf else MaterialShapes.Cookie9Sided).toShape(),
            color = if (error) scheme.errorContainer else scheme.primaryContainer,
        ) {
            Icon(icon, null, Modifier.padding(30.dp), tint = if (error) scheme.onErrorContainer else scheme.onPrimaryContainer)
        }
        Text(title, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Column(Modifier.padding(top = 12.dp)) { action() }
    }
}

@Composable
private fun Busy(label: String, indicator: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        indicator()
        Text(label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ColorNoteImportScreen(uri: String?, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text("Importer depuis ColorNote") },
                navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Retour") } },
            )
        },
    ) { padding ->
        ColorNoteImportFlow(uri?.toUri(), onBack, Modifier.padding(padding).verticalScroll(rememberScrollState()))
    }
}
