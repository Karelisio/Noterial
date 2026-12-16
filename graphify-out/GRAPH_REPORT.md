# Graph Report - Noterial  (2026-12-16)

## Corpus Check
- 69 files · ~46,017 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 25 file(s) not represented in the graph (top: .xml 16, (none) 4, .pro 1)
- WARNING: 25 of 94 files seen (27%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1335 nodes · 3669 edges · 60 communities (35 shown, 25 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 128 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `37369127`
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
- SyncLogic.kt
- .scan
- HistoryScreen.kt
- TextDao
- Updater.kt
- YouTubePlayer.kt
- Backup.kt
- RhymeWave.kt
- RhymeEngine
- ShareInstruScreen.kt
- ColorNoteImport
- .push
- Backup
- GitHub.kt
- Common.kt
- RhymeUi.kt
- SaveStatus
- Permissions.kt
- TextEntity
- Onboarding.kt
- BeatMeter
- IdeaWidget.kt
- MemoUi.kt
- QuickIdeaActivity.kt
- Rature.kt
- InstruBar
- AudioViewModel
- EditorViewModel.kt
- AudioLogic.kt
- UpdateUi.kt
- RhymeEngineTest
- .encode
- ColorNoteImportUi.kt
- isYouTube
- .analyze
- Page
- endWords
- History
- CardColors.kt
- Recorder
- .init

## God Nodes (most connected - your core abstractions)
1. `Backup` - 43 edges
2. `EditorViewModel` - 37 edges
3. `TextEntity` - 36 edges
4. `AudioViewModel` - 35 edges
5. `BlockEntity` - 33 edges
6. `TextDao` - 29 edges
7. `AppGraph` - 26 edges
8. `EditorScreen()` - 25 edges
9. `ColorNoteImport` - 25 edges
10. `rememberReducedMotion()` - 22 edges

## Surprising Connections (you probably didn't know these)
- `AudioViewModel` --calls--> `BeatMeter`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/AudioViewModel.kt → app/src/main/java/io/karelisio/noterial/audio/BeatMeter.kt
- `YouTubeBar()` --calls--> `InstruMenu()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/YouTubePlayer.kt → app/src/main/java/io/karelisio/noterial/audio/InstruBar.kt
- `Elapsed()` --calls--> `formatDuration()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/MemoUi.kt → app/src/main/java/io/karelisio/noterial/audio/AudioLogic.kt
- `MemoRow()` --calls--> `formatDuration()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/MemoUi.kt → app/src/main/java/io/karelisio/noterial/audio/AudioLogic.kt
- `YouTubeMiniPlayer()` --indirect_call--> `youTubeId()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/YouTubePlayer.kt → app/src/main/java/io/karelisio/noterial/audio/YouTube.kt

## Import Cycles
- None detected.

## Communities (60 total, 25 thin omitted)

### Community 0 - "MainActivity.kt"
Cohesion: 0.07
Nodes (12): BackupConnect, Editor, ImportColorNote, MainActivity, NoterialNav(), ShareInstru, VersionHistory, ArchiveScreen() (+4 more)

### Community 1 - "steps"
Cohesion: 0.06
Nodes (29): runs-on, steps, concurrency, group, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_PASSWORD, GH_TOKEN (+21 more)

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
Cohesion: 0.09
Nodes (27): BackupSettings(), BusyButton(), ChooseStep(), clearText(), ConnectStep, CHOOSE, PASTE, RECOVER (+19 more)

### Community 12 - "SyncLogic.kt"
Cohesion: 0.12
Nodes (13): Item, folderName(), gitBlobSha(), Merge, merge(), COPY, IMPORT, SAME (+5 more)

### Community 13 - ".scan"
Cohesion: 0.28
Nodes (4): RemoteScan, RemoteText, githubCopy(), memosDir()

### Community 14 - "HistoryScreen.kt"
Cohesion: 0.10
Nodes (13): DiffKind, ADDED, REMOVED, SAME, DiffLine, DiffView(), formatDate(), HistoryScreen() (+5 more)

### Community 15 - "TextDao"
Cohesion: 0.06
Nodes (8): deleteOrphanMemos(), BackupDao, LibraryItem, TitledBlock, TextDao, AppGraph, NoterialApp, Lexique

### Community 16 - "Updater.kt"
Cohesion: 0.06
Nodes (24): ftsQuery(), LibraryViewModel, Sort, COLOR, CREATED, TITLE, UPDATED, checkDue() (+16 more)

### Community 17 - "YouTubePlayer.kt"
Cohesion: 0.11
Nodes (4): MiniPlayer(), playerView(), YouTubeBar(), YouTubeMiniPlayer()

### Community 20 - "RhymeWave.kt"
Cohesion: 0.12
Nodes (6): EditorScreen(), drawWave(), Placed, RhymeWave, RhymeWaveOverlay(), wordCenters()

### Community 21 - "RhymeEngine"
Cohesion: 0.31
Nodes (6): Rhyme, RhymeEngine, RhymeQuality, ASSONANCE, RICHE, SUFFISANTE

### Community 23 - "ColorNoteImport"
Cohesion: 0.05
Nodes (17): ColorNoteImport, Failure, Note, Reason, DAMAGED, NOT_COLORNOTE, WRONG_PASSWORD, Result (+9 more)

### Community 28 - "Common.kt"
Cohesion: 0.12
Nodes (6): cascade(), EmptyIllustration(), EmptyState(), rememberReducedMotion(), SaveStatusChip(), sharedContainer()

### Community 29 - "RhymeUi.kt"
Cohesion: 0.16
Nodes (7): RhymeBar(), RhymeChip(), rhymeColors(), rhymeHighlights(), RhymeSheet(), rhymesOf(), SyllableGutter()

### Community 30 - "SaveStatus"
Cohesion: 0.40
Nodes (5): SaveStatus, ERROR, PENDING, SAVED, SENT

### Community 31 - "Permissions.kt"
Cohesion: 0.12
Nodes (12): AnimatedCheck(), AppPermission, BATTERY, INSTALL, MIC, NOTIFICATIONS, MorphingBadge(), MorphShape (+4 more)

### Community 32 - "TextEntity"
Cohesion: 0.17
Nodes (9): BlockEntity, blockLabel(), SyncEntity, TextEntity, TextFts, VersionEntity, NoterialDb, Doc (+1 more)

### Community 33 - "Onboarding.kt"
Cohesion: 0.12
Nodes (3): Hero(), OnboardingScreen(), PageIndicator()

### Community 35 - "IdeaWidget.kt"
Cohesion: 0.07
Nodes (4): IdeaContent(), IdeaWidget, IdeaWidgetReceiver, TextRow()

### Community 38 - "MemoUi.kt"
Cohesion: 0.09
Nodes (7): click(), confirm(), grab(), haptic(), OnChange(), reject(), tick()

### Community 41 - "InstruBar"
Cohesion: 0.18
Nodes (7): AbLoop, formatDuration(), formatSpeed(), snapSpeed(), InstruBar(), InstruMenu(), AudioLogicTest

### Community 42 - "AudioViewModel"
Cohesion: 0.17
Nodes (3): AudioViewModel, Prompter(), PrompterOverlay()

### Community 43 - "EditorViewModel.kt"
Cohesion: 0.12
Nodes (7): BlockType, COUPLET, INTRO, OUTRO, PONT, REFRAIN, VRAC

### Community 44 - "AudioLogic.kt"
Cohesion: 0.19
Nodes (5): Memo, memoDir(), memoFile(), memosOf(), MemoRow()

### Community 45 - "UpdateUi.kt"
Cohesion: 0.07
Nodes (7): AboutScreen(), lexiqueCredit(), Actions(), Changelog(), inline(), UpdateCheckItem(), UpdateSheet()

### Community 47 - ".encode"
Cohesion: 0.27
Nodes (3): MarkdownCodec, plain(), MarkdownCodecTest

### Community 48 - "ColorNoteImportUi.kt"
Cohesion: 0.09
Nodes (5): Busy(), ColorNoteImportFlow(), ColorNoteImportScreen(), Panel(), PasswordDialog()

### Community 49 - "isYouTube"
Cohesion: 0.30
Nodes (5): isYouTube(), openInMorphe(), youTubeId(), youTubeLink(), YouTubeTest

### Community 50 - ".analyze"
Cohesion: 0.30
Nodes (5): isVowelLetter(), Phonetizer, rules(), syllableCount(), Analysis

### Community 51 - "Page"
Cohesion: 0.22
Nodes (9): Page, BATTERY, COPY, GITHUB, IMPORT, INSTALL, INTRO, MIC (+1 more)

### Community 53 - "endWords"
Cohesion: 0.35
Nodes (5): endWords(), repeatedEnds(), rhymePairs(), usedElsewhere(), RepeatsTest

### Community 57 - "Recorder"
Cohesion: 0.67
Nodes (4): BlockMemos(), Elapsed(), Recorder(), RecordingDot()

## Knowledge Gaps
- **48 isolated node(s):** `INTRO`, `COUPLET`, `REFRAIN`, `PONT`, `OUTRO` (+43 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 379 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **25 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppGraph` connect `TextDao` to `Onboarding.kt`, `IdeaWidget.kt`, `Prompter.kt`, `EditorScreen.kt`, `BackupUi.kt`, `MemoUi.kt`, `QuickIdeaActivity.kt`, `EditorViewModel.kt`, `AudioLogic.kt`, `HistoryScreen.kt`, `ColorNoteImportUi.kt`, `Updater.kt`, `Backup.kt`, `ShareInstruScreen.kt`, `RhymeUi.kt`, `Permissions.kt`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EditorViewModel` (e.g. with `EditorScreen()` and `History`) actually correct?**
  _`EditorViewModel` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `INTRO`, `COUPLET`, `REFRAIN` to the rest of the system?**
  _48 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07200929152148665 - nodes in this community are weakly interconnected._
- **Why does `TextEntity` connect `TextEntity` to `LibraryScreen.kt`, `QuickIdeaActivity.kt`, `EditorViewModel`, `EditorViewModel.kt`, `SyncLogic.kt`, `.scan`, `TextDao`, `.encode`, `Updater.kt`, `Backup.kt`, `SyncLogicTest.kt`, `ShareInstruScreen.kt`, `ColorNoteImport`?**
  _High betweenness centrality (0.068) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.062388591800356503 - nodes in this community are weakly interconnected._
- **Why does `Backup` connect `Backup` to `MainActivity.kt`, `TextEntity`, `Onboarding.kt`, `.init`, `EditorScreen.kt`, `BackupUi.kt`, `EditorViewModel`, `SyncLogic.kt`, `.scan`, `TextDao`, `Backup.kt`, `.push`, `.write`, `GitHub.kt`?**
  _High betweenness centrality (0.067) - this node is a cross-community bridge._