package io.karelisio.noterial.ui

import androidx.compose.ui.platform.LocalView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MoveToInbox
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.graphics.shapes.RoundedPolygon
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.karelisio.noterial.AppGraph
import io.karelisio.noterial.backup.Backup
import io.karelisio.noterial.backup.GitHubConnectFlow
import io.karelisio.noterial.backup.LocalCopySettings
import io.karelisio.noterial.importer.ColorNoteImportFlow
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

/** Clé SharedPreferences : accueil terminé (ou passé). */
const val ONBOARDED = "onboarded"

private enum class Page(val permission: AppPermission? = null, val optional: Boolean = false) {
    INTRO, NOTIFICATIONS(AppPermission.NOTIFICATIONS), MIC(AppPermission.MIC), INSTALL(AppPermission.INSTALL),
    BATTERY(AppPermission.BATTERY), GITHUB(optional = true), COPY(optional = true), IMPORT(optional = true),
}

/** Accueil du premier lancement : présentation, autorisations (toutes facultatives), puis sauvegarde et import à passer. */
@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val pages = Page.entries
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val perms = rememberPermissions()
    val motion = MaterialTheme.motionScheme
    val backup by Backup.state.collectAsStateWithLifecycle()
    val connectedBefore = remember { Backup.state.value.repo != null } // le flux reste affiché jusqu'à sa dernière étape
    fun go(page: Int) = scope.launch { pager.animateScrollToPage(page, animationSpec = motion.defaultSpatialSpec()) }
    fun finish() {
        AppGraph.prefs.edit { putBoolean(ONBOARDED, true) }
        onDone()
    }
    BackHandler(pager.currentPage > 0) { go(pager.currentPage - 1) }
    val view = LocalView.current
    OnChange(pager.currentPage) { view.tick() }

    Scaffold(
        bottomBar = {
            val page = pages[pager.currentPage]
            val done = when (page) {
                Page.INTRO -> true
                Page.GITHUB -> backup.repo != null
                Page.COPY -> backup.copyFolder != null
                Page.IMPORT -> false
                else -> perms.granted.getValue(page.permission!!)
            }
            val last = pager.currentPage == pages.lastIndex
            Row(
                Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PageIndicator(pages.size, pager.currentPage, Modifier.weight(1f))
                // Libellé selon l'étape : on peut toujours continuer sans accorder ni connecter.
                val label = when {
                    last -> "Commencer"
                    done -> "Suivant"
                    page.optional -> "Passer"
                    else -> "Continuer sans"
                }
                AnimatedContent(
                    done || last,
                    transitionSpec = { fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()) },
                    label = "next",
                ) { primary ->
                    val next: () -> Unit = { if (last) finish() else go(pager.currentPage + 1) }
                    if (primary) Button(next, Modifier.animateContentSize(motion.fastSpatialSpec())) { Text(label) }
                    else TextButton(next, Modifier.animateContentSize(motion.fastSpatialSpec())) { Text(label) }
                }
            }
        },
    ) { padding ->
        HorizontalPager(
            pager,
            Modifier.padding(padding).fillMaxSize(),
            flingBehavior = PagerDefaults.flingBehavior(pager, snapAnimationSpec = motion.defaultSpatialSpec()),
            key = { pages[it].name },
        ) { index ->
            val page = pages[index]
            // Parallaxe : la page qui s'éloigne rétrécit et s'efface.
            Column(
                Modifier.fillMaxSize()
                    .graphicsLayer {
                        val offset = ((pager.currentPage - index) + pager.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                        alpha = 1f - 0.7f * offset; scaleX = 1f - 0.12f * offset; scaleY = scaleX
                    }
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (page) {
                    Page.INTRO -> Hero(
                        Icons.Rounded.EditNote, false, MaterialShapes.Cookie9Sided, MaterialShapes.Flower,
                        "Bienvenue dans Noterial",
                        "Ton carnet pour écrire tes textes de rap. Découpe-les en blocs (couplet, refrain…), trouve des rimes " +
                            "hors ligne, compte tes syllabes. Tout reste sur ton téléphone ; la sauvegarde part, si tu veux, vers " +
                            "ton propre dépôt GitHub privé.",
                    )
                    Page.GITHUB -> {
                        Hero(
                            Icons.Rounded.CloudSync, backup.repo != null, MaterialShapes.Clover4Leaf, MaterialShapes.Puffy,
                            "Sauvegarde sur GitHub", "Facultatif : tes textes partent dans ton dépôt privé, et reviennent sur un nouveau téléphone.",
                            small = true,
                        )
                        if (!connectedBefore) GitHubConnectFlow(onDone = { go(index + 1) }, Modifier.padding(top = 16.dp))
                    }
                    Page.COPY -> {
                        Hero(
                            Icons.Outlined.Folder, backup.copyFolder != null, MaterialShapes.Pill, MaterialShapes.Cookie6Sided,
                            "Copie dans un dossier", "Facultatif : une copie Markdown de tes textes dans un dossier du téléphone, même sans GitHub.",
                            small = true,
                        )
                        Box(Modifier.padding(top = 16.dp)) { LocalCopySettings() }
                    }
                    Page.IMPORT -> {
                        Hero(
                            Icons.Rounded.MoveToInbox, false, MaterialShapes.SoftBurst, MaterialShapes.Cookie12Sided,
                            "Tu viens de ColorNote ?", "Facultatif : récupère tes notes depuis une sauvegarde ColorNote.",
                            small = true,
                        )
                        ColorNoteImportFlow(null, onDone = ::finish)
                    }
                    else -> {
                        val p = page.permission!!
                        val granted = perms.granted.getValue(p)
                        Hero(p.icon, granted, PERMISSION_SHAPES[p.ordinal].first, PERMISSION_SHAPES[p.ordinal].second, p.title, p.body)
                        Spacer(Modifier.height(24.dp))
                        PermissionAction(p, granted, perms::request)
                    }
                }
            }
        }
    }
}

private val PERMISSION_SHAPES
    get() = listOf(
        MaterialShapes.Cookie7Sided to MaterialShapes.Sunny,
        MaterialShapes.Clover8Leaf to MaterialShapes.Cookie9Sided,
        MaterialShapes.Gem to MaterialShapes.SoftBoom,
        MaterialShapes.Cookie12Sided to MaterialShapes.Burst,
    )

@Composable
private fun Hero(
    icon: ImageVector,
    done: Boolean,
    from: RoundedPolygon,
    to: RoundedPolygon,
    title: String,
    body: String,
    small: Boolean = false,
) {
    Spacer(Modifier.height(if (small) 8.dp else 48.dp))
    MorphingBadge(icon, done, size = if (small) 104.dp else 200.dp, from = from, to = to)
    Text(
        title,
        Modifier.padding(top = if (small) 20.dp else 40.dp),
        style = if (small) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
    )
    Text(
        body,
        Modifier.padding(top = 12.dp),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

/** Indicateur de pages : la page courante s'étire en pilule, en ressort. */
@Composable
private fun PageIndicator(count: Int, current: Int, modifier: Modifier = Modifier) {
    val motion = MaterialTheme.motionScheme
    Row(
        modifier.semantics(mergeDescendants = true) { contentDescription = "Page ${current + 1} sur $count" },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { i ->
            val width by animateDpAsState(if (i == current) 24.dp else 8.dp, motion.fastSpatialSpec(), label = "dot")
            val color by animateColorAsState(
                if (i == current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                motion.defaultEffectsSpec(), label = "dotColor",
            )
            Box(Modifier.size(width = width, height = 8.dp).background(color, CircleShape))
        }
        Spacer(Modifier.width(8.dp))
    }
}
