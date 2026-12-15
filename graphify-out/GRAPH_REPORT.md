# Graph Report - agent-ac20f6426cf6f834d  (2026-12-15)

## Corpus Check
- 52 files · ~32,143 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 21 file(s) not represented in the graph (top: .xml 12, (none) 4, .pro 1)
- WARNING: 21 of 73 files seen (29%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1035 nodes · 2512 edges · 50 communities (23 shown, 27 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 78 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `52b8018f`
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
- Backup.kt
- RhymeUi.kt
- RhymeEngine
- ColorNoteImport
- .push
- Backup
- GitHub.kt
- .items
- ColorNoteImportFlow
- BeatMeter
- SyncLogicTest
- AudioViewModel
- .encode
- AudioLogic.kt
- SyncLogic.kt
- AudioLogicTest
- InstruBar
- BlockMemos
- .init
- ConnectStep

## God Nodes (most connected - your core abstractions)
1. `Backup` - 39 edges
2. `EditorViewModel` - 36 edges
3. `AudioViewModel` - 35 edges
4. `TextEntity` - 32 edges
5. `BlockEntity` - 29 edges
6. `TextDao` - 26 edges
7. `ColorNoteImport` - 25 edges
8. `BackupDao` - 21 edges
9. `ColorNoteImportTest` - 20 edges
10. `AppGraph` - 17 edges

## Surprising Connections (you probably didn't know these)
- `InstruBar()` --calls--> `formatSpeed()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/InstruBar.kt → app/src/main/java/io/karelisio/noterial/audio/AudioLogic.kt
- `InstruBar()` --calls--> `formatDuration()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/InstruBar.kt → app/src/main/java/io/karelisio/noterial/audio/AudioLogic.kt
- `Elapsed()` --calls--> `formatDuration()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/MemoUi.kt → app/src/main/java/io/karelisio/noterial/audio/AudioLogic.kt
- `MemoRow()` --calls--> `formatDuration()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/MemoUi.kt → app/src/main/java/io/karelisio/noterial/audio/AudioLogic.kt
- `AudioViewModel` --calls--> `BeatMeter`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/AudioViewModel.kt → app/src/main/java/io/karelisio/noterial/audio/BeatMeter.kt

## Import Cycles
- None detected.

## Communities (50 total, 27 thin omitted)

### Community 0 - "MainActivity.kt"
Cohesion: 0.06
Nodes (19): Busy(), ColorNoteImportFlow(), ColorNoteImportScreen(), Panel(), PasswordDialog(), BackupConnect, Editor, ImportColorNote (+11 more)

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
Cohesion: 0.16
Nodes (20): BackupSettings(), BusyButton(), ChooseStep(), clearText(), ErrorCard(), GitHubConnectFlow(), GitHubConnectScreen(), GitHubConnectViewModel (+12 more)

### Community 8 - "EditorViewModel"
Cohesion: 0.05
Nodes (24): BlockType, COUPLET, INTRO, OUTRO, PONT, REFRAIN, VRAC, Doc (+16 more)

### Community 12 - "TextEntity"
Cohesion: 0.22
Nodes (7): githubCopy(), BlockEntity, SyncEntity, TextEntity, TextFts, VersionEntity, NoterialDb

### Community 15 - "TextDao"
Cohesion: 0.10
Nodes (3): BackupDao, LibraryItem, TextDao

### Community 16 - "LibraryViewModel.kt"
Cohesion: 0.06
Nodes (11): deleteOrphanMemos(), ftsQuery(), AppGraph, NoterialApp, Lexique, LibraryViewModel, Sort, CREATED (+3 more)

### Community 18 - "Backup.kt"
Cohesion: 0.07
Nodes (3): BackupWorker, RemoteScan, RemoteText

### Community 21 - "RhymeEngine"
Cohesion: 0.06
Nodes (26): isVowelLetter(), Phonetizer, rules(), syllableCount(), Analysis, Rhyme, RhymeEngine, RhymeQuality (+18 more)

### Community 23 - "ColorNoteImport"
Cohesion: 0.11
Nodes (9): ColorNoteImport, Failure, Note, Reason, DAMAGED, NOT_COLORNOTE, WRONG_PASSWORD, Result (+1 more)

### Community 29 - ".items"
Cohesion: 0.18
Nodes (3): Item, gitBlobSha(), memosDir()

### Community 30 - "ColorNoteImportFlow"
Cohesion: 0.18
Nodes (8): ColorNoteImportViewModel, ImportState, AskPassword, Done, Failed, Idle, Reading, Writing

### Community 35 - "SyncLogicTest"
Cohesion: 0.23
Nodes (5): folderName(), Plan, slug(), textPath(), SyncLogicTest

### Community 36 - "AudioViewModel"
Cohesion: 0.22
Nodes (3): AudioViewModel, Prompter(), PrompterOverlay()

### Community 37 - ".encode"
Cohesion: 0.23
Nodes (4): blockLabel(), MarkdownCodec, plain(), MarkdownCodecTest

### Community 38 - "AudioLogic.kt"
Cohesion: 0.19
Nodes (5): Memo, memoDir(), memoFile(), memosOf(), MemoRow()

### Community 41 - "SyncLogic.kt"
Cohesion: 0.17
Nodes (6): Merge, merge(), COPY, IMPORT, SAME, plan()

### Community 42 - "AudioLogicTest"
Cohesion: 0.31
Nodes (4): AbLoop, formatDuration(), formatSpeed(), AudioLogicTest

### Community 43 - "InstruBar"
Cohesion: 0.29
Nodes (4): snapSpeed(), InstruBar(), InstruMenu(), rememberReducedMotion()

### Community 47 - "BlockMemos"
Cohesion: 0.67
Nodes (4): BlockMemos(), Elapsed(), Recorder(), RecordingDot()

### Community 49 - "ConnectStep"
Cohesion: 0.33
Nodes (6): ConnectStep, CHOOSE, PASTE, RECOVER, REPO, TOKEN

## Knowledge Gaps
- **32 isolated node(s):** `Idle`, `Reading`, `COPY`, `IMPORT`, `SAME` (+27 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 342 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **27 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppGraph` connect `LibraryViewModel.kt` to `EditorScreen.kt`, `AudioLogic.kt`, `ColorNoteImportUi.kt`, `EditorViewModel.kt`, `HistoryScreen.kt`, `TextDao`, `Backup.kt`, `RhymeUi.kt`, `BackupUi.kt`, `Prompter.kt`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EditorViewModel` (e.g. with `EditorScreen()` and `History`) actually correct?**
  _`EditorViewModel` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Idle`, `Reading`, `COPY` to the rest of the system?**
  _32 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05731523378582202 - nodes in this community are weakly interconnected._
- **Why does `TextEntity` connect `TextEntity` to `SyncLogicTest`, `LibraryScreen.kt`, `.encode`, `EditorViewModel`, `SyncLogic.kt`, `EditorViewModel.kt`, `SyncLogicTest.kt`, `TextDao`, `LibraryViewModel.kt`, `ColorNoteImport.kt`, `Backup.kt`, `ColorNoteImport`?**
  _High betweenness centrality (0.074) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.062388591800356503 - nodes in this community are weakly interconnected._
- **Why does `ColorNoteImport` connect `ColorNoteImport` to `ColorNoteImport.kt`, `ColorNoteImportFlow`?**
  _High betweenness centrality (0.067) - this node is a cross-community bridge._