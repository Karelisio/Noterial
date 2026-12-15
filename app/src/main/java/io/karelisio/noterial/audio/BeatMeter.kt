package io.karelisio.noterial.audio

import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.audio.TeeAudioProcessor
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.sqrt

/**
 * Volume (RMS) de l'instru en temps réel, branché sur la chaîne audio d'ExoPlayer.
 * Le son passe ici ~250 ms avant d'être entendu (tampon de sortie) : chaque morceau est daté à la suite du
 * précédent depuis le début de la lecture, et [level] rend celui qu'on entend maintenant.
 */
@OptIn(UnstableApi::class)
class BeatMeter(private val clock: () -> Long = SystemClock::uptimeMillis) : TeeAudioProcessor.AudioBufferSink {
    /** Vitesse de lecture : un morceau de N images dure N / fréquence / vitesse. */
    @Volatile var speed = 1f

    private var rate = 0
    private var channels = 0
    private var encoding = C.ENCODING_INVALID
    private var next = 0L // date (ms) où le prochain morceau sera entendu
    private var pausedAt = 0L
    private val stamps = LongArray(RING) // début et fin d'écoute de chaque morceau
    private val ends = LongArray(RING)
    private val levels = FloatArray(RING)
    private var count = 0

    @Synchronized
    override fun flush(sampleRateHz: Int, channelCount: Int, encoding: Int) {
        rate = sampleRateHz
        channels = channelCount
        this.encoding = encoding
        next = 0
        count = 0
    }

    @Synchronized
    override fun handleBuffer(buffer: ByteBuffer) {
        val bytes = when (encoding) {
            C.ENCODING_PCM_16BIT -> 2
            C.ENCODING_PCM_FLOAT -> 4
            else -> return
        }
        if (rate <= 0 || channels <= 0) return
        val b = buffer.duplicate().order(ByteOrder.LITTLE_ENDIAN)
        val frameBytes = bytes * channels
        next = maxOf(next, clock())
        while (b.remaining() >= frameBytes) {
            val frames = minOf(CHUNK, b.remaining() / frameBytes)
            var sum = 0.0
            repeat(frames * channels) {
                val v = if (bytes == 2) b.short / 32768.0 else b.float.toDouble()
                sum += v * v
            }
            val i = count++ % RING
            stamps[i] = next
            levels[i] = sqrt(sum / (frames * channels)).toFloat()
            next += (frames * 1000f / rate / speed).toLong()
            ends[i] = next
        }
    }

    /** Pause : le son déjà en tampon sera entendu plus tard, d'autant que la pause a duré. */
    @Synchronized
    fun pause() {
        pausedAt = clock()
    }

    @Synchronized
    fun resume() {
        if (pausedAt == 0L) return
        val delta = clock() - pausedAt
        for (i in 0 until minOf(count, RING)) {
            if (stamps[i] > pausedAt) stamps[i] += delta
            if (ends[i] > pausedAt) ends[i] += delta
        }
        if (next > pausedAt) next += delta
        pausedAt = 0
    }

    /** Niveau RMS (0..1) entendu à [now], 0 en silence ou à l'arrêt. */
    @Synchronized
    fun level(now: Long = clock()): Float {
        var best = -1
        for (i in 0 until minOf(count, RING)) if (stamps[i] <= now && (best < 0 || stamps[i] > stamps[best])) best = i
        return if (best < 0 || now > ends[best] + GRACE_MS) 0f else levels[best]
    }

    private companion object {
        const val CHUNK = 1024 // ~23 ms à 44,1 kHz
        const val RING = 128
        const val GRACE_MS = 50
    }
}
