# Graph Report - agent-a73fe1d9487fb3104  (2026-12-15)

## Corpus Check
- 45 files · ~26,690 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 21 file(s) not represented in the graph (top: .xml 12, (none) 4, .pro 1)
- WARNING: 21 of 66 files seen (32%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 885 nodes · 2060 edges · 32 communities (16 shown, 16 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 56 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `c95d42ab`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MainActivity.kt
- steps
- CLAUDE.md
- Noterial
- Composable
- EditorViewModel
- TextEntity
- Common.kt
- TextDao
- LibraryViewModel.kt
- ColorNoteImport.kt
- Backup.kt
- RhymeUi.kt
- RhymeEngine
- ColorNoteImport
- .push
- Backup
- DiffView
- GitHub.kt
- Item
- ColorNoteImportFlow

## God Nodes (most connected - your core abstractions)
1. `Backup` - 39 edges
2. `EditorViewModel` - 35 edges
3. `TextEntity` - 32 edges
4. `BlockEntity` - 27 edges
5. `TextDao` - 26 edges
6. `ColorNoteImport` - 25 edges
7. `BackupDao` - 21 edges
8. `ColorNoteImportTest` - 20 edges
9. `NoterialNav()` - 16 edges
10. `GitHub` - 16 edges

## Surprising Connections (you probably didn't know these)
- `Lexique` --calls--> `Phonetizer`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/rhyme/Lexique.kt → app/src/main/java/io/karelisio/noterial/rhyme/Phonetizer.kt
- `EditorViewModel` --calls--> `History`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorViewModel.kt → app/src/main/java/io/karelisio/noterial/ui/editor/History.kt
- `EditorScreen()` --calls--> `RhymeBar()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/RhymeUi.kt
- `EditorScreen()` --calls--> `rhymeColors()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/RhymeUi.kt
- `BackupConnect` --references--> `ConnectStep`  [EXTRACTED]
  app/src/main/java/io/karelisio/noterial/MainActivity.kt → app/src/main/java/io/karelisio/noterial/backup/BackupUi.kt

## Import Cycles
- None detected.

## Communities (32 total, 16 thin omitted)

### Community 0 - "MainActivity.kt"
Cohesion: 0.06
Nodes (14): BackupConnect, Editor, ImportColorNote, MainActivity, NoterialNav(), VersionHistory, AboutScreen(), lexiqueCredit() (+6 more)

### Community 1 - "steps"
Cohesion: 0.06
Nodes (29): runs-on, steps, concurrency, group, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_PASSWORD, GH_TOKEN (+21 more)

### Community 4 - "CLAUDE.md"
Cohesion: 0.29
Nodes (5): Architecture (`app/src/main/java/io/karelisio/noterial`), Commandes, Délégation, graphify, Standards

### Community 6 - "Noterial"
Cohesion: 0.33
Nodes (5): Choix faits quand la demande laissait le choix, Guide pour un ami, Licences, Noterial, Étapes manuelles (mainteneur)

### Community 7 - "Composable"
Cohesion: 0.12
Nodes (26): BackupSettings(), BusyButton(), ChooseStep(), clearText(), ConnectStep, CHOOSE, PASTE, RECOVER (+18 more)

### Community 8 - "EditorViewModel"
Cohesion: 0.09
Nodes (11): BlockType, COUPLET, INTRO, OUTRO, PONT, REFRAIN, VRAC, BlockItem() (+3 more)

### Community 12 - "TextEntity"
Cohesion: 0.06
Nodes (29): folderName(), githubCopy(), Merge, merge(), COPY, IMPORT, SAME, Plan (+21 more)

### Community 13 - "Common.kt"
Cohesion: 0.10
Nodes (8): EmptyState(), SaveStatus, ERROR, PENDING, SAVED, SENT, SaveStatusChip(), sharedContainer()

### Community 15 - "TextDao"
Cohesion: 0.10
Nodes (3): BackupDao, LibraryItem, TextDao

### Community 16 - "LibraryViewModel.kt"
Cohesion: 0.06
Nodes (9): ftsQuery(), AppGraph, NoterialApp, Lexique, LibraryViewModel, Sort, CREATED, TITLE (+1 more)

### Community 17 - "ColorNoteImport.kt"
Cohesion: 0.07
Nodes (3): History, FtsQueryTest, HistoryTest

### Community 21 - "RhymeEngine"
Cohesion: 0.09
Nodes (19): isVowelLetter(), Phonetizer, rules(), syllableCount(), Analysis, Rhyme, RhymeEngine, RhymeQuality (+11 more)

### Community 23 - "ColorNoteImport"
Cohesion: 0.11
Nodes (9): ColorNoteImport, Failure, Note, Reason, DAMAGED, NOT_COLORNOTE, WRONG_PASSWORD, Result (+1 more)

### Community 24 - ".push"
Cohesion: 0.21
Nodes (4): RemoteScan, RemoteText, GitHub, memosDir()

### Community 26 - "DiffView"
Cohesion: 0.27
Nodes (7): DiffKind, ADDED, REMOVED, SAME, DiffLine, lineDiff(), LineDiffTest

### Community 30 - "ColorNoteImportFlow"
Cohesion: 0.13
Nodes (13): Busy(), ColorNoteImportFlow(), ColorNoteImportScreen(), ColorNoteImportViewModel, ImportState, AskPassword, Done, Failed (+5 more)

## Knowledge Gaps
- **32 isolated node(s):** `NOT_COLORNOTE`, `WRONG_PASSWORD`, `DAMAGED`, `Idle`, `Reading` (+27 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 297 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **16 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TextEntity` connect `TextEntity` to `LibraryScreen.kt`, `EditorViewModel`, `TextDao`, `LibraryViewModel.kt`, `ColorNoteImport.kt`, `Backup.kt`, `ColorNoteImport`, `BackupUi.kt`?**
  _High betweenness centrality (0.114) - this node is a cross-community bridge._
- **What connects `NOT_COLORNOTE`, `WRONG_PASSWORD`, `DAMAGED` to the rest of the system?**
  _32 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06280193236714976 - nodes in this community are weakly interconnected._
- **Why does `AppGraph` connect `LibraryViewModel.kt` to `EditorScreen.kt`, `HistoryScreen.kt`, `TextDao`, `Backup.kt`, `RhymeUi.kt`, `AboutScreen.kt`, `BackupUi.kt`?**
  _High betweenness centrality (0.087) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.062388591800356503 - nodes in this community are weakly interconnected._
- **Why does `Backup` connect `Backup` to `MainActivity.kt`, `EditorScreen.kt`, `TextEntity`, `LibraryViewModel.kt`, `Backup.kt`, `.push`, `Item`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Should `LibraryScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05555555555555555 - nodes in this community are weakly interconnected._