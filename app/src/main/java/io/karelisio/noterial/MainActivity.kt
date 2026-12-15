package io.karelisio.noterial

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
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import io.karelisio.noterial.ui.AboutScreen
import io.karelisio.noterial.ui.LocalNavScope
import io.karelisio.noterial.ui.LocalSharedScope
import io.karelisio.noterial.ui.SettingsScreen
import io.karelisio.noterial.ui.editor.EditorScreen
import io.karelisio.noterial.ui.library.LibraryScreen
import io.karelisio.noterial.ui.library.TrashScreen
import io.karelisio.noterial.ui.theme.NoterialTheme
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable data object Library
@Serializable data class Editor(val id: String, val isNew: Boolean = false)
@Serializable data object Trash
@Serializable data object Settings
@Serializable data object About

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { NoterialTheme { NoterialNav() } }
    }
}

@Composable
private fun NoterialNav() {
    val nav = rememberNavController()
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
                startDestination = Library,
                enterTransition = { fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), 0.94f) },
                exitTransition = { fadeOut(motion.fastEffectsSpec()) },
                popEnterTransition = { fadeIn(motion.defaultEffectsSpec()) },
                popExitTransition = { fadeOut(motion.fastEffectsSpec()) + scaleOut(motion.defaultSpatialSpec(), 0.94f) },
            ) {
                screen<Library> { e ->
                    LibraryScreen(
                        onOpen = { e.go(Editor(it)) },
                        onNew = { e.go(Editor(UUID.randomUUID().toString(), isNew = true)) },
                        onTrash = { e.go(Trash) },
                        onSettings = { e.go(Settings) },
                    )
                }
                screen<Editor> { e ->
                    val route = e.toRoute<Editor>()
                    EditorScreen(route.id, route.isNew, onBack = { e.back() })
                }
                screen<Trash> { e -> TrashScreen(onBack = { e.back() }) }
                screen<Settings> { e -> SettingsScreen(onBack = { e.back() }, onAbout = { e.go(About) }) }
                screen<About> { e -> AboutScreen(onBack = { e.back() }) }
            }
        }
    }
}

private inline fun <reified T : Any> NavGraphBuilder.screen(noinline content: @Composable (NavBackStackEntry) -> Unit) =
    composable<T> { CompositionLocalProvider(LocalNavScope provides this) { content(it) } }
