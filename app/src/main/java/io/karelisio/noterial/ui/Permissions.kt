package io.karelisio.noterial.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.karelisio.noterial.AppGraph

/** Autorisations demandées par l'appli (accueil et Réglages › Autorisations). */
enum class AppPermission(val title: String, val body: String, val icon: ImageVector) {
    NOTIFICATIONS(
        "Notifications",
        "Pour te prévenir si la sauvegarde échoue ou si des textes attendent d'être envoyés depuis longtemps. Rien d'autre.",
        Icons.Rounded.NotificationsActive,
    ),
    MIC(
        "Micro",
        "Pour enregistrer des mémos vocaux sur tes textes : une idée de flow, une mélodie. Le micro ne sert que pendant un enregistrement.",
        Icons.Rounded.Mic,
    ),
    INSTALL(
        "Installer les mises à jour",
        "Noterial n'est pas sur le Play Store : pour installer ses nouvelles versions, Android demande cette autorisation. " +
            "Active « Autoriser depuis cette source », puis reviens.",
        Icons.Rounded.InstallMobile,
    ),
    BATTERY(
        "Batterie sans restriction",
        "Certains téléphones (Honor/MagicOS, Huawei, Xiaomi…) arrêtent les applis en arrière-plan : la sauvegarde de tes textes " +
            "ne partirait plus. Retire Noterial de l'optimisation de la batterie pour qu'elle passe toujours.",
        Icons.Rounded.BatteryChargingFull,
    ),
    ;

    fun granted(context: Context): Boolean = when (this) {
        NOTIFICATIONS -> NotificationManagerCompat.from(context).areNotificationsEnabled() // aussi avant Android 13
        MIC -> context.has(Manifest.permission.RECORD_AUDIO)
        INSTALL -> context.packageManager.canRequestPackageInstalls()
        BATTERY -> context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName)
    }

    /** Autorisation demandée par dialogue (les autres passent par un réglage système). */
    val runtime get() = when (this) {
        NOTIFICATIONS -> if (Build.VERSION.SDK_INT >= 33) Manifest.permission.POST_NOTIFICATIONS else null
        MIC -> Manifest.permission.RECORD_AUDIO
        else -> null
    }
}

private fun Context.has(permission: String) = ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

/** État des autorisations, recalculé à chaque retour dans l'appli (réglage système, dialogue). */
@Stable
class PermissionsState(private val context: Context, private val launch: (String) -> Unit, private val activity: android.app.Activity?) {
    var granted by mutableStateOf(read())
        private set

    fun refresh() {
        granted = read()
    }

    private fun read() = AppPermission.entries.associateWith { it.granted(context) }

    fun request(p: AppPermission) {
        val pkg = "package:${context.packageName}".toUri()
        val runtime = p.runtime
        val intent = when {
            p == AppPermission.INSTALL -> Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, pkg)
            p == AppPermission.BATTERY -> Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, pkg)
            // Avant Android 13, ou permission accordée mais notifications coupées dans les réglages.
            p == AppPermission.NOTIFICATIONS && (runtime == null || context.has(runtime)) -> Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            // Refusée deux fois : Android n'affiche plus le dialogue, seul le réglage de l'appli reste.
            AppGraph.prefs.getBoolean("asked_$runtime", false) && activity?.shouldShowRequestPermissionRationale(runtime!!) == false ->
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkg)
            else -> null
        }
        if (intent != null) {
            runCatching { context.startActivity(intent) }
                .recoverCatching { context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkg)) } // sans écran de réglages (rare) : rien
        } else {
            AppGraph.prefs.edit { putBoolean("asked_$runtime", true) }
            launch(runtime!!)
        }
    }
}

@Composable
fun rememberPermissions(): PermissionsState {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var state: PermissionsState? = null
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { state?.refresh() }
    state = remember { PermissionsState(context, launcher::launch, activity) }
    LifecycleResumeEffect(state) {
        state.refresh()
        onPauseOrDispose {}
    }
    return state
}

/** Forme qui passe de [morph] début à fin selon [progress] (formes MaterialShapes normalisées). */
private class MorphShape(private val morph: Morph, private val progress: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = morph.toPath(progress, Path())
        path.transform(Matrix().apply { scale(size.width, size.height) })
        return Outline.Generic(path)
    }
}

/**
 * Pictogramme dans une forme expressive qui respire (morph [from] ⇄ [to]) et tourne lentement ;
 * une fois [done], la forme s'arrondit en cercle plein et une coche se dessine.
 */
