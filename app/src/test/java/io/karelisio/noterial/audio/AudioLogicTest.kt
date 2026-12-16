package io.karelisio.noterial.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class AudioLogicTest {
    @Test fun abLoopCyclesThroughASetBSetCleared() {
        val a = AbLoop().next(1_000)
        assertEquals(AbLoop(1_000), a)
        val ab = a.next(5_000)
        assertEquals(AbLoop(1_000, 5_000), ab)
        assertTrue(ab.active)
        assertEquals(AbLoop(), ab.next(7_000))
    }

    @Test fun abLoopSwapsBBeforeAAndIgnoresTooShortLoop() {
        assertEquals(AbLoop(2_000, 8_000), AbLoop(8_000).next(2_000))
        val a = AbLoop(3_000)
        assertEquals(a, a.next(3_100))
        assertFalse(a.next(3_100).active)
    }

    @Test fun tapTempoAveragesRecentTapsAndRestartsAfterPause() {
        assertEquals(null, tapTempo(listOf(1_000)))
        assertEquals(120, tapTempo(listOf(0, 500, 1_000, 1_500))) // 500 ms → 120 BPM
        assertEquals(90, tapTempo(listOf(0, 660, 1_340, 2_000))) // moyenne 666,7 ms
        // Après une pause > 2 s, on repart des nouveaux appuis ; un seul appui depuis : rien.
        assertEquals(60, tapTempo(listOf(0, 500, 5_000, 6_000, 7_000)))
        assertEquals(null, tapTempo(listOf(0, 500, 5_000)))
        // Seuls les 8 derniers comptent.
        assertEquals(120, tapTempo(listOf(0L, 1_000L, 2_000L) + (0..7).map { 2_500L + it * 500 }))
    }

    @Test fun speedSnapsToFiveHundredthsWithinBounds() {
        assertEquals(1.05f, snapSpeed(1.04f), 1e-6f)
        assertEquals(0.75f, snapSpeed(0.76f), 1e-6f)
        assertEquals(0.5f, snapSpeed(0.1f), 1e-6f)
        assertEquals(1.5f, snapSpeed(3f), 1e-6f)
        assertEquals("1,05×", formatSpeed(1.05f))
    }

    @Test fun durationsAreFormatted() {
        assertEquals("0:00", formatDuration(0))
        assertEquals("1:05", formatDuration(65_000))
        assertEquals("1:00", formatDuration(59_600))
        assertEquals("1:02:05", formatDuration(3_725_000))
    }

    @Test fun memosOfKeepsOnlyTheBlockFilesInOrder() {
        val block = "6f1c2a9e-1111-4c3b-9e0d-aaaaaaaaaaaa"
        val other = "6f1c2a9e-2222-4c3b-9e0d-bbbbbbbbbbbb"
        val names = listOf(
            "${block}_1700000005000.m4a",
            "${other}_1700000001000.m4a",
            "${block}_1700000001000.m4a",
            "${block}_pas-une-date.m4a",
            "${block}_1700000009000.tmp",
            "${block}1700000003000.m4a",
        )
        assertEquals(
            listOf("${block}_1700000001000.m4a" to 1700000001000, "${block}_1700000005000.m4a" to 1700000005000),
            memosOf(names, block),
        )
        assertEquals(listOf("${other}_1700000001000.m4a" to 1700000001000), memosOf(names, other))
    }

    @Test fun beatMeterGivesTheLevelHeardNowNotWhenProcessed() {
        var now = 1_000L
        val meter = BeatMeter { now }
        meter.flush(1_000, 1, androidx.media3.common.C.ENCODING_PCM_16BIT) // 1 kHz mono : 1024 images ≈ 1 s
        fun chunk(value: Short) = ByteBuffer.allocate(2048).order(ByteOrder.LITTLE_ENDIAN).apply { repeat(1024) { putShort(value) } }.flip() as ByteBuffer
        // Deux morceaux arrivent d'un coup : un fort, puis un silencieux, entendu une seconde plus tard.
        meter.handleBuffer(chunk(16_384))
        meter.handleBuffer(chunk(0))
        assertEquals(0.5f, meter.level(1_010), 1e-3f)
        assertEquals(0f, meter.level(2_100), 1e-3f)
        // Pause d'une seconde : ce qui restait en tampon est entendu d'autant plus tard.
        now = 1_500
        meter.pause()
        now = 2_500
        meter.resume()
        assertEquals(0.5f, meter.level(2_510), 1e-3f)
    }
}
