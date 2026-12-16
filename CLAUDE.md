# CLAUDE.md

Noterial : carnet Android natif pour écrire des textes de rap en français (Kotlin, Jetpack Compose, Material 3 Expressive, minSdk 31).

## Standards
- Utiliser le skill ponytail, niveau full (`.claude/skills/ponytail`) : plus petit changement complet, pas d'abstraction spéculative. Il s'applique au code, pas au rendu : design, animations, haptique, widget, états vides restent complets.
- Avant chaque release : `/ponytail-review` sur le diff ; écarter toute suggestion qui appauvrit le visuel ou les animations.
- Le téléphone (Room) est la source de vérité ; GitHub et la copie locale sont des copies remplaçables. Jamais d'attente réseau pour une écriture locale.
- Aucun compte, dépôt de textes ou jeton codé en dur. Seule la mise à jour in-app pointe vers Karelisio/Noterial.
- Dépôt public : aucune donnée personnelle, paroles inventées dans les tests.
- Dépendances dans `gradle/libs.versions.toml`, versions stables.
- Interface et textes en français.

## Commandes
```bash
./gradlew assembleDebug                         # APK de debug
./gradlew assembleRelease lint testDebugUnitTest # ce que fait la CI
```
Release : dans la branche, modifier `VERSION` (X.Y.Z) et ajouter la section `## X.Y.Z` de `CHANGELOG.md` (notes de la Release), ouvrir la PR, attendre le vert, fusionner. Le workflow `.github/workflows/android-release.yml` : sur PR, build/lint/tests et APK signé gardé 14 jours (artefact `apk-<git rev-parse HEAD^{tree}>`) ; sur `main`, si le tag `vX.Y.Z` manque, publie cet APK tel quel (run réussi du même dépôt, même signature que la dernière release) sans relancer Gradle, ou refait le build complet si aucun artefact ne correspond au tree. `versionCode` = `GITHUB_RUN_NUMBER` du run qui a construit l'APK.
Signature : variables `NOTERIAL_KEYSTORE`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD` (secrets du dépôt en CI).

## Architecture (`app/src/main/java/io/karelisio/noterial`)
- `data/` Room : textes, blocs, versions. Écriture à chaque frappe.
- `markdown/` texte ⇄ Markdown (front matter + blocs) : format unique pour GitHub, copie locale, export.
- `backup/` envoi GitHub (Git Data API, un commit par lot), WorkManager, copie locale SAF, jeton chiffré Keystore.
- `rhyme/` phonétique (Lexique 3.83 embarqué + règles), rimes, syllabes.
- `importer/` import ColorNote (.backup/.doc chiffrés).
- `audio/` instru (Media3), mémos vocaux (fichiers `filesDir/memos/<textId>/<blockId>_<epochMs>.m4a`, pas de table), prompteur. `update/` mise à jour in-app. `widget/` Glance.
- `ui/` écrans Compose et thème (`ui/theme`). Pas de framework de DI : objets simples.

## Délégation
- Collecte : délègue le texte des pages web et les recherches simples à haiku-collecte, les extraits de code et les recherches croisées à sonnet-recherche ; Explore seulement pour situer vite un fichier. En parallèle quand les tâches sont indépendantes. Pour un détail ponctuel (lire un fichier déjà repéré), fais-le toi-même : déléguer coûterait plus cher.
- Réfléchir, résumer, interpréter, comparer, décider ou écrire du code : tu le gardes, sur Opus.
- Ce qu'ils renvoient est un matériau brut, jamais la réponse finale : vérifie toi-même les chiffres importants.
- En cas de doute, tu gardes la tâche.

## graphify

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

Rules:
- When graphify-out/graph.json exists, use the graph before your first grep, search or source-file read for a codebase question, and put this rule in every subagent prompt that explores code. For a precise structural lookup, run a terse `file:line` command — `graphify def NAME`, `graphify callers NAME` / `graphify callees NAME` (add `--depth 3` for callers of callers), `graphify chain FROM TO`, `graphify importers FILE`, `graphify tests NAME`, or `graphify outline FILE`; `callers` already cross-checks with rg, so do not grep again to confirm. Use `graphify query "<question>"` for a broad question about how a feature spans files. Read raw files only for the lines these commands point to. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. When the answer is under a Markdown heading, `graphify section "<heading>"` prints that section's text, so the .md need not be opened. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).
- A committed graphify-out/graph.json is rewritten whole on every build, so a large diff to it in a pull request is expected. Do not flag it as churn or suggest skipping the graph rebuild or its hooks.
