package io.karelisio.noterial.rhyme

import java.util.concurrent.ConcurrentHashMap

/** Voyelles de l'alphabet de Lexique (une voyelle prononcée = une syllabe). */
const val VOWELS = "aeEioOuy29°@51§"

/** Un mot dans un texte : lettres, avec apostrophes et traits d'union internes (« l'amour », « peut-être »). */
val WORD = Regex("""\p{L}+(?:['’-]\p{L}+)*""")

fun syllableCount(phon: String) = phon.count { it in VOWELS }

private val ELISION = Regex("""^(jusqu|lorsqu|puisqu|qu|[ljdnmtsc])'(.+)""")
private val ELIDED = mapOf("l" to "l", "j" to "Z", "d" to "d", "n" to "n", "m" to "m", "t" to "t", "s" to "s", "c" to "s", "qu" to "k", "jusqu" to "Zysk", "lorsqu" to "lORsk", "puisqu" to "p8isk")

/**
 * Mot → phonèmes (alphabet de Lexique). [lexicon] donne la prononciation d'un mot du dictionnaire ;
 * les mots absents (argot, verlan, anglicismes) passent par [rules]. Résultats mémorisés.
 */
class Phonetizer(private val lexicon: (String) -> String?) {
    // shortcut: mémo sans limite, le vocabulaire d'un carnet reste petit ; passer à un LRU si ça grossit.
    private val memo = ConcurrentHashMap<String, String>()

    fun phon(word: String): String {
        val w = word.lowercase().replace('’', '\'').trim { !it.isLetter() }
        if (w.isEmpty()) return ""
        return memo.getOrPut(w) { lexicon(w) ?: compound(w) }
    }

    /** Syllabes parlées d'une ligne : somme des syllabes de chaque mot (e muet final non compté). */
    fun syllables(line: String) = WORD.findAll(line).sumOf { syllableCount(phon(it.value)) }

    private fun compound(w: String): String {
        ELISION.matchEntire(w)?.let { m -> return ELIDED.getValue(m.groupValues[1]) + phon(m.groupValues[2]) }
        if ('-' in w || '\'' in w) return w.split('-', '\'').joinToString("") { phon(it) }
        return rules(w)
    }
}

private const val VOWEL_LETTERS = "aeiouyàâäéèêëîïôöûùüœæ"
private const val FRONT = "eiyéèêë"

private fun isVowelLetter(c: Char?) = c != null && c in VOWEL_LETTERS

/** Règles graphème → phonème du français, pour les mots absents de Lexique. Approximatif par nature. */
fun rules(word: String): String {
    var s = word.filter { it.isLetter() }.lowercase()
    if (s.length > 3 && s.endsWith("es")) s = s.dropLast(1) // pluriel muet : « zoulettes » → « zoulette »
    val out = StringBuilder()
    var i = 0
    fun at(p: String) = s.startsWith(p, i)
    fun ch(k: Int) = s.getOrNull(k)
    fun ends(n: Int) = i + n == s.length
    fun isIn(k: Int, set: String) = ch(k)?.let { it in set } == true
    // n/m nasalise la voyelle s'il n'est suivi ni d'une voyelle ni d'un autre n/m.
    fun nasal(k: Int): Boolean {
        val c = ch(i + k)
        val next = ch(i + k + 1)
        return (c == 'n' || c == 'm') && !isVowelLetter(next) && next != 'n' && next != 'm'
    }
    while (i < s.length) {
        val c = s[i]
        val last = i == s.lastIndex
        val (ph, len) = when {
            // Anglicismes fréquents (flow, wesh, bitch, cool, sweet).
            at("ow") && ends(2) -> "o" to 2
            at("oo") -> "u" to 2
            at("ee") -> "i" to 2
            at("tch") -> "tS" to 3
            at("sh") || at("ch") -> "S" to 2
            at("ck") -> "k" to 2
            at("ph") -> "f" to 2
            at("th") -> "t" to 2
            at("gn") -> "N" to 2
            at("tion") && i > 0 -> "sj§" to 4
            at("eau") -> "o" to 3
            at("au") -> "o" to 2
            at("ouill") -> "uj" to 5
            at("aill") -> "aj" to 4
            at("eill") -> "Ej" to 4
            at("oin") && nasal(2) -> "w5" to 3
            at("oi") || at("oî") -> "wa" to 2
            at("ou") || at("où") || at("oû") -> (if (isVowelLetter(ch(i + 2)) && !(ch(i + 2) == 'e' && ends(3))) "w" else "u") to 2
            (at("ain") || at("ein") || at("aim")) && nasal(2) -> "5" to 3
            at("ai") || at("aî") || at("ei") -> "E" to 2
            at("eu") || at("œu") -> (if (ends(2) || (ends(3) && isIn(i + 2, "sxtz"))) "2" else "9") to 2
            at("ien") && nasal(2) -> "j5" to 3
            at("ill") -> (if (isVowelLetter(ch(i - 1))) "j" else "ij") to 3
            (c == 'a' || c == 'e') && nasal(1) -> "@" to 2
            c == 'o' && nasal(1) -> "§" to 2
            (c == 'i' || c == 'y') && nasal(1) -> "5" to 2
            c == 'u' && nasal(1) -> "1" to 2
            (at("er") || at("ez")) && ends(2) && i > 1 -> "e" to 2
            at("et") && ends(2) && i > 0 -> "E" to 2
            c == 'e' -> Pair(
                when {
                    last && i > 0 -> "" // e muet final
                    ch(i + 1) == 'x' || (ch(i + 1) != null && !isVowelLetter(ch(i + 1)) && (ends(2) || (ch(i + 2) != null && !isVowelLetter(ch(i + 2))))) -> "E"
                    else -> "°"
                },
                1,
            )
            c == 'é' -> "e" to 1
            c in "èêë" -> "E" to 1
            c in "àâä" -> "a" to 1
            c in "îï" -> "i" to 1
            c in "ôö" -> "o" to 1
            c in "ûùü" -> "y" to 1
            c == 'y' -> (if (isVowelLetter(ch(i + 1))) "j" else "i") to 1
            c == 'i' -> (if (i > 0 && isVowelLetter(ch(i + 1)) && !(ch(i + 1) == 'e' && ends(2))) "j" else "i") to 1
            c == 'u' -> (if (ch(i + 1) == 'i') "8" else "y") to 1
            at("qu") -> "k" to 2
            at("gu") && isIn(i + 2, FRONT) -> "g" to 2
            at("ge") && isIn(i + 2, "aou") -> "Z" to 2
            c == 'g' -> (if (isIn(i + 1, FRONT)) "Z" else "g") to 1
            at("cc") && isIn(i + 2, FRONT) -> "ks" to 2
            c == 'c' -> (if (isIn(i + 1, FRONT)) "s" else "k") to 1
            c == 'ç' -> "s" to 1
            last && i > 0 && c in "stdxzp" -> "" to 1 // consonnes finales muettes
            at("ss") -> "s" to 2
            c == 's' -> (if (isVowelLetter(ch(i - 1)) && isVowelLetter(ch(i + 1))) "z" else "s") to 1
            c == 'x' -> "ks" to 1
            c == 'h' -> "" to 1
            // Consonne simple ou double (« tt » → t).
            else -> (when (c) { 'j' -> "Z"; 'q' -> "k"; 'r' -> "R"; else -> c.toString() }) to (if (ch(i + 1) == c) 2 else 1)
        }
        out.append(ph)
        i += len
    }
    return out.toString()
}
