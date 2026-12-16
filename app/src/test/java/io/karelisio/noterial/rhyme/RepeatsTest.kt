package io.karelisio.noterial.rhyme

import org.junit.Assert.assertEquals
import org.junit.Test

class RepeatsTest {
    // Sonorité factice : les deux dernières lettres (le vrai moteur passe par la phonétique).
    private val key: (String) -> String? = { it.takeLast(2) }

    @Test
    fun endWordsSkipBlankLinesAndPunctuation() {
        assertEquals(listOf("nuit", "aujourd'hui", "bruit"), endWords("Je marche la Nuit…\n\nJ'oublie aujourd'hui !\n  un dernier bruit  "))
    }

    @Test
    fun repeatedAcrossBlocks() {
        val blocks = mapOf(
            "a" to "Sous la pluie je marche dans la nuit\nLes lampadaires veillent sur la nuit",
            "b" to "Le refrain revient dans la nuit\nEt tout le quartier fait du bruit",
        )
        assertEquals(mapOf("nuit" to 3), repeatedEnds(blocks))
    }

    @Test
    fun pairsAndUsedElsewhere() {
        val pairs = rhymePairs("Toujours debout dans la nuit\nLe béton garde le bruit\nRien ne change\nLa nuit", key)
        assertEquals(setOf("bruit" to "nuit"), pairs)
        val others = listOf(
            "Minuit" to "Le bruit des sirènes\nMarqué par la nuit",
            "Minuit" to "Encore le bruit\nToujours la nuit", // même texte, autre bloc : titre une seule fois
            "Ailleurs" to "Le bruit\nAutre bloc",
            "Ailleurs" to "La nuit",
        )
        assertEquals(mapOf(("bruit" to "nuit") to listOf("Minuit")), usedElsewhere(pairs, others.map { (t, c) -> t to endWords(c).toSet() }))
    }
}
