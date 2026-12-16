# Graph Report - Noterial  (2026-12-16)

## Corpus Check
- 70 files · ~48,096 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 25 file(s) not represented in the graph (top: .xml 16, (none) 4, .pro 1)
- WARNING: 25 of 95 files seen (26%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1362 nodes · 3711 edges · 54 communities (29 shown, 25 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 129 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `69a913b0`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MainActivity.kt
- steps
- ColorNoteImportFlow
- LibraryScreen.kt
- CLAUDE.md
- Noterial
- BackupUi.kt
- EditorViewModel
- SyncLogic.kt
- RhymeUi.kt
- SyncLogicTest.kt
- TextEntity
- Updater.kt
- ShareInstruScreen.kt
- Backup.kt
- RhymeWave.kt
- RhymeEngine
- QuickIdeaActivity.kt
- ColorNoteImport
- .push
- Backup
- GitHub.kt
- MemoUi.kt
- UpdateUi.kt
- Rature.kt
- Page
- YouTubeMiniPlayer
- BeatMeter
- AudioViewModel.kt
- Prompter.kt
- AppGraph
- InstruService
- gitBlobSha
- AudioLogic.kt
- AboutScreen.kt
- ColorNoteImportUi.kt
- MorphingBadge
- AudioLogicTest
- IdeaContent
- IdeaWidget
- .init
- HistoryScreen.kt
- Common.kt

## God Nodes (most connected - your core abstractions)
1. `Backup` - 43 edges
2. `EditorViewModel` - 39 edges
3. `TextEntity` - 36 edges
4. `BlockEntity` - 33 edges
5. `TextDao` - 30 edges
6. `AppGraph` - 26 edges
7. `ColorNoteImport` - 25 edges
8. `EditorScreen()` - 25 edges
9. `rememberReducedMotion()` - 23 edges
10. `BackupDao` - 21 edges

## Surprising Connections (you probably didn't know these)
- `setInstru()` --calls--> `isYouTube()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/AudioViewModel.kt → app/src/main/java/io/karelisio/noterial/audio/YouTube.kt
- `YouTubeMiniPlayer()` --indirect_call--> `youTubeId()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/YouTubePlayer.kt → app/src/main/java/io/karelisio/noterial/audio/YouTube.kt
- `MiniPlayer()` --calls--> `openYouTube()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/YouTubePlayer.kt → app/src/main/java/io/karelisio/noterial/audio/YouTube.kt
- `MiniPlayer()` --calls--> `youTubeWatchUrl()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/YouTubePlayer.kt → app/src/main/java/io/karelisio/noterial/audio/YouTube.kt
- `InstruBar()` --calls--> `formatDuration()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/InstruBar.kt → app/src/main/java/io/karelisio/noterial/audio/AudioLogic.kt

## Import Cycles
- None detected.

## Communities (54 total, 25 thin omitted)

### Community 0 - "MainActivity.kt"
Cohesion: 0.05
Nodes (20): hasMorphe(), isYouTube(), openYouTube(), youTubeId(), youTubeLink(), youTubeWatchUrl(), BackupConnect, Editor (+12 more)

### Community 1 - "steps"
Cohesion: 0.06
Nodes (29): runs-on, steps, concurrency, group, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_PASSWORD, GH_TOKEN (+21 more)

### Community 2 - "ColorNoteImportFlow"
Cohesion: 0.18
Nodes (8): ColorNoteImportViewModel, ImportState, AskPassword, Done, Failed, Idle, Reading, Writing

### Community 3 - "LibraryScreen.kt"
Cohesion: 0.06
Nodes (4): LibraryScreen(), SectionLabel(), SelectionBar(), SortMenu()

### Community 4 - "CLAUDE.md"
Cohesion: 0.29
Nodes (5): Architecture (`app/src/main/java/io/karelisio/noterial`), Commandes, Délégation, graphify, Standards

### Community 6 - "Noterial"
Cohesion: 0.33
Nodes (5): Choix faits quand la demande laissait le choix, Guide pour un ami, Licences, Noterial, Étapes manuelles (mainteneur)

### Community 7 - "BackupUi.kt"
Cohesion: 0.06
Nodes (30): BackupSettings(), BusyButton(), ChooseStep(), clearText(), ConnectStep, CHOOSE, PASTE, RECOVER (+22 more)

### Community 8 - "EditorViewModel"
Cohesion: 0.08
Nodes (10): BlockType, COUPLET, INTRO, OUTRO, PONT, REFRAIN, VRAC, EditorViewModel (+2 more)

### Community 12 - "SyncLogic.kt"
Cohesion: 0.13
Nodes (11): folderName(), Merge, merge(), COPY, IMPORT, SAME, Plan, plan() (+3 more)

### Community 13 - "RhymeUi.kt"
Cohesion: 0.07
Nodes (8): RhymeBar(), RhymeChip(), rhymeColors(), rhymeHighlights(), RhymeSheet(), rhymesOf(), SyllableGutter(), cardColor()

### Community 14 - "SyncLogicTest.kt"
Cohesion: 0.08
Nodes (14): ftsQuery(), endWords(), repeatedEnds(), rhymePairs(), usedElsewhere(), DiffKind, ADDED, REMOVED (+6 more)

### Community 15 - "TextEntity"
Cohesion: 0.05
Nodes (17): githubCopy(), BackupDao, BlockEntity, blockLabel(), LibraryItem, RecentInstru, SyncEntity, TextEntity (+9 more)

### Community 16 - "Updater.kt"
Cohesion: 0.06
Nodes (22): LibraryViewModel, Sort, COLOR, CREATED, TITLE, UPDATED, checkDue(), compareVersions() (+14 more)

### Community 18 - "Backup.kt"
Cohesion: 0.07
Nodes (4): BackupWorker, RemoteScan, RemoteText, Result

### Community 20 - "RhymeWave.kt"
Cohesion: 0.13
Nodes (5): drawWave(), Placed, RhymeWave, RhymeWaveOverlay(), wordCenters()

### Community 21 - "RhymeEngine"
Cohesion: 0.13
Nodes (12): isVowelLetter(), Phonetizer, rules(), syllableCount(), Analysis, Rhyme, RhymeEngine, RhymeQuality (+4 more)

### Community 23 - "ColorNoteImport"
Cohesion: 0.07
Nodes (8): ColorNoteImport, Failure, Note, Reason, DAMAGED, NOT_COLORNOTE, WRONG_PASSWORD, ColorNoteImportTest

### Community 25 - "Backup"
Cohesion: 0.17
Nodes (3): Backup, Item, BackupState

### Community 28 - "MemoUi.kt"
Cohesion: 0.12
Nodes (6): formatDuration(), BlockMemos(), Elapsed(), MemoRow(), Recorder(), RecordingDot()

### Community 29 - "UpdateUi.kt"
Cohesion: 0.11
Nodes (12): click(), confirm(), grab(), haptic(), OnChange(), reject(), tick(), Actions() (+4 more)

### Community 32 - "Page"
Cohesion: 0.22
Nodes (9): Page, BATTERY, COPY, GITHUB, IMPORT, INSTALL, INTRO, MIC (+1 more)

### Community 33 - "YouTubeMiniPlayer"
Cohesion: 0.32
Nodes (3): MiniPlayer(), playerView(), YouTubeMiniPlayer()

### Community 36 - "AudioViewModel.kt"
Cohesion: 0.07
Nodes (10): applyLoop(), attachYouTube(), js(), nextLoopStep(), pause(), play(), pollYouTube(), seekTo() (+2 more)

### Community 39 - "AppGraph"
Cohesion: 0.12
Nodes (4): deleteOrphanMemos(), AppGraph, NoterialApp, Lexique

### Community 44 - "AudioLogic.kt"
Cohesion: 0.13
Nodes (11): formatSpeed(), Memo, memoDir(), memoFile(), memosOf(), snapSpeed(), tapTempo(), changeSpeed() (+3 more)

### Community 48 - "ColorNoteImportUi.kt"
Cohesion: 0.18
Nodes (5): Busy(), ColorNoteImportFlow(), ColorNoteImportScreen(), Panel(), PasswordDialog()

### Community 49 - "MorphingBadge"
Cohesion: 0.11
Nodes (12): AnimatedCheck(), AppPermission, BATTERY, INSTALL, MIC, NOTIFICATIONS, MorphingBadge(), MorphShape (+4 more)

### Community 60 - "HistoryScreen.kt"
Cohesion: 0.16
Nodes (7): DiffView(), formatDate(), HistoryScreen(), Legend(), plain(), Quad, VersionCard()

### Community 61 - "Common.kt"
Cohesion: 0.11
Nodes (11): cascade(), EmptyIllustration(), EmptyState(), rememberReducedMotion(), SaveStatus, ERROR, PENDING, SAVED (+3 more)

## Knowledge Gaps
- **48 isolated node(s):** `Checking`, `Idle`, `UpToDate`, `Idle`, `Reading` (+43 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 402 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **25 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppGraph` connect `AppGraph` to `IdeaWidget.kt`, `Prompter.kt`, `EditorScreen.kt`, `BackupUi.kt`, `TrashScreen.kt`, `AudioLogic.kt`, `RhymeUi.kt`, `AboutScreen.kt`, `TextEntity`, `ColorNoteImportUi.kt`, `ShareInstruScreen.kt`, `Backup.kt`, `Updater.kt`, `MorphingBadge`, `QuickIdeaActivity.kt`, `HistoryScreen.kt`, `UpdateUi.kt`?**
  _High betweenness centrality (0.096) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EditorViewModel` (e.g. with `EditorScreen()` and `History`) actually correct?**
  _`EditorViewModel` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Checking`, `Idle`, `UpToDate` to the rest of the system?**
  _48 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.053551912568306013 - nodes in this community are weakly interconnected._
- **Why does `TextEntity` connect `TextEntity` to `LibraryScreen.kt`, `EditorViewModel`, `SyncLogic.kt`, `SyncLogicTest.kt`, `Updater.kt`, `ShareInstruScreen.kt`, `Backup.kt`, `QuickIdeaActivity.kt`, `ColorNoteImport`?**
  _High betweenness centrality (0.058) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.062388591800356503 - nodes in this community are weakly interconnected._
- **Why does `Backup` connect `Backup` to `MainActivity.kt`, `.init`, `EditorScreen.kt`, `AppGraph`, `BackupUi.kt`, `SyncLogic.kt`, `TextEntity`, `Backup.kt`, `.push`, `.write`, `GitHub.kt`?**
  _High betweenness centrality (0.045) - this node is a cross-community bridge._