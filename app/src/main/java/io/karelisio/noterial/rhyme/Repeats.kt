package io.karelisio.noterial.rhyme

/** Dernier mot (en minuscules) de chaque ligne non vide. */
fun endWords(text: String): List<String> =
    text.lines().mapNotNull { line -> WORD.findAll(line).lastOrNull()?.value?.lowercase() }

/** Mots en fin de vers plus d'une fois dans le texte (blocs : id → contenu) → nombre d'occurrences. */
fun repeatedEnds(blocks: Map<String, String>): Map<String, Int> =
    blocks.values.flatMap(::endWords).groupingBy { it }.eachCount().filterValues { it >= 2 }

/** Paires (triées) de mots différents en fin de vers d'un même bloc qui partagent la même sonorité ([key]). */
fun rhymePairs(content: String, key: (String) -> String?): Set<Pair<String, String>> {
    val words = endWords(content).distinct().sorted()
    val keys = words.associateWith(key)
    return words.flatMapIndexed { i, a ->
        words.drop(i + 1).filter { b -> keys[a] != null && keys[a] == keys[b] }.map { b -> a to b }
    }.toSet()
}

/**
 * Paires de [pairs] dont les deux mots sont déjà en fin de vers dans un même bloc d'un autre texte
 * ([others] : titre du texte, mots de fin de vers du bloc) → titres de ces textes, sans doublon.
 */
fun usedElsewhere(pairs: Set<Pair<String, String>>, others: List<Pair<String, Set<String>>>): Map<Pair<String, String>, List<String>> =
    pairs.associateWith { (a, b) -> others.filter { (_, w) -> a in w && b in w }.map { it.first }.distinct() }
        .filterValues { it.isNotEmpty() }
