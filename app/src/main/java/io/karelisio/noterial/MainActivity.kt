package io.karelisio.noterial

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.core.content.IntentCompat
import io.karelisio.noterial.importer.ColorNoteImportScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import io.karelisio.noterial.backup.Backup
import io.karelisio.noterial.backup.ConnectStep
import io.karelisio.noterial.backup.GitHubConnectScreen
import io.karelisio.noterial.ui.editor.EditorViewModel
import io.karelisio.noterial.ui.editor.HistoryScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import io.karelisio.noterial.ui.AboutScreen
import io.karelisio.noterial.ui.ONBOARDED
import io.karelisio.noterial.ui.OnboardingScreen
import io.karelisio.noterial.ui.PermissionsScreen
import io.karelisio.noterial.update.UpdateSheet
import io.karelisio.noterial.update.Updater
import io.karelisio.noterial.ui.LocalNavScope
import io.karelisio.noterial.ui.LocalSharedScope
import io.karelisio.noterial.ui.SettingsScreen
import io.karelisio.noterial.ui.ShareInstruScreen
import io.karelisio.noterial.audio.youTubeLink
import io.karelisio.noterial.ui.editor.EditorScreen
import io.karelisio.noterial.ui.library.LibraryScreen
import io.karelisio.noterial.ui.library.ArchiveScreen
import io.karelisio.noterial.ui.library.TrashScreen
import io.karelisio.noterial.ui.theme.NoterialTheme
import io.karelisio.noterial.widget.EXTRA_TEXT
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable data object Library
@Serializable data class Editor(val id: String, val isNew: Boolean = false)
@Serializable data object Trash
@Serializable data object Archive
@Serializable data object Settings
@Serializable data object About
@Serializable data class BackupConnect(val start: ConnectStep)
@Serializable data class VersionHistory(val id: String)
@Serializable data class ImportColorNote(val uri: String? = null)
@Serializable data class ShareInstru(val source: String)
@Serializable data object Onboarding
@Serializable data object Permissions

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val open = intent.getStringExtra(Backup.EXTRA_OPEN)
        val openText = if (savedInstanceState != null) null else intent.getStringExtra(EXTRA_TEXT) // widget
        // Reçu par Partager ou Ouvrir avec : lien YouTube ou fichier audio (instru), sinon sauvegarde ColorNote.
        // Rien de nouveau à la recréation de l'activité.
        val fresh = savedInstanceState == null
        val stream = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
        val instru = if (!fresh || intent.action != Intent.ACTION_SEND) null else
            intent.getStringExtra(Intent.EXTRA_TEXT)?.let(::youTubeLink)
                ?: stream?.takeIf { intent.type?.startsWith("audio/") == true }?.toString()
        val shared = if (!fresh || instru != null) null else when (intent.action) {
            Intent.ACTION_SEND -> stream
            Intent.ACTION_VIEW -> intent.data
            else -> null
        }
        if (savedInstanceState == null) Updater.check(force = false)
        setContent {
            NoterialTheme {
                NoterialNav(open, shared?.toString(), openText, instru)
                UpdateSheet()
            }
        }
    }
}

@Composable
private fun NoterialNav(open: String?, shared: String?, openText: String?, instru: String?) {
    val nav = rememberNavController()
    // Notification de sauvegarde : ouvre Réglages › Sauvegarde.
    LaunchedEffect(Unit) { if (open == Backup.OPEN_BACKUP) nav.navigate(Settings) }
    LaunchedEffect(Unit) { if (shared != null) nav.navigate(ImportColorNote(shared)) }
    LaunchedEffect(Unit) { if (openText != null) nav.navigate(Editor(openText)) }
    LaunchedEffect(Unit) { if (instru != null) nav.navigate(ShareInstru(instru)) }
    val motion = MaterialTheme.motionScheme
    // Ignore les doubles appuis pendant une transition (l'écran courant n'est plus RESUMED).
    fun NavBackStackEntry.go(route: Any) {
        if (lifecycle.currentState == Lifecycle.State.RESUMED) nav.navigate(route)
    }
    fun NavBackStackEntry.back() {
        if (lifecycle.currentState == Lifecycle.State.RESUMED) nav.popBackStack()
    }
    SharedTransitionLayout {
        CompositionLocalProvider(LocalSharedScope provides this) {
            NavHost(
                nav,
                startDestination = if (AppGraph.prefs.getBoolean(ONBOARDED, false)) Library else Onboarding,
                enterTransition = { fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), 0.94f) },
                exitTransition = { fadeOut(motion.fastEffectsSpec()) },
                popEnterTransition = { fadeIn(motion.defaultEffectsSpec()) },
                popExitTransition = { fadeOut(motion.fastEffectsSpec()) + scaleOut(motion.defaultSpatialSpec(), 0.94f) },
            ) {
                screen<Onboarding> {
                    OnboardingScreen(onDone = { nav.navigate(Library) { popUpTo<Onboarding> { inclusive = true } } })
                }
                screen<Library> { e ->
                    LibraryScreen(
                        onOpen = { e.go(Editor(it)) },
                        onNew = { e.go(Editor(UUID.randomUUID().toString(), isNew = true)) },
                        onTrash = { e.go(Trash) },
                        onArchive = { e.go(Archive) },
                        onSettings = { e.go(Settings) },
                    )
                }
                screen<Editor> { e ->
                    val route = e.toRoute<Editor>()
                    EditorScreen(route.id, route.isNew, onBack = { e.back() }, onHistory = { e.go(VersionHistory(route.id)) })
                }
                screen<Trash> { e -> TrashScreen(onBack = { e.back() }) }
                screen<Archive> { e -> ArchiveScreen(onOpen = { e.go(Editor(it)) }, onBack = { e.back() }) }
                screen<Settings> { e ->
                    // Au retour du sélecteur de fichier, l'écran n'est pas encore RESUMED : navigation directe.
                    SettingsScreen(onBack = { e.back() }, onAbout = { e.go(About) }, onPermissions = { e.go(Permissions) }, onConnect = { e.go(BackupConnect(it)) }, onImport = { nav.navigate(ImportColorNote(it)) })
                }
                screen<ShareInstru> { e ->
                    // Le texte choisi remplace l'écran de partage : le retour mène à la bibliothèque.
                    ShareInstruScreen(e.toRoute<ShareInstru>().source, onOpen = { id -> nav.navigate(Editor(id)) { popUpTo<ShareInstru> { inclusive = true } } }, onBack = { e.back() })
                }
                screen<ImportColorNote> { e -> ColorNoteImportScreen(e.toRoute<ImportColorNote>().uri, onBack = { e.back() }) }
                screen<About> { e -> AboutScreen(onBack = { e.back() }) }
                screen<Permissions> { e -> PermissionsScreen(onBack = { e.back() }) }
                screen<BackupConnect> { e -> GitHubConnectScreen(e.toRoute<BackupConnect>().start, onBack = { e.back() }) }
                screen<VersionHistory> { e ->
                    val id = e.toRoute<VersionHistory>().id
                    // Même ViewModel que l'éditeur dessous : la restauration y passe (et s'annule).
                    val editor = remember(e) { nav.getBackStackEntry<Editor>() }
                    HistoryScreen(id, viewModel(editor) { EditorViewModel(id) }, onBack = { e.back() })
                }
            }
        }
    }
}

private inline fun <reified T : Any> NavGraphBuilder.screen(noinline content: @Composable (NavBackStackEntry) -> Unit) =
    composable<T> { CompositionLocalProvider(LocalNavScope provides this) { content(it) } }
