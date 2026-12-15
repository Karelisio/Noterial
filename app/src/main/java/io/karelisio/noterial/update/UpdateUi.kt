package io.karelisio.noterial.update

import androidx.compose.material3.WavyProgressIndicatorDefaults
import io.karelisio.noterial.ui.Flat
import io.karelisio.noterial.ui.rememberReducedMotion
import androidx.compose.ui.platform.LocalView
import io.karelisio.noterial.ui.OnChange
import io.karelisio.noterial.ui.confirm
import io.karelisio.noterial.ui.reject
import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.karelisio.noterial.BuildConfig
import io.karelisio.noterial.ui.MorphingBadge

/** Bottom sheet de mise à jour, au-dessus de tous les écrans ; visible tant qu'une version plus récente est en jeu. */
@Composable
fun UpdateSheet() {
    val state by Updater.state.collectAsStateWithLifecycle()
    val release = state.release ?: return
    val context = LocalContext.current
    val busy by rememberUpdatedState(state is UpdateState.Downloading || state is UpdateState.Installing)
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true, confirmValueChange = { it != SheetValue.Hidden || !busy })
    // Retour du réglage « Installer des applis inconnues » : on reprend l'installation.
    LifecycleResumeEffect(state) {
        (state as? UpdateState.NeedsPermission)?.let { if (context.packageManager.canRequestPackageInstalls()) Updater.install(context, it.release, it.apk) }
        onPauseOrDispose {}
    }
    val motion = MaterialTheme.motionScheme
    val view = LocalView.current
    val reduced = rememberReducedMotion()
    // Fin du téléchargement : validé (installation) ou erreur réseau.
    OnChange(state is UpdateState.Downloading) { downloading ->
        if (!downloading) if (state is UpdateState.Failed) view.reject() else view.confirm()
    }
    ModalBottomSheet(onDismissRequest = { if (!busy) Updater.dismiss() }, sheetState = sheet) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MorphingBadge(Icons.Rounded.SystemUpdate, done = false, size = 64.dp, from = MaterialShapes.Cookie7Sided, to = MaterialShapes.Flower)
                Column(Modifier.padding(start = 16.dp)) {
                    Text("Nouvelle version ${release.version}", style = MaterialTheme.typography.headlineSmall)
                    Text("Tu as la ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (release.notes.isNotBlank()) Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                Changelog(release.notes, Modifier.fillMaxWidth().heightIn(max = 320.dp).verticalScroll(rememberScrollState()).padding(16.dp))
            }
            AnimatedContent(
                state,
                transitionSpec = { (fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), 0.92f)) togetherWith fadeOut(motion.fastEffectsSpec()) },
                contentKey = { it::class }, // la progression ne relance pas la transition
                label = "update",
            ) { s ->
                when (s) {
                    is UpdateState.Downloading -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        val shown by animateFloatAsState(s.progress, motion.defaultEffectsSpec(), label = "download")
                        LinearWavyProgressIndicator({ shown }, Modifier.fillMaxWidth(), amplitude = if (reduced) Flat else WavyProgressIndicatorDefaults.indicatorAmplitude)
                        Text("Téléchargement… ${(s.progress * 100).toInt()} %", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    is UpdateState.Installing -> Row(verticalAlignment = Alignment.CenterVertically) {
                        LoadingIndicator(Modifier.size(40.dp))
                        Text("Installation… confirme si Android te le demande.", Modifier.padding(start = 12.dp), style = MaterialTheme.typography.bodyMedium)
                    }
                    is UpdateState.NeedsPermission -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Pour installer la mise à jour, autorise Noterial à installer des applis (« Autoriser depuis cette source »), puis reviens : l'installation reprend toute seule.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Actions(onLater = Updater::dismiss) {
                            Button({ context.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, "package:${context.packageName}".toUri())) }) {
                                Text("Autoriser")
                            }
                        }
                    }
                    is UpdateState.Failed -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.errorContainer) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.ErrorOutline, null, tint = MaterialTheme.colorScheme.onErrorContainer)
                                Text(s.message, Modifier.padding(start = 12.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                        }
                        Actions(onLater = Updater::dismiss) { Button({ Updater.start(context, release) }) { Text("Réessayer") } }
                    }
                    else -> Actions(onLater = Updater::dismiss) { Button({ Updater.start(context, release) }) { Text("Mettre à jour") } }
                }
            }
        }
    }
}

@Composable
private fun Actions(onLater: () -> Unit, primary: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
        TextButton(onLater) { Text("Plus tard") }
        primary()
    }
}

/** Markdown simple d'une release : titres, listes, gras, code et liens (texte seul). */
@Composable
private fun Changelog(markdown: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        markdown.lines().map { it.trimEnd() }.filter { it.isNotBlank() }.forEach { line ->
            val heading = Regex("^(#{1,6})\\s+(.*)").find(line)
            val bullet = Regex("^(\\s*)[-*+]\\s+(.*)").find(line)
            when {
                heading != null -> Text(
                    inline(heading.groupValues[2]),
                    Modifier.padding(top = 4.dp),
                    style = if (heading.groupValues[1].length <= 2) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                bullet != null -> Row(Modifier.padding(start = (8 + bullet.groupValues[1].length * 4).dp)) {
                    Text("•", Modifier.padding(end = 8.dp), style = MaterialTheme.typography.bodyMedium)
                    Text(inline(bullet.groupValues[2]), style = MaterialTheme.typography.bodyMedium)
                }
                else -> Text(inline(line.trim()), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private val INLINE = Regex("\\*\\*(.+?)\\*\\*|`([^`]+)`|\\[([^]]+)]\\([^)]*\\)")

private fun inline(text: String): AnnotatedString = buildAnnotatedString {
    var at = 0
    for (m in INLINE.findAll(text)) {
        append(text, at, m.range.first)
        val (bold, code, link) = m.destructured
        when {
            bold.isNotEmpty() -> withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(bold) }
            code.isNotEmpty() -> withStyle(SpanStyle(fontFamily = FontFamily.Monospace)) { append(code) }
            else -> append(link)
        }
        at = m.range.last + 1
    }
    append(text, at, text.length)
}

/** Entrée « Rechercher une mise à jour » (À propos) : force la vérification et en dit le résultat. */
@Composable
fun UpdateCheckItem() {
    val state by Updater.state.collectAsStateWithLifecycle()
    val view = LocalView.current
    OnChange(state) { if (it is UpdateState.Failed && it.release == null) view.reject() }
    ListItem(
        onClick = { Updater.check(force = true) },
        leadingContent = { Icon(Icons.Rounded.SystemUpdate, null) },
        supportingContent = {
            Text(
                when (val s = state) {
                    UpdateState.Checking -> "Recherche…"
                    UpdateState.UpToDate -> "Noterial est à jour"
                    is UpdateState.Failed -> if (s.release == null) s.message else "Version ${s.release.version} disponible"
                    else -> s.release?.let { "Version ${it.version} disponible" } ?: "Version installée : ${BuildConfig.VERSION_NAME}"
                },
                color = if (state is UpdateState.Failed && state.release == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        trailingContent = { if (state == UpdateState.Checking) LoadingIndicator(Modifier.size(32.dp)) },
    ) { Text("Rechercher une mise à jour") }
}
