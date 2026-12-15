package io.karelisio.noterial.rhyme

enum class RhymeQuality(val label: String) { RICHE("Riches"), SUFFISANTE("Suffisantes"), ASSONANCE("Assonances") }

data class Rhyme(val word: String, val phon: String, val syll: Int, val freq: Double, val quality: RhymeQuality? = null)

/** Ce que l'éditeur affiche : couleur de rime de chaque mot, syllabes de chaque ligne de chaque bloc. */
data class Analysis(val groups: Map<String, Int> = emptyMap(), val syllables: Map<String, List<Int>> = emptyMap())

// Mots outils trop fréquents pour signaler une rime interne (ils restent pris en compte en fin de vers).
private val STOP = setOf(
    "les", "des", "une", "est", "son", "ses", "mon", "mes", "ton", "tes", "que", "qui", "pas", "par", "pour", "dans",
    "avec", "sur", "sous", "mais", "nous", "vous", "ils", "elle", "elles", "leur", "leurs", "aux", "ces", "cet", "cette",
    "quand", "comme", "plus", "très", "tout", "tous", "toute", "toutes", "sans", "chez", "donc", "car", "ont", "sont", "était",
)

object RhymeEngine {
    /** Phonèmes sans le schwa final (« le » garde le sien : c'est sa seule voyelle). */
    fun trim(phon: String) = if (phon.endsWith('°') && phon.dropLast(1).any { it in VOWELS }) phon.dropLast(1) else phon

    /** Clé de sonorité : dernière voyelle prononcée et consonnes qui suivent ; null sans voyelle. */
    fun key(phon: String): String? {
        val t = trim(phon)
        val v = t.indexOfLast { it in VOWELS }
        return if (v < 0) null else t.substring(v)
    }

    /** Qualité de la rime entre deux prononciations, ou null si la dernière voyelle diffère. */
    fun quality(a: String, b: String): RhymeQuality? {
        val ka = key(a) ?: return null
        val kb = key(b) ?: return null
        if (ka[0] != kb[0]) return null
        if (ka != kb) return RhymeQuality.ASSONANCE
        val ta = trim(a)
        val tb = trim(b)
        val common = (1..minOf(ta.length, tb.length)).takeWhile { ta[ta.length - it] == tb[tb.length - it] }.size
        return when {
            common >= 3 -> RhymeQuality.RICHE
            common == 2 -> RhymeQuality.SUFFISANTE
            else -> RhymeQuality.ASSONANCE
        }
    }

    /** Débuts de `rev` (phonèmes inversés) à chercher : rimes exactes puis assonances (aucune ou une consonne après la voyelle). */
    fun prefixes(phon: String): List<String> {
        val key = key(phon) ?: return emptyList()
        val rev = trim(phon).reversed()
        val vowel = key[0]
        return (listOf(rev.take(maxOf(3, key.length)), rev.take(maxOf(2, key.length)), "$vowel") +
            "pbtdkgfvszSZmnNGlRxjw8".map { "$it$vowel" }).distinct()
    }

    /** Classe les candidats : qualité puis fréquence ; ni le mot lui-même, ni ses homophones (formes fléchies), ni ses composés (« tiers-monde »). */
    fun rank(word: String, phon: String, candidates: Collection<Rhyme>): List<Rhyme> {
        val t = trim(phon)
        return candidates.asSequence()
            .filter { it.word != word && trim(it.phon) != t && !it.word.endsWith("-$word") }
            .mapNotNull { c -> quality(phon, c.phon)?.let { c.copy(quality = it) } }
            .distinctBy { it.word }
            .sortedWith(compareBy<Rhyme> { it.quality }.thenByDescending { it.freq })
            .toList()
    }

    /**
     * Groupes de sonorités d'un texte (id de bloc → contenu, dans l'ordre) : fins de vers et rimes internes.
     * Une sonorité forme un groupe dès que deux mots différents la portent ; groupes numérotés dans l'ordre d'apparition.
     */
    fun analyze(blocks: Map<String, String>, ph: Phonetizer): Analysis {
        val byKey = LinkedHashMap<String, MutableSet<String>>()
        val syllables = blocks.mapValues { (_, text) ->
            text.lines().map { line ->
                val words = WORD.findAll(line).map { it.value.lowercase() }.toList()
                words.forEachIndexed { i, w ->
                    if (i == words.lastIndex || (w.length > 2 && w !in STOP)) {
                        key(ph.phon(w))?.let { byKey.getOrPut(it) { LinkedHashSet() }.add(w) }
                    }
                }
                words.sumOf { syllableCount(ph.phon(it)) }
            }
        }
        val groups = HashMap<String, Int>()
        byKey.values.filter { it.size >= 2 }.forEachIndexed { i, words -> words.forEach { groups[it] = i } }
        return Analysis(groups, syllables)
    }

    /**
     * Rimes nées entre deux analyses ([Analysis.groups]) : groupes dont aucun mot ne rimait encore,
     * c'est-à-dire une sonorité qui vient d'atteindre deux mots. Un groupe qui grossit n'en fait pas partie.
     */
    fun newRhymes(before: Map<String, Int>, after: Map<String, Int>): List<Set<String>> =
        after.entries.groupBy({ it.value }, { it.key }).values.map { it.toSet() }.filter { g -> g.none { it in before } }

    /** Mot sous le curseur (ou juste avant), sinon null. */
    fun wordAt(text: CharSequence, cursor: Int): IntRange? =
        WORD.findAll(text).firstOrNull { cursor in it.range.first..it.range.last + 1 }?.range
}
