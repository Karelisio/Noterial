package io.karelisio.noterial.rhyme

import io.karelisio.noterial.rhyme.RhymeQuality.ASSONANCE
import io.karelisio.noterial.rhyme.RhymeQuality.RICHE
import io.karelisio.noterial.rhyme.RhymeQuality.SUFFISANTE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RhymeEngineTest {
    // Extrait de Lexique 3.83 (prononciations réelles), pour ne pas dépendre de la base dans les tests.
    private val lexique = mapOf(
        "je" to "Z°", "pose" to "poz", "mes" to "me", "rimes" to "Rim", "sur" to "syR", "le" to "l°", "béton" to "bet§",
        "cours" to "kuR", "devant" to "d°v@", "tout" to "tu", "peloton" to "p°lot§", "la" to "la", "nuit" to "n8i",
        "tombe" to "t§b", "mon" to "m§", "quartier" to "kaRtje", "soleil" to "solEj", "pareil" to "paREj", "amour" to "amuR",
        "potion" to "posj§", "lotion" to "losj§", "plume" to "plym", "encre" to "@kR", "brille" to "bRij",
    )
    private val ph = Phonetizer { lexique[it] }

    @Test fun qualites() {
        assertEquals(SUFFISANTE, RhymeEngine.quality("bet§", "p°lot§")) // béton / peloton : t + on
        assertEquals(SUFFISANTE, RhymeEngine.quality("solEj", "paREj")) // soleil / pareil : è + ill
        assertEquals(RICHE, RhymeEngine.quality("posj§", "losj§")) // potion / lotion
        assertEquals(ASSONANCE, RhymeEngine.quality("pOm", "ROb")) // pomme / robe : même voyelle seulement
        assertEquals(ASSONANCE, RhymeEngine.quality("Sa", "papa")) // chat / papa
        assertNull(RhymeEngine.quality("bet§", "solEj"))
    }

    @Test fun cleDeSonorite() {
        assertEquals("Ej", RhymeEngine.key("solEj"))
        assertEquals("§d", RhymeEngine.key("m§d"))
        assertEquals("e", RhymeEngine.key("aS°te"))
        assertEquals("°", RhymeEngine.key("l°")) // « le » : le schwa est sa seule voyelle
        assertEquals("abl", RhymeEngine.key("pRobabl°")) // « probable » : schwa final ignoré
        assertNull(RhymeEngine.key("t"))
    }

    private fun syllables(line: String) = RhymeEngine.analyze(mapOf("b" to line), ph).syllables.getValue("b").single()

    @Test fun syllabesDeVersInventes() {
        assertEquals(8, syllables("Je pose mes rimes sur le béton"))
        assertEquals(9, syllables("Je cours devant tout le peloton"))
        assertEquals(7, syllables("La nuit tombe sur mon quartier"))
        assertEquals(5, syllables("l'amour, la plume, l'encre…")) // élisions : « l' » n'ajoute pas de syllabe
        assertEquals(0, syllables("  — 123 —"))
    }

    @Test fun motsAbsentsDeLexique() {
        val rules = Phonetizer { null }
        assertEquals("flo", rules.phon("flow"))
        assertEquals("wES", rules.phon("wesh"))
        assertEquals("bitS", rules.phon("bitch"))
        assertEquals("zulEt", rules.phon("zoulette"))
        assertEquals("zulEt", rules.phon("Zoulettes"))
        assertEquals("tjEk", rules.phon("tieks"))
        assertEquals("bedav", rules.phon("bédave"))
        assertEquals("S@t§", rules.phon("chanton"))
        assertEquals("lamuR", ph.phon("l’amour"))
        assertEquals(1, syllableCount(rules.phon("flow")))
    }

    @Test fun classement() {
        val candidates = listOf(
            Rhyme("béton", "bet§", 2, 21.0), // le mot lui-même
            Rhyme("bétons", "bet§", 2, 3.0), // homophone
            Rhyme("mouton", "mut§", 2, 30.0),
            Rhyme("peloton", "p°lot§", 3, 16.0),
            Rhyme("ton", "t§", 1, 900.0),
            Rhyme("monde", "m§d", 1, 1500.0),
            Rhyme("salon", "sal§", 2, 50.0),
            Rhyme("soleil", "solEj", 2, 400.0),
        )
        val ranked = RhymeEngine.rank("béton", "bet§", candidates)
        assertEquals(listOf("ton", "mouton", "peloton", "monde", "salon"), ranked.map { it.word })
        assertEquals(listOf(SUFFISANTE, SUFFISANTE, SUFFISANTE, ASSONANCE, ASSONANCE), ranked.map { it.quality })
    }

    @Test fun prefixesDeRecherche() {
        val p = RhymeEngine.prefixes("p°lot§")
        assertEquals("§to", p[0]) // trois derniers phonèmes, à l'envers
        assertEquals("§t", p[1])
        assertEquals("§", p[2])
        assertEquals("R§", p[3 + "pbtdkgfvszSZmnNGlR".indexOf('R')])
    }

    @Test fun surlignage() {
        val a = RhymeEngine.analyze(
            linkedMapOf(
                "couplet" to "Je pose mes rimes sur le béton\nJe cours devant tout le peloton",
                "refrain" to "La nuit tombe, le soleil brille\nTout est pareil sur ma plume",
            ),
            ph,
        )
        assertEquals(a.groups["béton"], a.groups["peloton"]) // fins de vers
        assertEquals(a.groups["soleil"], a.groups["pareil"]) // rime interne
        assertEquals(setOf(0, 1), a.groups.values.toSet())
        assertNull(a.groups["mes"]) // mot outil
        assertNull(a.groups["plume"]) // sonorité isolée
        assertEquals(listOf(8, 9), a.syllables["couplet"])
    }

    @Test fun motSousLeCurseur() {
        val text = "le béton, l'amour"
        assertEquals(3..7, RhymeEngine.wordAt(text, 5))
        assertEquals(3..7, RhymeEngine.wordAt(text, 8)) // juste après le mot
        assertEquals(10..16, RhymeEngine.wordAt(text, 12))
        assertNull(RhymeEngine.wordAt(text, 9))
    }

    @Test fun nouvellesRimes() {
        val avant = RhymeEngine.analyze(mapOf("b" to "Je pose mes rimes sur le béton"), ph).groups
        // « peloton » rejoint « béton » : une rime s'allume.
        val apres = RhymeEngine.analyze(mapOf("b" to "Je pose mes rimes sur le béton\nJe cours devant tout le peloton"), ph).groups
        assertEquals(listOf(setOf("béton", "peloton")), RhymeEngine.newRhymes(avant, apres))
        // Rien de neuf entre deux analyses identiques, ni au premier chargement comparé à lui-même.
        assertEquals(emptyList<Set<String>>(), RhymeEngine.newRhymes(apres, apres))
        // Un groupe qui grossit (troisième mot en -on) n'est pas une nouvelle rime.
        val plus = mapOf("béton" to 0, "peloton" to 0, "mon" to 0)
        assertEquals(emptyList<Set<String>>(), RhymeEngine.newRhymes(apres, plus))
        // Les numéros de groupe peuvent changer d'une analyse à l'autre : seuls les mots comptent.
        val renumerote = mapOf("béton" to 1, "peloton" to 1, "soleil" to 0, "pareil" to 0)
        assertEquals(listOf(setOf("soleil", "pareil")), RhymeEngine.newRhymes(apres, renumerote))
    }
}
