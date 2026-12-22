package io.karelisio.noterial.audio

import android.media.AudioManager
import android.media.AudioRecordingConfiguration
import android.widget.Toast
import io.karelisio.noterial.backup.Backup
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Looper
import android.provider.OpenableColumns
import android.webkit.WebView
import androidx.annotation.OptIn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.PlayerMessage
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.audio.MediaCodecAudioRenderer
import androidx.media3.exoplayer.audio.TeeAudioProcessor
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.session.MediaSession
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Audio de l'éditeur du texte [textId] : instru (ExoPlayer, ou lecteur YouTube intégré piloté en JavaScript), mémos vocaux (MediaRecorder / MediaPlayer).
 * L'instru en fichier continue écran verrouillé ([InstruService]) tant que l'éditeur est ouvert ; le reste s'arrête en arrière-plan ([stopAll]).
 */
@OptIn(UnstableApi::class)
class AudioViewModel(app: Application, private val textId: String) : AndroidViewModel(app) {
    val meter = BeatMeter()

    // Un seul moteur de rendu, audio : le Tee mesure le volume avant le changement de vitesse (hauteur conservée).
    private val player = ExoPlayer.Builder(app) { handler, _, audioListener, _, _ ->
        val sink = DefaultAudioSink.Builder(app).setAudioProcessors(arrayOf(TeeAudioProcessor(meter))).build()
        arrayOf(MediaCodecAudioRenderer(app, MediaCodecSelector.DEFAULT, handler, audioListener, sink))
    }
        .setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build(), true)
        .setHandleAudioBecomingNoisy(true) // casque débranché : pause
        .build()
    private var session: MediaSession? = null

    var instruUri by mutableStateOf<String?>(null) // fichier audio seulement
        private set
    var youTube by mutableStateOf(false) // instru YouTube : ni ExoPlayer, ni mémo « avec l'instru », ni prompteur
        private set
    var youTubeOpen by mutableStateOf(false) // mini-lecteur affiché
        private set
    private var link: String? = null
    private var web: WebView? = null
    private var pendingSeek: Long? = null // saut demandé avant que le lecteur YouTube soit prêt
    var instruName by mutableStateOf("")
        private set
    var playing by mutableStateOf(false)
        private set
    var ready by mutableStateOf(false)
        private set
    var error by mutableStateOf(false)
        private set
    var duration by mutableLongStateOf(0)
        private set
    var position by mutableLongStateOf(0)
        private set
    var loop by mutableStateOf(AbLoop())
        private set
    var repeat by mutableStateOf(true)
        private set
    var speed by mutableFloatStateOf(1f)
        private set

    private var loopMessage: PlayerMessage? = null

    // Mémos : nom de fichier → durée (ms), pour tout le texte.
    private var memoFiles by mutableStateOf<Map<String, Long>>(emptyMap())
    var recorderBlock by mutableStateOf<String?>(null) // bloc dont le panneau d'enregistrement est ouvert
    var recordingSince by mutableLongStateOf(0) // 0 = pas d'enregistrement en cours
        private set
    var recordLevel by mutableFloatStateOf(0f)
        private set
    var recordError by mutableStateOf(false)
        private set
    private var recorder: MediaRecorder? = null
    private var recordFile: File? = null // prise en cours, dans le cache
    private var recordTarget: File? = null // place définitive, une fois la prise terminée
    private var instruForRecording = false

    var memoPlaying by mutableStateOf<File?>(null)
        private set
    var memoProgress by mutableFloatStateOf(0f)
        private set
    private var memoPlayer: MediaPlayer? = null

    init {
        player.repeatMode = Player.REPEAT_MODE_ONE
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                playing = isPlaying
                if (isPlaying) meter.resume() else meter.pause()
            }

            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) { // reste vrai pendant les mises en mémoire des sauts (boucle A-B)
                    ready = true
                    duration = player.duration.coerceAtLeast(0)
                    error = false
                }
            }

            override fun onPlayerError(e: PlaybackException) {
                error = true
            }
        })
        viewModelScope.launch {
            refreshMemos()
            // Horloge de l'interface : position, avancement du mémo, niveau du micro.
            while (isActive) {
                if (youTube) pollYouTube() else position = player.currentPosition
                memoPlayer?.let { if (it.duration > 0) memoProgress = it.currentPosition / it.duration.toFloat() }
                recorder?.let { recordLevel = it.maxAmplitude / 32767f }
                delay(if (playing || memoPlaying != null || recorder != null) 33 else 250)
            }
        }
    }

    // ── Instru ────────────────────────────────────────────────────────────────

    /** Charge l'instru du texte (appelé quand le texte est chargé ou que son instru change). */
    fun setInstru(value: String?) {
        if (value == link) return
        link = value
        youTube = isYouTube(value)
        youTubeOpen = false
        val uri = value.takeUnless { youTube }
        instruUri = uri
        applyLoop(AbLoop())
        error = false
        ready = false
        duration = 0
        position = 0
        player.stop()
        player.clearMediaItems()
        instruName = if (youTube) "Instru YouTube" else uri?.let { instruDisplayName(getApplication(), it.toUri()) }.orEmpty()
        if (uri == null) return
        player.setMediaItem(MediaItem.Builder().setUri(uri).setMediaMetadata(MediaMetadata.Builder().setTitle(instruName).setArtist("Noterial").build()).build())
        player.prepare()
    }

    /** Lecture/pause ; l'instru YouTube s'ouvre d'abord dans le mini-lecteur (lecture automatique). */
    fun togglePlay() = when {
        youTube && !youTubeOpen -> { youTubeOpen = true }
        playing -> pause()
        else -> play()
    }

    fun play() {
        if (youTube) return js("player.playVideo()") // lecteur fermé : rien (prompteur)
        if (instruUri == null) return
        stopMemo()
        startSession()
        if (player.playbackState == Player.STATE_ENDED) player.seekTo(loop.a ?: 0)
        if (player.playbackState == Player.STATE_IDLE) player.prepare() // après une erreur : on réessaie
        player.play()
    }

    fun pause() = if (youTube) js("player.pauseVideo()") else player.pause()

    /** Saut dans l'instru ; YouTube fermé ou pas encore prêt : ouvre le mini-lecteur et saute dès qu'il l'est. */
    fun seekTo(ms: Long) {
        if (youTube) {
            if (!ready) {
                pendingSeek = ms
                youTubeOpen = true
                return
            }
            js("player.seekTo(${ms / 1000.0}, true)")
            position = ms
            return
        }
        player.seekTo(ms.coerceIn(0, duration))
        position = player.currentPosition
    }

    fun toggleRepeat() {
        repeat = !repeat
        player.repeatMode = if (repeat) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
    }

    fun changeSpeed(value: Float) {
        speed = snapSpeed(value)
        if (youTube) return js("player.setPlaybackRate($speed)") // YouTube arrondit à ses crans, relus par l'horloge
        meter.speed = speed
        player.playbackParameters = PlaybackParameters(speed) // hauteur 1 : seule la vitesse change
    }

    /** Pose A, puis B (et repart de A), puis efface : à la position de lecture, ou à [ms] (appui long sur la barre). */
    fun nextLoopStep(ms: Long = if (youTube) position else player.currentPosition) {
        applyLoop(loop.next(ms.coerceIn(0, duration)))
        loop.a?.takeIf { loop.active }?.let(::seekTo)
    }

    private fun applyLoop(value: AbLoop) {
        loop = value
        loopMessage?.cancel()
        loopMessage = null
        val (a, b) = value
        if (a == null || b == null || youTube) return // YouTube : boucle tenue par l'horloge
        // Message rejoué à chaque passage en B (exécuté sur le fil principal) : retour en A.
        loopMessage = player.createMessage { _, _ -> player.seekTo(a) }
            .setLooper(Looper.getMainLooper())
            .setPosition(b)
            .setDeleteAfterDelivery(false)
            .send()
    }

    // ── YouTube (IFrame API dans la WebView du mini-lecteur) ─────────────────

    /** Le mini-lecteur donne sa WebView à sa création, null à sa disparition. */
    fun attachYouTube(view: WebView?) {
        web = view
        if (view == null) {
            ready = false
            playing = false
        }
    }

    fun closeYouTube() {
        youTubeOpen = false
    }

    private fun js(code: String) {
        web?.evaluateJavascript("if (player && player.seekTo) { $code }", null)
    }

    /** Lit position, durée, état et vitesse ; tient la boucle A-B et la répétition. */
    private fun pollYouTube() {
        web?.evaluateJavascript("player && player.getDuration ? [player.getCurrentTime(), player.getDuration(), player.getPlayerState(), player.getPlaybackRate()].join() : ''") { result ->
            val v = result.trim('"').split(',').mapNotNull { it.toDoubleOrNull() }
            if (v.size < 4 || v[1] <= 0 || web == null) return@evaluateJavascript
            val state = v[2].toInt()
            position = (v[0] * 1000).toLong()
            duration = (v[1] * 1000).toLong()
            playing = state == 1
            if (!ready) { // nouveau lecteur : vitesse choisie et saut en attente
                ready = true
                if (speed != 1f) js("player.setPlaybackRate($speed)")
                pendingSeek?.let { pendingSeek = null; seekTo(it) }
            } else speed = v[3].toFloat()
            val (a, b) = loop
            if (a != null && b != null && playing && position >= b) seekTo(a)
            if (state == 0 && repeat) { // fin de la vidéo
                seekTo(a ?: 0)
                js("player.playVideo()")
            }
        }
    }

    // ── Écran verrouillé et casque ────────────────────────────────────────────

    /** Session média à la première lecture : boutons du casque, écran verrouillé et notification ([InstruService]). */
    private fun startSession() {
        val app = getApplication<Application>()
        if (session == null) {
            val open = app.packageManager.getLaunchIntentForPackage(app.packageName)?.let { PendingIntent.getActivity(app, 0, it, PendingIntent.FLAG_IMMUTABLE) }
            session = MediaSession.Builder(app, player).setId(textId).apply { open?.let(::setSessionActivity) }.build().also { InstruService.session = it }
        }
        app.startService(Intent(app, InstruService::class.java)) // à chaque lecture : Android a pu l'arrêter pendant une pause
    }

    // ── Mémos ────────────────────────────────────────────────────────────────

    fun memos(blockId: String): List<Memo> =
        memosOf(memoFiles.keys.toList(), blockId).map { (name, at) -> Memo(File(memoDir(textId), name), at, memoFiles[name] ?: 0) }

    private suspend fun refreshMemos() {
        memoFiles = withContext(Dispatchers.IO) {
            memoDir(textId).listFiles { f -> f.name.endsWith(".m4a") }.orEmpty().associate { f ->
                val ms = runCatching {
                    MediaMetadataRetriever().use { r ->
                        r.setDataSource(f.path)
                        r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                    }
                }.getOrNull()
                f.name to (ms ?: 0)
            }
        }
    }

    /** Lance l'enregistrement d'un mémo pour [blockId] ; [withInstru] joue l'instru pendant la prise. */
    fun startRecording(blockId: String, withInstru: Boolean) {
        if (recorder != null) return
        stopMemo()
        val at = System.currentTimeMillis()
        // La prise s'écrit hors du dossier des mémos : la sauvegarde n'y voit jamais un fichier à moitié écrit.
        val file = File(getApplication<Application>().cacheDir, "prise_$at.m4a")
        val r = MediaRecorder(getApplication())
        try {
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioChannels(1)
            r.setAudioEncodingBitRate(64_000)
            r.setAudioSamplingRate(44_100)
            r.setOutputFile(file)
            r.prepare()
            // Appel ou autre appli : Android ne donne plus que du silence. La prise est arrêtée et rangée.
            r.registerAudioRecordingCallback(getApplication<Application>().mainExecutor, object : AudioManager.AudioRecordingCallback() {
                override fun onRecordingConfigChanged(configs: List<AudioRecordingConfiguration>) {
                    if (recorder === r && configs.any { it.isClientSilenced } && stopRecording())
                        Toast.makeText(getApplication(), "Le micro a été coupé : la prise est rangée jusque-là.", Toast.LENGTH_LONG).show()
                }
            })
            r.start()
        } catch (e: Exception) {
            r.release()
            file.delete()
            recordError = true
            return
        }
        recorder = r
        recordFile = file
        recordTarget = memoFile(textId, blockId, at)
        recordError = false
        recordingSince = at
        instruForRecording = withInstru && instruUri != null
        if (instruForRecording) play()
    }

    /** Arrête la prise ; vrai si le mémo est rangé. */
    fun stopRecording(): Boolean {
        val r = recorder ?: return false
        // stop() échoue si la prise est trop courte pour contenir un son : le fichier est alors inutilisable.
        val ok = runCatching { r.stop() }.isSuccess
        r.release()
        recorder = null
        val file = recordFile
        val target = recordTarget
        recordFile = null
        recordTarget = null
        recordingSince = 0
        recordLevel = 0f
        recorderBlock = null
        if (instruForRecording) pause()
        instruForRecording = false
        // Rangée tout de suite (un simple renommage) : l'éditeur qui se ferme juste après voit déjà le mémo.
        val saved = ok && file != null && target != null && runCatching {
            target.parentFile?.mkdirs()
            if (!file.renameTo(target)) file.copyTo(target, overwrite = true)
        }.isSuccess
        file?.delete()
        if (saved) Backup.memoChanged()
        viewModelScope.launch { refreshMemos() }
        return saved
    }

    fun toggleMemo(memo: Memo) {
        if (memoPlaying == memo.file) return stopMemo()
        stopMemo()
        pause()
        val mp = MediaPlayer()
        try {
            mp.setDataSource(memo.file.path)
            mp.prepare()
        } catch (e: Exception) {
            mp.release()
            return
        }
        mp.setOnCompletionListener { stopMemo() }
        mp.start()
        memoPlayer = mp
        memoPlaying = memo.file
        memoProgress = 0f
    }

    private fun stopMemo() {
        memoPlayer?.release()
        memoPlayer = null
        memoPlaying = null
        memoProgress = 0f
    }

    fun deleteMemo(memo: Memo) {
        if (memoPlaying == memo.file) stopMemo()
        viewModelScope.launch {
            withContext(Dispatchers.IO) { memo.file.delete() }
            Backup.memoChanged()
            refreshMemos()
        }
    }

    /** L'appli passe en arrière-plan : la prise est rangée, mémo et YouTube coupés ; l'instru en fichier continue (écran verrouillé). */
    fun stopAll() {
        stopRecording()
        stopMemo()
        if (youTube) pause()
    }

    override fun onCleared() {
        stopAll()
        session?.let {
            val app = getApplication<Application>()
            app.stopService(Intent(app, InstruService::class.java))
            if (InstruService.session === it) InstruService.session = null
            it.release()
        }
        player.release()
    }
}

/** Nom affiché d'une instru en fichier. */
fun instruDisplayName(context: Context, uri: Uri): String = displayName(context, uri) ?: uri.lastPathSegment ?: "Instru" // fichier partagé, copié dans l'appli

fun displayName(context: Context, uri: Uri): String? = runCatching {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
}.getOrNull()
