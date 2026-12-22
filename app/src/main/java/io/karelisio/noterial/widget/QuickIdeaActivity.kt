package io.karelisio.noterial.widget

import androidx.annotation.VisibleForTesting
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.platform.LocalView
import io.karelisio.noterial.ui.confirm
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import io.karelisio.noterial.AppGraph
import io.karelisio.noterial.data.BlockEntity
import io.karelisio.noterial.data.BlockType
import io.karelisio.noterial.data.TextEntity
import io.karelisio.noterial.ui.theme.NoterialTheme
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

/** Saisie « Idée rapide » lancée par le widget : fenêtre transparente, clavier ouvert tout de suite. */
class QuickIdeaActivity : ComponentActivity() {
    @VisibleForTesting internal var field: TextFieldState? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            NoterialTheme {
                val field = rememberTextFieldState().also { field = it }
                QuickIdea(field, onCancel = { this.field = null; finish() }, onClose = ::finish)
            }
        }
    }

    // Bouton, toucher à côté, retour, accueil, écran éteint : l'idée est gardée. Seul « Annuler » la jette.
    override fun onStop() {
        super.onStop()
        if (isChangingConfigurations) return // la rotation garde le champ
        field?.text?.toString()?.takeIf { it.isNotBlank() }?.let {
            saveIdea(it)
            Toast.makeText(this, "Idée rangée dans Vrac", Toast.LENGTH_SHORT).show()
        }
        field = null
        finish()
    }
}

/** L'idée devient un texte du dossier « Vrac », un seul bloc Vrac, titré par sa date. */
private fun saveIdea(idea: String) {
    val now = System.currentTimeMillis()
    val id = UUID.randomUUID().toString()
    val title = "Idée du " + DateTimeFormatter.ofPattern("d MMM 'à' HH:mm", Locale.FRENCH).format(LocalDateTime.now())
    AppGraph.scope.launch {
        AppGraph.dao.save(
            TextEntity(id, title, folder = "Vrac", createdAt = now, updatedAt = now),
            listOf(BlockEntity(UUID.randomUUID().toString(), id, BlockType.VRAC.name, 0, idea.trim())),
        )
    }
}

@Composable
private fun QuickIdea(field: TextFieldState, onCancel: () -> Unit, onClose: () -> Unit) {
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val view = LocalView.current
    val shown = remember { MutableTransitionState(false).apply { targetState = true } }
    val motion = MaterialTheme.motionScheme
    LaunchedEffect(Unit) {
        focus.requestFocus()
        keyboard?.show()
    }
    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(shown, enter = fadeIn(motion.defaultEffectsSpec())) {
            Box(
                Modifier.fillMaxSize().background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.4f))
                    .clickable(remember { MutableInteractionSource() }, null, onClickLabel = "Garder l'idée et fermer", onClick = onClose),
            )
        }
        AnimatedVisibility(
            shown,
            Modifier.align(Alignment.BottomCenter).safeDrawingPadding().imePadding(),
            enter = slideInVertically(motion.defaultSpatialSpec()) { it / 3 } + scaleIn(motion.defaultSpatialSpec(), 0.92f) + fadeIn(motion.defaultEffectsSpec()),
        ) {
            Surface(
                Modifier.padding(16.dp).widthIn(max = 560.dp).fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = 6.dp,
            ) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(Modifier.size(40.dp), shape = MaterialShapes.Cookie6Sided.toShape(), color = MaterialTheme.colorScheme.primaryContainer) {
                            Icon(Icons.Rounded.Lightbulb, null, Modifier.padding(9.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Column {
                            Text("Idée rapide", style = MaterialTheme.typography.headlineSmall)
                            Text("Elle ira dans le dossier Vrac.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    OutlinedTextField(
                        field,
                        Modifier.fillMaxWidth().heightIn(min = 120.dp).focusRequester(focus),
                        placeholder = { Text("Une rime, une punchline, un thème…") },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        lineLimits = TextFieldLineLimits.MultiLine(maxHeightInLines = 8),
                        shape = MaterialTheme.shapes.large,
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
                        TextButton(onCancel) { Text("Annuler") }
                        Button({ view.confirm(); onClose() }, enabled = field.text.isNotBlank()) { Text("Ranger dans Vrac") }
                    }
                }
            }
        }
    }
}
