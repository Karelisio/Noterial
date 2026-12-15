package io.karelisio.noterial.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// Placeholder : les vrais réglages arrivent avec la sauvegarde (jalon 3).
@Composable
fun SettingsScreen(onBack: () -> Unit, onAbout: () -> Unit) {
    Scaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text("Réglages") },
                navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Retour") } },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            ListItem(
                onClick = onAbout,
                supportingContent = { Text("Version, crédits et licences") },
                leadingContent = { Icon(Icons.Outlined.Info, null) },
            ) { Text("À propos") }
            EmptyState(Icons.Outlined.Tune, "Bientôt ici", "Sauvegarde, import et préférences arrivent dans une prochaine version.")
        }
    }
}
