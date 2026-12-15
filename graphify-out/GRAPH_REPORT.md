# Graph Report - agent-a7ec7343c39dddbfd  (2026-12-15)

## Corpus Check
- 42 files · ~23,167 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 21 file(s) not represented in the graph (top: .xml 12, (none) 4, .pro 1)
- WARNING: 21 of 63 files seen (33%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 788 nodes · 1757 edges · 30 communities (17 shown, 13 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 53 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `561d7a0d`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MainActivity.kt
- steps
- LibraryScreen.kt
- CLAUDE.md
- Noterial
- BackupUi.kt
- EditorViewModel
- TextEntity
- Common.kt
- TextDao
- EditorViewModel.kt
- LibraryViewModel.kt
- Backup.kt
- RhymeUi.kt
- RhymeEngine
- SaveStatus
- .push
- Backup
- DiffView
- GitHub.kt
- Item

## God Nodes (most connected - your core abstractions)
1. `Backup` - 39 edges
2. `EditorViewModel` - 35 edges
3. `TextEntity` - 30 edges
4. `BlockEntity` - 25 edges
5. `TextDao` - 23 edges
6. `BackupDao` - 21 edges
7. `GitHub` - 16 edges
8. `NoterialNav()` - 14 edges
9. `AppGraph` - 14 edges
10. `BackupSettings()` - 14 edges

## Surprising Connections (you probably didn't know these)
- `EditorScreen()` --calls--> `RhymeBar()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/RhymeUi.kt
- `EditorScreen()` --calls--> `rhymeColors()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/RhymeUi.kt
- `Lexique` --calls--> `Phonetizer`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/rhyme/Lexique.kt → app/src/main/java/io/karelisio/noterial/rhyme/Phonetizer.kt
- `BackupConnect` --references--> `ConnectStep`  [EXTRACTED]
  app/src/main/java/io/karelisio/noterial/MainActivity.kt → app/src/main/java/io/karelisio/noterial/backup/BackupUi.kt
- `NoterialNav()` --calls--> `GitHubConnectScreen()`  [EXTRACTED]
  app/src/main/java/io/karelisio/noterial/MainActivity.kt → app/src/main/java/io/karelisio/noterial/backup/BackupUi.kt

## Import Cycles
- None detected.

## Communities (30 total, 13 thin omitted)

### Community 0 - "MainActivity.kt"
Cohesion: 0.07
Nodes (10): BackupConnect, Editor, MainActivity, NoterialNav(), VersionHistory, AboutScreen(), lexiqueCredit(), ConfirmDialog() (+2 more)

### Community 1 - "steps"
Cohesion: 0.06
Nodes (29): runs-on, steps, concurrency, group, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_PASSWORD, GH_TOKEN (+21 more)

### Community 3 - "LibraryScreen.kt"
Cohesion: 0.05
Nodes (3): LibraryScreen(), SectionLabel(), SortMenu()

### Community 4 - "CLAUDE.md"
Cohesion: 0.29
Nodes (5): Architecture (`app/src/main/java/io/karelisio/noterial`), Commandes, Délégation, graphify, Standards

### Community 6 - "Noterial"
Cohesion: 0.33
Nodes (5): Choix faits quand la demande laissait le choix, Guide pour un ami, Licences, Noterial, Étapes manuelles (mainteneur)

### Community 7 - "BackupUi.kt"
Cohesion: 0.05
Nodes (26): BackupSettings(), BusyButton(), ChooseStep(), clearText(), ConnectStep, CHOOSE, PASTE, RECOVER (+18 more)

### Community 8 - "EditorViewModel"
Cohesion: 0.08
Nodes (14): BlockType, COUPLET, INTRO, OUTRO, PONT, REFRAIN, VRAC, BlockItem() (+6 more)

### Community 12 - "TextEntity"
Cohesion: 0.06
Nodes (22): folderName(), githubCopy(), Merge, merge(), COPY, IMPORT, SAME, Plan (+14 more)

### Community 13 - "Common.kt"
Cohesion: 0.11
Nodes (3): EmptyState(), SaveStatusChip(), sharedContainer()

### Community 15 - "TextDao"
Cohesion: 0.09
Nodes (3): BackupDao, LibraryItem, TextDao

### Community 16 - "EditorViewModel.kt"
Cohesion: 0.08
Nodes (3): AppGraph, NoterialApp, Lexique

### Community 17 - "LibraryViewModel.kt"
Cohesion: 0.07
Nodes (7): ftsQuery(), LibraryViewModel, Sort, CREATED, TITLE, UPDATED, FtsQueryTest

### Community 20 - "RhymeUi.kt"
Cohesion: 0.06
Nodes (9): Rhyme, RhymeBar(), RhymeChip(), rhymeColors(), rhymeHighlights(), RhymeSheet(), rhymesOf(), SyllableGutter() (+1 more)

### Community 21 - "RhymeEngine"
Cohesion: 0.12
Nodes (11): isVowelLetter(), Phonetizer, rules(), syllableCount(), Analysis, RhymeEngine, RhymeQuality, ASSONANCE (+3 more)

### Community 23 - "SaveStatus"
Cohesion: 0.40
Nodes (5): SaveStatus, ERROR, PENDING, SAVED, SENT

### Community 24 - ".push"
Cohesion: 0.21
Nodes (4): RemoteScan, RemoteText, GitHub, memosDir()

### Community 26 - "DiffView"
Cohesion: 0.15
Nodes (13): DiffKind, ADDED, REMOVED, SAME, DiffLine, DiffView(), formatDate(), HistoryScreen() (+5 more)

## Knowledge Gaps
- **27 isolated node(s):** `REPO`, `TOKEN`, `PASTE`, `CHOOSE`, `RECOVER` (+22 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 286 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **13 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TextEntity` connect `TextEntity` to `LibraryScreen.kt`, `EditorViewModel`, `TextDao`, `EditorViewModel.kt`, `LibraryViewModel.kt`, `Backup.kt`?**
  _High betweenness centrality (0.114) - this node is a cross-community bridge._
- **What connects `REPO`, `TOKEN`, `PASTE` to the rest of the system?**
  _27 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06707317073170732 - nodes in this community are weakly interconnected._
- **Why does `AppGraph` connect `EditorViewModel.kt` to `EditorScreen.kt`, `BackupUi.kt`, `HistoryScreen.kt`, `TextDao`, `LibraryViewModel.kt`, `Backup.kt`, `RhymeUi.kt`?**
  _High betweenness centrality (0.096) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.062388591800356503 - nodes in this community are weakly interconnected._
- **Why does `Backup` connect `Backup` to `MainActivity.kt`, `EditorScreen.kt`, `TextEntity`, `EditorViewModel.kt`, `Backup.kt`, `.push`, `.write`, `Item`?**
  _High betweenness centrality (0.081) - this node is a cross-community bridge._
- **Should `LibraryScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05204872646733112 - nodes in this community are weakly interconnected._