@Composable
fun MorphingBadge(
    icon: ImageVector,
    done: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 160.dp,
    from: RoundedPolygon = MaterialShapes.Cookie9Sided,
    to: RoundedPolygon = MaterialShapes.Sunny,
) {
    val motion = MaterialTheme.motionScheme
    val scheme = MaterialTheme.colorScheme
    // Animations réduites : forme fixe, sans respiration ni rotation.
    val breathe = if (rememberReducedMotion()) null else rememberInfiniteTransition("badge")
    val wave = breathe?.animateFloat(0f, 1f, infiniteRepeatable(tween(2400), RepeatMode.Reverse), "morph")
    val spin = breathe?.animateFloat(0f, 360f, infiniteRepeatable(tween(20_000, easing = LinearEasing)), "spin")
    // 0 = forme vivante, 1 = cercle accordé ; ressort pour l'effet « pop ».
    val settle = remember { Animatable(if (done) 1f else 0f) }
    LaunchedEffect(done) { settle.animateTo(if (done) 1f else 0f, motion.slowSpatialSpec()) }
    val living = remember(from, to) { Morph(from, to) }
    val toCircle = remember(from, to) { Morph(from, MaterialShapes.Circle) }
    val container by animateColorAsState(if (done) scheme.primary else scheme.primaryContainer, motion.defaultEffectsSpec(), label = "badge")
    Box(
        modifier.size(size).semantics { if (done) contentDescription = "Accordée" },
        contentAlignment = Alignment.Center,
    ) {
        val s = settle.value
        val shape = if (s > 0.01f) MorphShape(toCircle, s.coerceIn(0f, 1f)) else MorphShape(living, wave?.value ?: 0f)
        Box(
            Modifier.fillMaxSize()
                .graphicsLayer { rotationZ = (spin?.value ?: 0f) * (1f - s.coerceIn(0f, 1f)); scaleX = 0.92f + 0.08f * s; scaleY = scaleX }
                .background(container, shape),
        )
        AnimatedContent(
            done,
            transitionSpec = { (scaleIn(motion.fastSpatialSpec(), 0.4f) + fadeIn(motion.fastEffectsSpec())) togetherWith fadeOut(motion.fastEffectsSpec()) },
            label = "badgeIcon",
        ) { ok ->
            if (ok) AnimatedCheck(scheme.onPrimary, Modifier.size(size * 0.45f))
            else Icon(icon, null, Modifier.size(size * 0.38f), tint = scheme.onPrimaryContainer)
        }
    }
}

/** Coche qui se dessine d'un trait. */
@Composable
fun AnimatedCheck(color: Color, modifier: Modifier = Modifier) {
    val drawn = remember { Animatable(0f) }
    LaunchedEffect(Unit) { drawn.animateTo(1f, tween(420, delayMillis = 120)) }
    Canvas(modifier) {
        val path = Path().apply {
            moveTo(size.width * 0.16f, size.height * 0.54f)
            lineTo(size.width * 0.40f, size.height * 0.76f)
            lineTo(size.width * 0.86f, size.height * 0.26f)
        }
        val measure = PathMeasure().apply { setPath(path, false) }
        val part = Path().also { measure.getSegment(0f, measure.length * drawn.value, it, true) }
        drawPath(part, color, style = Stroke(size.minDimension * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** Bouton « Autoriser », remplacé par « Accordée » (coche) une fois l'autorisation donnée. */
@Composable
fun PermissionAction(p: AppPermission, granted: Boolean, onRequest: (AppPermission) -> Unit) {
    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        granted,
        transitionSpec = { (scaleIn(motion.defaultSpatialSpec(), 0.8f) + fadeIn(motion.defaultEffectsSpec())) togetherWith fadeOut(motion.fastEffectsSpec()) },
        label = "permAction",
    ) { ok ->
        if (ok) Row(Modifier.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            AnimatedCheck(MaterialTheme.colorScheme.primary, Modifier.size(20.dp))
            Text("Accordée", Modifier.padding(start = 8.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        } else FilledTonalButton({ onRequest(p) }) { Text(if (p.runtime == null) "Ouvrir le réglage" else "Autoriser") }
    }
}

/** Réglages › Autorisations : état actuel de chacune, revérifié au retour dans l'appli. */
@Composable
fun PermissionsScreen(onBack: () -> Unit) {
    val perms = rememberPermissions()
    val scroll = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text("Autorisations") },
                subtitle = { Text("Toutes facultatives : l'appli marche sans") },
                navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Retour") } },
                scrollBehavior = scroll,
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppPermission.entries.forEach { p ->
                val granted = perms.granted.getValue(p)
                Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                    Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.Top) {
                        MorphingBadge(p.icon, granted, size = 52.dp)
                        Column(Modifier.padding(start = 16.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(p.title, style = MaterialTheme.typography.titleMedium)
                            Text(p.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Box(Modifier.padding(top = 8.dp)) { PermissionAction(p, granted, perms::request) }
                        }
                    }
                }
            }
        }
    }
}
