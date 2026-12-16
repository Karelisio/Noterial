package io.karelisio.noterial.audio

import android.app.Application
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Looper
import android.provider.OpenableColumns
import androidx.annotation.OptIn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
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
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Audio de l'éditeur du texte [textId] : instru (ExoPlayer), mémos vocaux (MediaRecorder / MediaPlayer).
 * Tout s'arrête avec l'éditeur ([onCleared]) ou quand l'appli passe en arrière-plan ([stopAll]) : pas de service.
 */
@OptIn(UnstableApi::class)
class AudioViewModel(app: Application, private val textId: String) : AndroidViewModel(app) {
    val meter = BeatMeter()

    // Un seul moteur de rendu, audio : le Tee mesure le volume avant le changement de vitesse (hauteur conservée).
    private val player = ExoPlayer.Builder(app) { handler, _, audioListener, _, _ ->
        val sink = DefaultAudioSink.Builder(app).setAudioProcessors(arrayOf(TeeAudioProcessor(meter))).build()
        arrayOf(MediaCodecAudioRenderer(app, MediaCodecSelector.DEFAULT, handler, audioListener, sink))
    }.build()

    var instruUri by mutableStateOf<String?>(null) // fichier audio seulement
        private set
    var youTube by mutableStateOf(false) // instru YouTube : ni ExoPlayer, ni mémo « avec l'instru », ni prompteur
        private set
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
                position = player.currentPosition
                memoPlayer?.let { if (it.duration > 0) memoProgress = it.currentPosition / it.duration.toFloat() }
                recorder?.let { recordLevel = it.maxAmplitude / 32767f }
                delay(if (playing || memoPlaying != null || recorder != null) 33 else 250)
            }
        }
    }

    // ── Instru ────────────────────────────────────────────────────────────────

    /** Charge l'instru du texte (appelé quand le texte est chargé ou que son instru change). */
    fun setInstru(link: String?) {
        youTube = isYouTube(link)
        val uri = link.takeUnless { youTube }
        if (uri == instruUri) return
        instruUri = uri
        applyLoop(AbLoop())
        error = false
        ready = false
        duration = 0
        if (uri == null) {
            player.stop()
            player.clearMediaItems()
            return
        }
        instruName = displayName(uri.toUri())
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
    }

    fun togglePlay() = if (player.isPlaying) pause() else play()

    fun play() {
        if (instruUri == null) return
        stopMemo()
        if (player.playbackState == Player.STATE_ENDED) player.seekTo(loop.a ?: 0)
        if (player.playbackState == Player.STATE_IDLE) player.prepare() // après une erreur : on réessaie
        player.play()
    }

    fun pause() = player.pause()

    fun seekTo(ms: Long) {
        player.seekTo(ms.coerceIn(0, duration))
        position = player.currentPosition
    }

    fun toggleRepeat() {
        repeat = !repeat
        player.repeatMode = if (repeat) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
    }

    fun changeSpeed(value: Float) {
        speed = snapSpeed(value)
        meter.speed = speed
        player.playbackParameters = PlaybackParameters(speed) // hauteur 1 : seule la vitesse change
    }

    /** Pose A, puis B (et repart de A), puis efface : à la position de lecture, ou à [ms] (appui long sur la barre). */
    fun nextLoopStep(ms: Long = player.currentPosition) {
        applyLoop(loop.next(ms.coerceIn(0, duration)))
        loop.a?.takeIf { loop.active }?.let(::seekTo)
    }

    private fun applyLoop(value: AbLoop) {
        loop = value
        loopMessage?.cancel()
        loopMessage = null
        val (a, b) = value
        if (a == null || b == null) return
        // Message rejoué à chaque passage en B (exécuté sur le fil principal) : retour en A.
        loopMessage = player.createMessage { _, _ -> player.seekTo(a) }
            .setLooper(Looper.getMainLooper())
            .setPosition(b)
            .setDeleteAfterDelivery(false)
            .send()
    }

    private fun displayName(uri: Uri): String = runCatching {
        getApplication<Application>().contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
    }.getOrNull() ?: uri.lastPathSegment ?: "Instru" // fichier partagé, copié dans l'appli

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
            refreshMemos()
        }
    }

    /** L'appli passe en arrière-plan : on garde la prise en cours et on coupe le son. */
    fun stopAll() {
        stopRecording()
        stopMemo()
        pause()
    }

    override fun onCleared() {
        stopAll()
        player.release()
    }
}
