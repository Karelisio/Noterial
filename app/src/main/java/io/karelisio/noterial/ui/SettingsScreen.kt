package io.karelisio.noterial.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MoveToInbox
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.content.edit
import io.karelisio.noterial.AppGraph
import androidx.compose.ui.unit.dp
import io.karelisio.noterial.backup.BackupSettings
import io.karelisio.noterial.backup.ConnectStep

@Composable
fun SettingsScreen(onBack: () -> Unit, onAbout: () -> Unit, onPermissions: () -> Unit, onConnect: (ConnectStep) -> Unit, onImport: (String) -> Unit) {
    // .backup/.doc : extensions inconnues d'Android, d'où */*.
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { it?.let { uri -> onImport(uri.toString()) } }
    Scaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text("Réglages") },
                navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Retour") } },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp)) {
            BackupSettings(onConnect)
            Spacer(Modifier.height(12.dp))
            ListItem(
                onClick = { pick.launch(arrayOf("*/*")) },
                supportingContent = { Text("Fichier .backup ou .doc d'une sauvegarde ColorNote") },
                leadingContent = { Icon(Icons.Outlined.MoveToInbox, null) },
            ) { Text("Importer depuis ColorNote") }
            var haptics by remember { mutableStateOf(AppGraph.prefs.getBoolean(PREF_HAPTICS, true)) }
            val view = LocalView.current
            ListItem(
                checked = haptics,
                onCheckedChange = { on ->
                    haptics = on
                    AppGraph.prefs.edit { putBoolean(PREF_HAPTICS, on) }
                    view.click() // seulement à l'activation : le réglage vient d'être écrit
                },
                supportingContent = { Text("Petits retours au toucher : crans, bascules, validations, erreurs") },
                leadingContent = { Icon(Icons.Outlined.Vibration, null) },
                trailingContent = { Switch(haptics, null) },
            ) { Text("Vibrations de l'interface") }
            var rhymeBar by remember { mutableStateOf(AppGraph.prefs.getBoolean(PREF_RHYME_BAR, true)) }
            ListItem(
                checked = rhymeBar,
                onCheckedChange = { on ->
                    view.click()
                    rhymeBar = on
                    AppGraph.prefs.edit { putBoolean(PREF_RHYME_BAR, on) }
                },
                supportingContent = { Text("Toucher un mot ouvre un bandeau de rimes") },
                leadingContent = { Icon(Icons.Outlined.Lightbulb, null) },
                trailingContent = { Switch(rhymeBar, null) },
            ) { Text("Suggestions de rimes au toucher") }
            var repeats by remember { mutableStateOf(AppGraph.prefs.getBoolean(PREF_REPEATS, true)) }
            ListItem(
                checked = repeats,
                onCheckedChange = { on ->
                    view.click()
                    repeats = on
                    AppGraph.prefs.edit { putBoolean(PREF_REPEATS, on) }
                },
                supportingContent = { Text("Sous chaque bloc : mot répété en fin de vers, rime déjà utilisée dans un autre texte") },
                leadingContent = { Icon(Icons.Outlined.Repeat, null) },
                trailingContent = { Switch(repeats, null) },
            ) { Text("Répétitions et rimes déjà utilisées") }
            ListItem(
                onClick = onPermissions,
                supportingContent = { Text("Notifications, micro, mises à jour, batterie") },
                leadingContent = { Icon(Icons.Outlined.VerifiedUser, null) },
            ) { Text("Autorisations") }
            ListItem(
                onClick = onAbout,
                supportingContent = { Text("Version, crédits et licences") },
                leadingContent = { Icon(Icons.Outlined.Info, null) },
            ) { Text("À propos") }
        }
    }
}
