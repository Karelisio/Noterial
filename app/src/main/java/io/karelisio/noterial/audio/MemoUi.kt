package io.karelisio.noterial.audio

import androidx.compose.runtime.DisposableEffect
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.ui.platform.LocalView
import io.karelisio.noterial.ui.OnChange
import io.karelisio.noterial.ui.click
import io.karelisio.noterial.ui.confirm
import io.karelisio.noterial.ui.reject
import io.karelisio.noterial.ui.rememberReducedMotion
import io.karelisio.noterial.ui.Flat
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

private val MemoDate = DateTimeFormatter.ofPattern("d MMM 'à' HH:mm", Locale.FRENCH)

/** Sous un bloc : panneau d'enregistrement (s'il est ouvert) puis les mémos du bloc. */
@Composable
fun BlockMemos(blockId: String, audio: AudioViewModel, onBeforeRecord: () -> Unit, modifier: Modifier = Modifier) {
    val memos = audio.memos(blockId)
    val motion = MaterialTheme.motionScheme
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        AnimatedVisibility(
            audio.recorderBlock == blockId,
            enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
            exit = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
        ) { Recorder(blockId, audio, onBeforeRecord) }
        memos.forEach { MemoRow(it, audio) }
    }
}

@Composable
private fun Recorder(blockId: String, audio: AudioViewModel, onBeforeRecord: () -> Unit) {
    val context = LocalContext.current
    val recording = audio.recordingSince != 0L
    val motion = MaterialTheme.motionScheme
    var withInstru by rememberSaveable { mutableStateOf(false) }
    var denied by remember { mutableStateOf(false) }
    val view = LocalView.current
    DisposableEffect(recording) { // écran éteint = prise coupée
        view.keepScreenOn = recording
        onDispose { view.keepScreenOn = false }
    }
    OnChange(audio.recordError) { if (it) view.reject() }
    fun start() {
        onBeforeRecord()
        audio.startRecording(blockId, withInstru)
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok -> if (ok) start() else denied = true }

    Surface(
        Modifier.fillMaxWidth().padding(top = 4.dp),
        shape = RoundedCornerShape(24.dp),
        color = if (recording) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        AnimatedContent(
            recording,
            transitionSpec = { fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()) },
            label = "enregistreur",
        ) { rec ->
            Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (rec) {
                    RecordingDot(audio.recordLevel, Modifier.padding(horizontal = 12.dp))
                    Elapsed(audio.recordingSince, Modifier.weight(1f))
                    FilledIconButton(
                        { if (audio.stopRecording()) view.confirm() },
                        Modifier.size(48.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.error),
                    ) { Icon(Icons.Rounded.Stop, "Arrêter l'enregistrement") }
                } else {
                    Column(Modifier.weight(1f).padding(start = 8.dp)) {
                        if (audio.instruUri != null) {
                            FilterChip(
                                withInstru,
                                { view.click(); withInstru = !withInstru },
                                { Text("Avec l'instru") },
                                leadingIcon = { Icon(Icons.Rounded.Headphones, null, Modifier.size(18.dp)) },
                            )
                            if (withInstru) Text("Mets un casque : le micro entendrait l'instru.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Text("Mémo vocal", style = MaterialTheme.typography.titleSmall)
                            if (audio.youTube) Text(
                                "L'instru YouTube ne joue pas pendant la prise : seule une instru en fichier audio peut accompagner un mémo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (audio.recordError) Text("Impossible d'enregistrer : le micro est peut-être déjà utilisé.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    FilledIconButton(
                        {
                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                            if (granted) start() else permission.launch(Manifest.permission.RECORD_AUDIO)
                        },
                        Modifier.size(48.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.error),
                    ) { Icon(Icons.Rounded.Mic, "Enregistrer") }
                    IconButton({ audio.recorderBlock = null }) { Icon(Icons.Rounded.Close, "Fermer") }
                }
            }
        }
    }

    if (denied) AlertDialog(
        onDismissRequest = { denied = false },
        icon = { Icon(Icons.Rounded.MicOff, null) },
        title = { Text("Micro non autorisé") },
        text = { Text("Pour enregistrer un mémo vocal, Noterial a besoin du micro. Les enregistrements restent sur ton téléphone. Tu peux l'autoriser dans les réglages de l'appli.") },
        confirmButton = {
            TextButton({
                denied = false
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)))
            }) { Text("Ouvrir les réglages") }
        },
        dismissButton = { TextButton({ denied = false }) { Text("Plus tard") } },
    )
}

/** Point rouge qui bat doucement et grossit avec la voix. */
@Composable
private fun RecordingDot(level: Float, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val breath = if (reduced) 1f
    else rememberInfiniteTransition(label = "rec").animateFloat(1f, 0.7f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "souffle").value
    val voice by animateFloatAsState(if (reduced) 0f else level.coerceIn(0f, 1f), MaterialTheme.motionScheme.fastEffectsSpec(), label = "voix")
    Box(modifier.size(28.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(16.dp).scale(breath + voice * 0.6f).background(MaterialTheme.colorScheme.error, CircleShape))
    }
}

@Composable
private fun Elapsed(since: Long, modifier: Modifier = Modifier) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(since) {
        while (true) {
            now = System.currentTimeMillis()
            delay(200)
        }
    }
    Column(modifier) {
        Text("Enregistrement…", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onErrorContainer)
        Text(
            formatDuration(now - since),
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
        )
    }
}

@Composable
private fun MemoRow(memo: Memo, audio: AudioViewModel) {
    val playing = audio.memoPlaying == memo.file
    var confirm by remember { mutableStateOf(false) }
    val reduced = rememberReducedMotion()
    Row(Modifier.fillMaxWidth().padding(start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        FilledTonalIconButton({ audio.toggleMemo(memo) }, Modifier.size(40.dp)) {
            Icon(if (playing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, if (playing) "Arrêter le mémo" else "Écouter le mémo")
        }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(
                "Mémo du " + MemoDate.format(Instant.ofEpochMilli(memo.at).atZone(ZoneId.systemDefault())),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (playing) {
                Spacer(Modifier.size(4.dp))
                LinearWavyProgressIndicator({ audio.memoProgress }, Modifier.fillMaxWidth(), amplitude = if (reduced) Flat else WavyProgressIndicatorDefaults.indicatorAmplitude)
            } else {
                Text(formatDuration(memo.durationMs), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        IconButton({ confirm = true }) { Icon(Icons.Outlined.DeleteOutline, "Supprimer le mémo", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        icon = { Icon(Icons.Outlined.DeleteOutline, null) },
        title = { Text("Supprimer ce mémo ?") },
        text = { Text("L'enregistrement sera perdu pour de bon.") },
        confirmButton = {
            TextButton({ confirm = false; audio.deleteMemo(memo) }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Supprimer") }
        },
        dismissButton = { TextButton({ confirm = false }) { Text("Annuler") } },
    )
}
