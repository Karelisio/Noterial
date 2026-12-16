package io.karelisio.noterial.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class YouTubeTest {
    private val id = "dQw4w9WgXcQ"

    @Test
    fun recognisedLinks() {
        listOf(
            "https://www.youtube.com/watch?v=$id",
            "https://youtube.com/watch?feature=share&v=$id&t=42",
            "http://m.youtube.com/watch?v=$id",
            "https://music.youtube.com/watch?v=$id&list=RDAMVM",
            "https://youtu.be/$id?si=Xy12",
            "https://www.youtube.com/shorts/$id",
            "https://www.youtube.com/embed/$id",
            "https://www.youtube.com/live/$id?feature=shared",
            "  https://youtu.be/$id  ",
        ).forEach { assertEquals(it, id, youTubeId(it)) }
    }

    @Test
    fun rejectedLinks() {
        listOf(
            "https://www.youtube.com/watch?v=court",
            "https://www.youtube.com/channel/UC1234567890",
            "https://notyoutube.com/watch?v=$id",
            "https://www.youtube.com.evil.io/watch?v=$id",
            "content://media/external/audio/media/12",
            "youtu.be/$id",
            "",
        ).forEach { assertNull(it, youTubeId(it)) }
        assertFalse(isYouTube(null))
    }

    @Test
    fun watchUrlAtSecond() {
        assertEquals("https://www.youtube.com/watch?v=dQw4w9WgXcQ", youTubeWatchUrl("dQw4w9WgXcQ"))
        assertEquals("https://www.youtube.com/watch?v=dQw4w9WgXcQ", youTubeWatchUrl("dQw4w9WgXcQ", 999))
        assertEquals("https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=32s", youTubeWatchUrl("dQw4w9WgXcQ", 32_700))
    }

    @Test
    fun linkInSharedText() {
        assertEquals("https://youtu.be/$id", youTubeLink("Écoute cette prod : https://youtu.be/$id."))
        assertEquals(
            "https://music.youtube.com/watch?v=$id",
            youTubeLink("https://example.com/a (https://music.youtube.com/watch?v=$id)"),
        )
        assertNull(youTubeLink("Pas de lien ici"))
    }
}
