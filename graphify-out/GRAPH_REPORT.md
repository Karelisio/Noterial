# Graph Report - agent-a262093d3e49f0bf4  (2026-12-15)

## Corpus Check
- 61 files · ~39,892 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 25 file(s) not represented in the graph (top: .xml 16, (none) 4, .pro 1)
- WARNING: 25 of 86 files seen (29%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1228 nodes · 3218 edges · 55 communities (24 shown, 31 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 96 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `aa4d52fe`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MainActivity.kt
- steps
- CLAUDE.md
- Noterial
- BackupUi.kt
- EditorViewModel
- SyncLogic.kt
- TextEntity
- Updater.kt
- TextDao
- LibraryViewModel.kt
- Page
- Backup.kt
- RhymeWave.kt
- RhymeEngine
- ColorNoteImport
- .push
- Backup
- Permissions.kt
- GitHub.kt
- RhymeUi.kt
- DiffKind
- BeatMeter
- AudioViewModel
- BackupDao
- AudioLogic.kt
- Entities.kt
- AudioLogicTest
- InstruBar
- AppGraph
- DiffView
- BlockMemos
- .init
- Lexique
- IdeaContent
- IdeaWidget
- ftsQuery
- Item

## God Nodes (most connected - your core abstractions)
1. `Backup` - 43 edges
2. `EditorViewModel` - 36 edges
3. `AudioViewModel` - 35 edges
4. `TextEntity` - 34 edges
5. `BlockEntity` - 31 edges
6. `TextDao` - 27 edges
7. `ColorNoteImport` - 25 edges
8. `AppGraph` - 22 edges
9. `BackupDao` - 21 edges
10. `EditorScreen()` - 20 edges

## Surprising Connections (you probably didn't know these)
- `RecordingDot()` --calls--> `rememberReducedMotion()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/MemoUi.kt → app/src/main/java/io/karelisio/noterial/audio/InstruBar.kt
- `PrompterOverlay()` --calls--> `rememberReducedMotion()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/Prompter.kt → app/src/main/java/io/karelisio/noterial/audio/InstruBar.kt
- `InstruBar()` --calls--> `formatDuration()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/InstruBar.kt → app/src/main/java/io/karelisio/noterial/audio/AudioLogic.kt
- `InstruBar()` --calls--> `formatSpeed()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/InstruBar.kt → app/src/main/java/io/karelisio/noterial/audio/AudioLogic.kt
- `EmptyIllustration()` --calls--> `MorphShape`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/Common.kt → app/src/main/java/io/karelisio/noterial/ui/Permissions.kt

## Import Cycles
- None detected.

## Communities (55 total, 31 thin omitted)

### Community 0 - "MainActivity.kt"
Cohesion: 0.06
Nodes (17): Busy(), ColorNoteImportFlow(), ColorNoteImportScreen(), Panel(), PasswordDialog(), BackupConnect, Editor, ImportColorNote (+9 more)

### Community 1 - "steps"
Cohesion: 0.06
Nodes (29): runs-on, steps, concurrency, group, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_PASSWORD, GH_TOKEN (+21 more)

### Community 4 - "CLAUDE.md"
Cohesion: 0.29
Nodes (5): Architecture (`app/src/main/java/io/karelisio/noterial`), Commandes, Délégation, graphify, Standards

### Community 6 - "Noterial"
Cohesion: 0.33
Nodes (5): Choix faits quand la demande laissait le choix, Guide pour un ami, Licences, Noterial, Étapes manuelles (mainteneur)

### Community 7 - "BackupUi.kt"
Cohesion: 0.07
Nodes (30): BackupSettings(), BusyButton(), ChooseStep(), clearText(), ConnectStep, CHOOSE, PASTE, RECOVER (+22 more)

### Community 8 - "EditorViewModel"
Cohesion: 0.07
Nodes (12): BlockType, COUPLET, INTRO, OUTRO, PONT, REFRAIN, VRAC, EditorViewModel (+4 more)

### Community 12 - "SyncLogic.kt"
Cohesion: 0.13
Nodes (11): folderName(), Merge, merge(), COPY, IMPORT, SAME, Plan, plan() (+3 more)

### Community 13 - "TextEntity"
Cohesion: 0.16
Nodes (8): githubCopy(), BlockEntity, blockLabel(), TextEntity, MarkdownCodec, Doc, saveIdea(), MarkdownCodecTest

### Community 14 - "Updater.kt"
Cohesion: 0.09
Nodes (20): checkDue(), compareVersions(), parseRelease(), Release, Updater, UpdateReceiver, UpdateState, Available (+12 more)

### Community 16 - "LibraryViewModel.kt"
Cohesion: 0.07
Nodes (17): EmptyIllustration(), EmptyState(), SaveStatus, ERROR, PENDING, SAVED, SENT, SaveStatusChip() (+9 more)

### Community 17 - "Page"
Cohesion: 0.10
Nodes (15): Page, BATTERY, COPY, GITHUB, IMPORT, INSTALL, INTRO, MIC (+7 more)

### Community 18 - "Backup.kt"
Cohesion: 0.07
Nodes (3): BackupWorker, RemoteScan, RemoteText

### Community 20 - "RhymeWave.kt"
Cohesion: 0.06
Nodes (15): rememberReducedMotion(), EditorScreen(), RhymeBar(), RhymeChip(), rhymeColors(), rhymeHighlights(), RhymeSheet(), rhymesOf() (+7 more)

### Community 21 - "RhymeEngine"
Cohesion: 0.11
Nodes (12): isVowelLetter(), Phonetizer, rules(), syllableCount(), Analysis, Rhyme, RhymeEngine, RhymeQuality (+4 more)

### Community 23 - "ColorNoteImport"
Cohesion: 0.07
Nodes (17): ColorNoteImport, Failure, Note, Reason, DAMAGED, NOT_COLORNOTE, WRONG_PASSWORD, Result (+9 more)

### Community 26 - "Permissions.kt"
Cohesion: 0.08
Nodes (6): AnimatedCheck(), MorphingBadge(), MorphShape, PermissionAction(), PermissionsScreen(), rememberPermissions()

### Community 30 - "DiffKind"
Cohesion: 0.27
Nodes (7): DiffKind, ADDED, REMOVED, SAME, DiffLine, lineDiff(), LineDiffTest

### Community 36 - "AudioViewModel"
Cohesion: 0.23
Nodes (3): AudioViewModel, Prompter(), PrompterOverlay()

### Community 38 - "AudioLogic.kt"
Cohesion: 0.27
Nodes (4): Memo, memoDir(), memoFile(), MemoRow()

### Community 41 - "Entities.kt"
Cohesion: 0.19
Nodes (4): SyncEntity, TextFts, VersionEntity, NoterialDb

### Community 42 - "AudioLogicTest"
Cohesion: 0.18
Nodes (6): AbLoop, formatDuration(), formatSpeed(), memosOf(), snapSpeed(), AudioLogicTest

### Community 44 - "AppGraph"
Cohesion: 0.18
Nodes (3): deleteOrphanMemos(), AppGraph, NoterialApp

### Community 46 - "DiffView"
Cohesion: 0.29
Nodes (7): DiffView(), formatDate(), HistoryScreen(), Legend(), plain(), Quad, VersionCard()

### Community 47 - "BlockMemos"
Cohesion: 0.67
Nodes (4): BlockMemos(), Elapsed(), Recorder(), RecordingDot()

## Knowledge Gaps
- **47 isolated node(s):** `RICHE`, `SUFFISANTE`, `ASSONANCE`, `SAVED`, `PENDING` (+42 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 365 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **31 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppGraph` connect `AppGraph` to `IdeaWidget.kt`, `BackupDao`, `EditorScreen.kt`, `BackupUi.kt`, `QuickIdeaActivity.kt`, `AudioLogicTest`, `Updater.kt`, `TextDao`, `LibraryViewModel.kt`, `Lexique`, `Backup.kt`, `HistoryScreen.kt`, `Permissions.kt`, `HistoryScreen.kt`, `RhymeUi.kt`, `Prompter.kt`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EditorViewModel` (e.g. with `EditorScreen()` and `History`) actually correct?**
  _`EditorViewModel` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `RICHE`, `SUFFISANTE`, `ASSONANCE` to the rest of the system?**
  _47 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05952380952380952 - nodes in this community are weakly interconnected._
- **Why does `AudioViewModel` connect `AudioViewModel` to `AudioViewModel.kt`, `BeatMeter`, `EditorScreen.kt`, `AudioLogic.kt`, `AudioLogicTest`, `InstruBar`, `BlockMemos`, `RhymeWave.kt`?**
  _High betweenness centrality (0.084) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.062388591800356503 - nodes in this community are weakly interconnected._
- **Why does `TextEntity` connect `TextEntity` to `LibraryScreen.kt`, `BackupDao`, `QuickIdeaActivity.kt`, `ColorNoteImport.kt`, `Entities.kt`, `EditorViewModel`, `SyncLogic.kt`, `SyncLogicTest.kt`, `DiffView`, `TextDao`, `LibraryViewModel.kt`, `Backup.kt`, `ColorNoteImport`, `Prompter.kt`?**
  _High betweenness centrality (0.064) - this node is a cross-community bridge._