package io.karelisio.noterial.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.components.FilledButton
import androidx.glance.appwidget.components.SquareIconButton
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import io.karelisio.noterial.AppGraph
import io.karelisio.noterial.MainActivity
import io.karelisio.noterial.R
import io.karelisio.noterial.data.LibraryItem
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Extra de [MainActivity] : id du texte à ouvrir dans l'éditeur. */
const val EXTRA_TEXT = "texte"

private const val RECENT = 4
private val TINY = DpSize(48.dp, 48.dp)
private val SMALL = DpSize(110.dp, 48.dp)
private val LARGE = DpSize(200.dp, 150.dp)

/** Widget « Idée rapide » : un bouton seul quand il est petit, le bouton et les derniers textes quand on l'agrandit. */
class IdeaWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Responsive(setOf(TINY, SMALL, LARGE))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val recent = AppGraph.dao.observeRecent(RECENT)
        val initial = recent.first()
        provideContent {
            val texts by recent.collectAsState(initial)
            GlanceTheme { IdeaContent(context, texts) }
        }
    }

    companion object {
        /** Rafraîchit les widgets posés quand les derniers textes changent (débouncé : on écrit à chaque frappe). */
        @OptIn(FlowPreview::class)
        fun observe(context: Context) {
            AppGraph.scope.launch {
                AppGraph.dao.observeRecent(RECENT).drop(1).distinctUntilChanged().debounce(1_500)
                    .collect { IdeaWidget().updateAll(context) }
            }
        }
    }
}

class IdeaWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = IdeaWidget()
}

@Composable
private fun IdeaContent(context: Context, texts: List<LibraryItem>) {
    val size = LocalSize.current
    val idea = actionStartActivity<QuickIdeaActivity>()
    val icon = ImageProvider(R.drawable.ic_widget_idea)
    Box(
        GlanceModifier.fillMaxSize().appWidgetBackground().background(GlanceTheme.colors.widgetBackground)
            .cornerRadius(android.R.dimen.system_app_widget_background_radius).padding(if (size == LARGE) 12.dp else 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        when (size) {
            TINY -> SquareIconButton(icon, "Idée rapide", idea, GlanceModifier.fillMaxSize())
            SMALL -> FilledButton("Idée", idea, GlanceModifier.fillMaxSize(), icon = icon, maxLines = 1)
            else -> Column(GlanceModifier.fillMaxSize()) {
                Row(GlanceModifier.fillMaxWidth().padding(start = 4.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Noterial",
                        GlanceModifier.defaultWeight(),
                        style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 18.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                    FilledButton("Idée rapide", idea, icon = icon, maxLines = 1)
                }
                if (texts.isEmpty()) Box(GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "Ton carnet t'attend : note ta première idée.",
                        style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 14.sp),
                    )
                } else LazyColumn(GlanceModifier.fillMaxSize()) {
                    items(texts, itemId = { it.text.id.hashCode().toLong() }) { TextRow(context, it) }
                }
            }
        }
    }
}

@Composable
private fun TextRow(context: Context, item: LibraryItem) {
    // Nouvelle tâche : l'éditeur s'ouvre au-dessus de la bibliothèque, quel que soit l'état de l'appli.
    val open = Intent(context, MainActivity::class.java).putExtra(EXTRA_TEXT, item.text.id)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    Column(GlanceModifier.fillMaxWidth().padding(bottom = 6.dp)) {
        Column(
            GlanceModifier.fillMaxWidth().background(GlanceTheme.colors.secondaryContainer).cornerRadius(16.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp).clickable(actionStartActivity(open)),
        ) {
            Text(
                item.text.title.ifBlank { "Sans titre" },
                style = TextStyle(color = GlanceTheme.colors.onSecondaryContainer, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                maxLines = 1,
            )
            val excerpt = item.body.trim().replace('\n', ' ')
            if (excerpt.isNotEmpty()) {
                Spacer(GlanceModifier.height(2.dp))
                Text(excerpt.take(120), style = TextStyle(color = GlanceTheme.colors.onSecondaryContainer, fontSize = 12.sp), maxLines = 2)
            }
        }
    }
}
