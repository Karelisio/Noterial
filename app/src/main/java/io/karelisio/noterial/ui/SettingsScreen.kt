package io.karelisio.noterial.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.karelisio.noterial.backup.BackupSettings
import io.karelisio.noterial.backup.ConnectStep

@Composable
fun SettingsScreen(onBack: () -> Unit, onAbout: () -> Unit, onConnect: (ConnectStep) -> Unit) {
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
                onClick = onAbout,
                supportingContent = { Text("Version, crédits et licences") },
                leadingContent = { Icon(Icons.Outlined.Info, null) },
            ) { Text("À propos") }
        }
    }
}
