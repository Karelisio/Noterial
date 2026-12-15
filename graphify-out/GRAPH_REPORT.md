# Graph Report - agent-a315bb9842b3286b2  (2026-12-15)

## Corpus Check
- 34 files · ~14,942 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 20 file(s) not represented in the graph (top: .xml 11, (none) 4, .pro 1)
- WARNING: 20 of 54 files seen (37%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 542 nodes · 1025 edges · 25 communities (14 shown, 11 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 15 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `3529ab60`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MainActivity.kt
- steps
- Theme.kt
- CLAUDE.md
- Noterial
- EditorViewModel
- TextEntity
- Common.kt
- TextDao
- EditorViewModel.kt
- LibraryViewModel.kt
- History
- RhymeUi.kt
- RhymeEngine
- SaveStatus
- LibraryScreen

## God Nodes (most connected - your core abstractions)
1. `EditorViewModel` - 30 edges
2. `TextDao` - 23 edges
3. `TextEntity` - 22 edges
4. `BlockEntity` - 20 edges
5. `EditorScreen()` - 12 edges
6. `BlockType` - 12 edges
7. `BlockItem()` - 11 edges
8. `AppGraph` - 10 edges
9. `RhymeEngine` - 10 edges
10. `RhymeEngineTest` - 10 edges

## Surprising Connections (you probably didn't know these)
- `Lexique` --calls--> `Phonetizer`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/rhyme/Lexique.kt → app/src/main/java/io/karelisio/noterial/rhyme/Phonetizer.kt
- `SettingsScreen()` --calls--> `EmptyState()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/SettingsScreen.kt → app/src/main/java/io/karelisio/noterial/ui/Common.kt
- `EditorScreen()` --calls--> `RhymeBar()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/RhymeUi.kt
- `EditorScreen()` --calls--> `rhymeColors()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/RhymeUi.kt
- `EditorViewModel` --calls--> `History`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorViewModel.kt → app/src/main/java/io/karelisio/noterial/ui/editor/History.kt

## Import Cycles
- None detected.

## Communities (25 total, 11 thin omitted)

### Community 0 - "MainActivity.kt"
Cohesion: 0.07
Nodes (8): Editor, MainActivity, NoterialNav(), AboutScreen(), lexiqueCredit(), ConfirmDialog(), TrashScreen(), SettingsScreen()

### Community 1 - "steps"
Cohesion: 0.06
Nodes (29): runs-on, steps, concurrency, group, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_PASSWORD, GH_TOKEN (+21 more)

### Community 4 - "CLAUDE.md"
Cohesion: 0.29
Nodes (5): Architecture (`app/src/main/java/io/karelisio/noterial`), Commandes, Délégation, graphify, Standards

### Community 6 - "Noterial"
Cohesion: 0.33
Nodes (5): Choix faits quand la demande laissait le choix, Guide pour un ami, Licences, Noterial, Étapes manuelles (mainteneur)

### Community 8 - "EditorViewModel"
Cohesion: 0.10
Nodes (12): BlockType, COUPLET, INTRO, OUTRO, PONT, REFRAIN, VRAC, BlockItem() (+4 more)

### Community 12 - "TextEntity"
Cohesion: 0.13
Nodes (8): BlockEntity, blockLabel(), LibraryItem, TextEntity, TextFts, NoterialDb, MarkdownCodec, MarkdownCodecTest

### Community 13 - "Common.kt"
Cohesion: 0.11
Nodes (3): EmptyState(), SaveStatusChip(), sharedContainer()

### Community 16 - "EditorViewModel.kt"
Cohesion: 0.08
Nodes (3): AppGraph, NoterialApp, Lexique

### Community 17 - "LibraryViewModel.kt"
Cohesion: 0.11
Nodes (5): LibraryViewModel, Sort, CREATED, TITLE, UPDATED

### Community 18 - "History"
Cohesion: 0.14
Nodes (4): ftsQuery(), History, FtsQueryTest, HistoryTest

### Community 20 - "RhymeUi.kt"
Cohesion: 0.06
Nodes (7): RhymeBar(), RhymeChip(), rhymeColors(), rhymeHighlights(), RhymeSheet(), rhymesOf(), SyllableGutter()

### Community 21 - "RhymeEngine"
Cohesion: 0.13
Nodes (12): isVowelLetter(), Phonetizer, rules(), syllableCount(), Analysis, Rhyme, RhymeEngine, RhymeQuality (+4 more)

### Community 23 - "SaveStatus"
Cohesion: 0.40
Nodes (5): SaveStatus, ERROR, PENDING, SAVED, SENT

### Community 24 - "LibraryScreen"
Cohesion: 0.83
Nodes (3): LibraryScreen(), SectionLabel(), SortMenu()

## Knowledge Gaps
- **16 isolated node(s):** `RICHE`, `SUFFISANTE`, `ASSONANCE`, `UPDATED`, `CREATED` (+11 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 239 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **11 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TextEntity` connect `TextEntity` to `LibraryScreen.kt`, `EditorViewModel`, `TextDao`, `EditorViewModel.kt`, `LibraryViewModel.kt`?**
  _High betweenness centrality (0.103) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EditorScreen()` (e.g. with `RhymeBar()` and `rhymeColors()`) actually correct?**
  _`EditorScreen()` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `RICHE`, `SUFFISANTE`, `ASSONANCE` to the rest of the system?**
  _16 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07301587301587302 - nodes in this community are weakly interconnected._
- **Why does `AppGraph` connect `EditorViewModel.kt` to `EditorScreen.kt`, `TrashScreen.kt`, `TextDao`, `LibraryViewModel.kt`, `RhymeUi.kt`?**
  _High betweenness centrality (0.079) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.062388591800356503 - nodes in this community are weakly interconnected._
- **Why does `EditorViewModel` connect `EditorViewModel` to `EditorViewModel.kt`, `History`, `TextEntity`?**
  _High betweenness centrality (0.075) - this node is a cross-community bridge._