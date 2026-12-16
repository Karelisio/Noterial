# Graph Report - Noterial  (2026-12-16)

## Corpus Check
- 69 files · ~46,192 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 25 file(s) not represented in the graph (top: .xml 16, (none) 4, .pro 1)
- WARNING: 25 of 94 files seen (27%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1342 nodes · 3679 edges · 69 communities (33 shown, 36 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 128 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b9d17813`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- steps
- ColorNoteImportFlow
- CLAUDE.md
- Noterial
- BackupUi.kt
- EditorViewModel
- SyncLogic.kt
- Theme.kt
- SyncLogicTest.kt
- Query
- Updater.kt
- Backup.kt
- RhymeWave.kt
- RhymeEngine
- ColorNoteImport
- .push
- Backup
- Permissions.kt
- GitHub.kt
- Permissions.kt
- SaveStatus
- EditorViewModel.kt
- TextEntity
- TextDao
- BeatMeter
- AppGraph
- endWords
- InstruBar
- AudioViewModel
- LibraryViewModel.kt
- AudioLogic.kt
- BackupUi.kt
- .encode
- MorphingBadge
- AudioLogicTest
- DiffKind
- Lexique
- NoterialNav
- IdeaContent
- IdeaWidget
- Recorder
- .init
- DiffView
- rememberReducedMotion
- History
- LibraryItem
- .items
- LibraryScreen
- ShareInstruScreen
- TextDao.kt
- .onCreate

## God Nodes (most connected - your core abstractions)
1. `Backup` - 43 edges
2. `EditorViewModel` - 37 edges
3. `TextEntity` - 36 edges
4. `AudioViewModel` - 35 edges
5. `BlockEntity` - 33 edges
6. `TextDao` - 29 edges
7. `EditorScreen()` - 27 edges
8. `AppGraph` - 26 edges
9. `ColorNoteImport` - 25 edges
10. `rememberReducedMotion()` - 22 edges

## Surprising Connections (you probably didn't know these)
- `YouTubeBar()` --calls--> `InstruMenu()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/YouTubePlayer.kt → app/src/main/java/io/karelisio/noterial/audio/InstruBar.kt
- `EditorScreen()` --calls--> `EditorViewModel`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/EditorViewModel.kt
- `EditorScreen()` --calls--> `Placed`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/RhymeWave.kt
- `EditorScreen()` --calls--> `RhymeWave`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/RhymeWave.kt
- `EditorScreen()` --calls--> `RhymeWaveOverlay()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/RhymeWave.kt

## Import Cycles
- None detected.

## Communities (69 total, 36 thin omitted)

### Community 1 - "steps"
Cohesion: 0.06
Nodes (29): runs-on, steps, concurrency, group, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_PASSWORD, GH_TOKEN (+21 more)

### Community 2 - "ColorNoteImportFlow"
Cohesion: 0.12
Nodes (13): Busy(), ColorNoteImportFlow(), ColorNoteImportScreen(), ColorNoteImportViewModel, ImportState, AskPassword, Done, Failed (+5 more)

### Community 4 - "CLAUDE.md"
Cohesion: 0.29
Nodes (5): Architecture (`app/src/main/java/io/karelisio/noterial`), Commandes, Délégation, graphify, Standards

### Community 6 - "Noterial"
Cohesion: 0.33
Nodes (5): Choix faits quand la demande laissait le choix, Guide pour un ami, Licences, Noterial, Étapes manuelles (mainteneur)

### Community 7 - "BackupUi.kt"
Cohesion: 0.08
Nodes (31): BackupSettings(), BusyButton(), ChooseStep(), ConnectStep, CHOOSE, PASTE, RECOVER, REPO (+23 more)

### Community 12 - "SyncLogic.kt"
Cohesion: 0.11
Nodes (15): Item, folderName(), gitBlobSha(), githubCopy(), memosDir(), Merge, merge(), COPY (+7 more)

### Community 16 - "Updater.kt"
Cohesion: 0.08
Nodes (20): checkDue(), compareVersions(), parseRelease(), Release, Updater, UpdateReceiver, UpdateState, Available (+12 more)

### Community 18 - "Backup.kt"
Cohesion: 0.08
Nodes (3): BackupWorker, RemoteScan, RemoteText

### Community 20 - "RhymeWave.kt"
Cohesion: 0.09
Nodes (6): drawWave(), Placed, RhymeWave, RhymeWaveOverlay(), wordCenters(), rature()

### Community 21 - "RhymeEngine"
Cohesion: 0.06
Nodes (29): hasMorphe(), isYouTube(), openInMorphe(), youTubeId(), youTubeLink(), MiniPlayer(), YouTubeBar(), YouTubeMiniPlayer() (+21 more)

### Community 23 - "ColorNoteImport"
Cohesion: 0.08
Nodes (8): ColorNoteImport, Failure, Note, Reason, DAMAGED, NOT_COLORNOTE, WRONG_PASSWORD, ColorNoteImportTest

### Community 25 - "Backup"
Cohesion: 0.19
Nodes (4): Backup, BackupState, clearText(), Result

### Community 26 - "Permissions.kt"
Cohesion: 0.05
Nodes (7): AppGraph, click(), confirm(), grab(), haptic(), reject(), tick()

### Community 30 - "SaveStatus"
Cohesion: 0.40
Nodes (5): SaveStatus, ERROR, PENDING, SAVED, SENT

### Community 31 - "EditorViewModel.kt"
Cohesion: 0.14
Nodes (7): BlockType, COUPLET, INTRO, OUTRO, PONT, REFRAIN, VRAC

### Community 32 - "TextEntity"
Cohesion: 0.16
Nodes (5): SyncEntity, TextFts, TitledBlock, VersionEntity, NoterialDb

### Community 33 - "TextDao"
Cohesion: 0.20
Nodes (5): BlockEntity, TextEntity, TextDao, Doc, saveIdea()

### Community 40 - "endWords"
Cohesion: 0.35
Nodes (5): endWords(), repeatedEnds(), rhymePairs(), usedElsewhere(), RepeatsTest

### Community 41 - "InstruBar"
Cohesion: 0.31
Nodes (4): formatSpeed(), snapSpeed(), InstruBar(), InstruMenu()

### Community 42 - "AudioViewModel"
Cohesion: 0.20
Nodes (4): AudioViewModel, Prompter(), PrompterOverlay(), blockLabel()

### Community 43 - "LibraryViewModel.kt"
Cohesion: 0.11
Nodes (6): LibraryViewModel, Sort, COLOR, CREATED, TITLE, UPDATED

### Community 44 - "AudioLogic.kt"
Cohesion: 0.28
Nodes (3): Memo, memoDir(), memoFile()

### Community 45 - "BackupUi.kt"
Cohesion: 0.05
Nodes (4): AboutScreen(), lexiqueCredit(), OnChange(), UpdateCheckItem()

### Community 49 - "MorphingBadge"
Cohesion: 0.08
Nodes (21): playerView(), Page, BATTERY, COPY, GITHUB, IMPORT, INSTALL, INTRO (+13 more)

### Community 50 - "AudioLogicTest"
Cohesion: 0.36
Nodes (3): AbLoop, memosOf(), AudioLogicTest

### Community 51 - "DiffKind"
Cohesion: 0.27
Nodes (7): DiffKind, ADDED, REMOVED, SAME, DiffLine, lineDiff(), LineDiffTest

### Community 53 - "NoterialNav"
Cohesion: 0.29
Nodes (7): BackupConnect, Editor, ImportColorNote, NoterialNav(), ShareInstru, VersionHistory, SettingsScreen()

### Community 57 - "Recorder"
Cohesion: 0.50
Nodes (6): formatDuration(), BlockMemos(), Elapsed(), MemoRow(), Recorder(), RecordingDot()

### Community 60 - "DiffView"
Cohesion: 0.33
Nodes (7): DiffView(), formatDate(), HistoryScreen(), Legend(), plain(), Quad, VersionCard()

### Community 61 - "rememberReducedMotion"
Cohesion: 0.36
Nodes (6): cascade(), EmptyIllustration(), EmptyState(), rememberReducedMotion(), SaveStatusChip(), sharedContainer()

### Community 64 - ".items"
Cohesion: 0.40
Nodes (3): ArchiveScreen(), ConfirmDialog(), TrashScreen()

### Community 65 - "LibraryScreen"
Cohesion: 0.53
Nodes (4): LibraryScreen(), SectionLabel(), SelectionBar(), SortMenu()

### Community 66 - "ShareInstruScreen"
Cohesion: 0.40
Nodes (3): copyInstru(), displayName(), ShareInstruScreen()

## Knowledge Gaps
- **48 isolated node(s):** `Checking`, `Idle`, `UpToDate`, `Idle`, `Reading` (+43 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 385 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **36 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppGraph` connect `Permissions.kt` to `EditorScreen.kt`, `Query`, `Updater.kt`, `ShareInstruScreen.kt`, `Backup.kt`, `QuickIdeaActivity.kt`, `Permissions.kt`, `RhymeUi.kt`, `EditorViewModel.kt`, `TextDao`, `IdeaWidget.kt`, `Prompter.kt`, `TrashScreen.kt`, `AppGraph`, `LibraryViewModel.kt`, `AudioLogic.kt`, `BackupUi.kt`, `HistoryScreen.kt`, `Onboarding.kt`, `Lexique`?**
  _High betweenness centrality (0.098) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EditorViewModel` (e.g. with `EditorScreen()` and `History`) actually correct?**
  _`EditorViewModel` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Checking`, `Idle`, `UpToDate` to the rest of the system?**
  _48 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.1 - nodes in this community are weakly interconnected._
- **Why does `TextEntity` connect `TextDao` to `TextEntity`, `TextDao.kt`, `LibraryScreen.kt`, `EditorViewModel`, `LibraryViewModel.kt`, `SyncLogic.kt`, `EditorViewModel.kt`, `SyncLogicTest.kt`, `Query`, `.encode`, `ShareInstruScreen.kt`, `Backup.kt`, `QuickIdeaActivity.kt`, `ColorNoteImport`, `DiffView`, `LibraryItem`?**
  _High betweenness centrality (0.073) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.062388591800356503 - nodes in this community are weakly interconnected._
- **Why does `Backup` connect `Backup` to `.items`, `TextEntity`, `MainActivity.kt`, `.init`, `EditorScreen.kt`, `BackupUi.kt`, `EditorViewModel`, `AppGraph`, `SyncLogic.kt`, `Onboarding.kt`, `Backup.kt`, `.push`, `.write`, `GitHub.kt`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._