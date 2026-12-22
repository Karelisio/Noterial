# Graph Report - Noterial  (2026-12-22)

## Corpus Check
- 77 files · ~54,842 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 26 file(s) not represented in the graph (top: .xml 16, (none) 4, .properties 2)
- WARNING: 26 of 103 files seen (25%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1493 nodes · 4052 edges · 71 communities (42 shown, 29 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 138 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `4cea46e3`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- steps
- ColorNoteImportFlow
- CLAUDE.md
- Noterial
- BackupUi.kt
- EditorViewModel.kt
- SyncLogic.kt
- isYouTube
- TextDao
- rememberReducedMotion
- RhymeEngineTest
- Backup.kt
- EditorViewModelTest.kt
- RhymeWave.kt
- ColorNoteImport
- .push
- Backup
- Permissions.kt
- RhymeEngine
- UpdateSheet
- YouTubePlayer.kt
- Rature.kt
- .encode
- TextEntity
- BeatMeter
- AudioViewModel.kt
- RhymeUi.kt
- SyncTest
- InstruService
- .analyze
- Updater.kt
- AppGraph
- AudioLogic.kt
- Composable
- ShareInstruScreen.kt
- NoterialNav
- AppPermission
- endWords
- assertequals
- YouTubeMiniPlayer
- MigrationTest.kt
- seekTo
- IdeaContent
- SaveStatus
- Changelog
- Winner
- Recorder
- DiffView
- Common.kt
- Page
- InstruBar
- ColorNoteImportFlow
- OnboardingScreen
- RhymeQuality
- EditorScreen
- .onCreate
- AboutScreen
- TrashScreen

## God Nodes (most connected - your core abstractions)
1. `Backup` - 56 edges
2. `TextEntity` - 45 edges
3. `BlockEntity` - 42 edges
4. `TextDao` - 32 edges
5. `AppGraph` - 29 edges
6. `BackupDao` - 26 edges
7. `EditorScreen()` - 26 edges
8. `ColorNoteImport` - 25 edges
9. `SyncTest` - 24 edges
10. `rememberReducedMotion()` - 23 edges

## Surprising Connections (you probably didn't know these)
- `EditorScreen()` --calls--> `EditorViewModel`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/EditorViewModel.kt
- `EditorViewModel` --calls--> `History`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorViewModel.kt → app/src/main/java/io/karelisio/noterial/ui/editor/History.kt
- `RhymeEngineTest` --calls--> `Phonetizer`  [INFERRED]
  app/src/test/java/io/karelisio/noterial/rhyme/RhymeEngineTest.kt → app/src/main/java/io/karelisio/noterial/rhyme/Phonetizer.kt
- `EditorScreen()` --calls--> `Placed`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/RhymeWave.kt
- `EditorScreen()` --calls--> `RhymeWave`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/RhymeWave.kt

## Import Cycles
- None detected.

## Communities (71 total, 29 thin omitted)

### Community 1 - "steps"
Cohesion: 0.05
Nodes (39): env, runs-on, steps, concurrency, group, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_PASSWORD (+31 more)

### Community 2 - "ColorNoteImportFlow"
Cohesion: 0.17
Nodes (8): ColorNoteImportViewModel, ImportState, AskPassword, Done, Failed, Idle, Reading, Writing

### Community 4 - "CLAUDE.md"
Cohesion: 0.29
Nodes (5): Architecture (`app/src/main/java/io/karelisio/noterial`), Commandes, Délégation, graphify, Standards

### Community 6 - "Noterial"
Cohesion: 0.33
Nodes (5): Choix faits quand la demande laissait le choix, Guide pour un ami, Licences, Noterial, Étapes manuelles (mainteneur)

### Community 7 - "BackupUi.kt"
Cohesion: 0.10
Nodes (26): BackupSettings(), BusyButton(), ChooseStep(), clearText(), ConnectStep, CHOOSE, PASTE, RECOVER (+18 more)

### Community 8 - "EditorViewModel.kt"
Cohesion: 0.07
Nodes (35): BlockType, COUPLET, INTRO, OUTRO, PONT, REFRAIN, VRAC, addAfter() (+27 more)

### Community 12 - "SyncLogic.kt"
Cohesion: 0.12
Nodes (15): folderName(), Incoming, incoming(), CONFLICT, NONE, PULL, TRASH, MemoPlan (+7 more)

### Community 14 - "isYouTube"
Cohesion: 0.24
Nodes (7): hasMorphe(), isYouTube(), openYouTube(), youTubeId(), youTubeLink(), youTubeWatchUrl(), YouTubeTest

### Community 15 - "TextDao"
Cohesion: 0.05
Nodes (11): BackupDao, LibraryItem, MemoSyncEntity, RecentInstru, SyncEntity, TextFts, TitledBlock, VersionEntity (+3 more)

### Community 16 - "rememberReducedMotion"
Cohesion: 0.08
Nodes (12): ftsQuery(), LibraryScreen(), SectionLabel(), SelectionBar(), SortMenu(), LibraryViewModel, Sort, COLOR (+4 more)

### Community 21 - "RhymeWave.kt"
Cohesion: 0.13
Nodes (5): drawWave(), Placed, RhymeWave, RhymeWaveOverlay(), wordCenters()

### Community 23 - "ColorNoteImport"
Cohesion: 0.08
Nodes (8): ColorNoteImport, Failure, Note, Reason, DAMAGED, NOT_COLORNOTE, WRONG_PASSWORD, ColorNoteImportTest

### Community 25 - "Backup"
Cohesion: 0.13
Nodes (3): Backup, BackupState, TokenCipher

### Community 27 - "Permissions.kt"
Cohesion: 0.15
Nodes (5): AnimatedCheck(), MorphingBadge(), MorphShape, PermissionAction(), PermissionsScreen()

### Community 29 - "UpdateSheet"
Cohesion: 0.27
Nodes (6): OnChange(), Actions(), Changelog(), inline(), UpdateCheckItem(), UpdateSheet()

### Community 30 - "YouTubePlayer.kt"
Cohesion: 0.05
Nodes (6): click(), confirm(), grab(), haptic(), reject(), tick()

### Community 32 - ".encode"
Cohesion: 0.24
Nodes (3): MarkdownCodec, plain(), MarkdownCodecTest

### Community 33 - "TextEntity"
Cohesion: 0.17
Nodes (10): Prompter(), PrompterOverlay(), RemoteText, otherVersion(), winner(), BlockEntity, blockLabel(), TextEntity (+2 more)

### Community 39 - "SyncTest"
Cohesion: 0.17
Nodes (4): memoDir(), memosDir(), FakeGitHub, SyncTest

### Community 41 - ".analyze"
Cohesion: 0.27
Nodes (5): Lexique, isVowelLetter(), Phonetizer, rules(), syllableCount()

### Community 42 - "Updater.kt"
Cohesion: 0.07
Nodes (16): checkDue(), compareVersions(), parseRelease(), Release, Updater, UpdateReceiver, UpdateState, Available (+8 more)

### Community 43 - "AppGraph"
Cohesion: 0.17
Nodes (3): deleteOrphanMemos(), AppGraph, NoterialApp

### Community 44 - "AudioLogic.kt"
Cohesion: 0.16
Nodes (7): AbLoop, formatSpeed(), Memo, memoFile(), memosOf(), tapTempo(), AudioLogicTest

### Community 46 - "Composable"
Cohesion: 0.28
Nodes (8): Rhyme, RhymeBar(), RhymeChip(), rhymeColors(), rhymeHighlights(), RhymeSheet(), rhymesOf(), SyllableGutter()

### Community 48 - "NoterialNav"
Cohesion: 0.19
Nodes (9): BackupConnect, Editor, ImportColorNote, NoterialNav(), ShareInstru, VersionHistory, ArchiveScreen(), SettingsScreen() (+1 more)

### Community 49 - "AppPermission"
Cohesion: 0.21
Nodes (7): AppPermission, BATTERY, INSTALL, MIC, NOTIFICATIONS, PermissionsState, rememberPermissions()

### Community 50 - "endWords"
Cohesion: 0.35
Nodes (5): endWords(), repeatedEnds(), rhymePairs(), usedElsewhere(), RepeatsTest

### Community 51 - "assertequals"
Cohesion: 0.07
Nodes (10): History, DiffKind, ADDED, REMOVED, SAME, DiffLine, lineDiff(), HistoryTest (+2 more)

### Community 52 - "YouTubeMiniPlayer"
Cohesion: 0.32
Nodes (3): MiniPlayer(), playerView(), YouTubeMiniPlayer()

### Community 54 - "seekTo"
Cohesion: 0.33
Nodes (9): applyLoop(), js(), nextLoopStep(), pause(), play(), pollYouTube(), seekTo(), setInstru() (+1 more)

### Community 55 - "IdeaContent"
Cohesion: 0.24
Nodes (4): IdeaContent(), IdeaWidget, IdeaWidgetReceiver, TextRow()

### Community 56 - "SaveStatus"
Cohesion: 0.29
Nodes (7): SaveStatus, ERROR, PENDING, SAVED, SENT, SYNCING, UNSAVED

### Community 57 - "Changelog"
Cohesion: 0.40
Nodes (4): 1.4.0, 1.5.0, 1.6.0, Changelog

### Community 58 - "Winner"
Cohesion: 0.50
Nodes (4): Winner, BOTH, LOCAL, REMOTE

### Community 59 - "Recorder"
Cohesion: 0.47
Nodes (6): formatDuration(), BlockMemos(), Elapsed(), MemoRow(), Recorder(), RecordingDot()

### Community 60 - "DiffView"
Cohesion: 0.17
Nodes (9): Item, gitBlobSha(), EditorViewModel, DiffView(), formatDate(), HistoryScreen(), Legend(), Quad (+1 more)

### Community 61 - "Common.kt"
Cohesion: 0.13
Nodes (6): cascade(), EmptyIllustration(), EmptyState(), rememberReducedMotion(), SaveStatusChip(), sharedContainer()

### Community 62 - "Page"
Cohesion: 0.22
Nodes (9): Page, BATTERY, COPY, GITHUB, IMPORT, INSTALL, INTRO, MIC (+1 more)

### Community 63 - "InstruBar"
Cohesion: 0.32
Nodes (5): snapSpeed(), changeSpeed(), InstruBar(), InstruMenu(), TapTempo()

### Community 64 - "ColorNoteImportFlow"
Cohesion: 0.39
Nodes (5): Busy(), ColorNoteImportFlow(), ColorNoteImportScreen(), Panel(), PasswordDialog()

### Community 65 - "OnboardingScreen"
Cohesion: 0.38
Nodes (3): Hero(), OnboardingScreen(), PageIndicator()

### Community 66 - "RhymeQuality"
Cohesion: 0.33
Nodes (5): Analysis, RhymeQuality, ASSONANCE, RICHE, SUFFISANTE

## Knowledge Gaps
- **54 isolated node(s):** `Idle`, `Reading`, `Checking`, `Idle`, `UpToDate` (+49 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 427 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **29 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppGraph` connect `AppGraph` to `EditorScreen.kt`, `BackupUi.kt`, `EditorViewModel.kt`, `TextDao`, `rememberReducedMotion`, `Backup.kt`, `EditorViewModelTest.kt`, `QuickIdeaActivity.kt`, `Permissions.kt`, `YouTubePlayer.kt`, `IdeaWidget.kt`, `RhymeUi.kt`, `HistoryScreen.kt`, `SyncTest`, `.analyze`, `Updater.kt`, `AudioLogic.kt`, `ColorNoteImportUi.kt`, `ShareInstruScreen.kt`, `assertequals`?**
  _High betweenness centrality (0.116) - this node is a cross-community bridge._
- **What connects `Idle`, `Reading`, `Checking` to the rest of the system?**
  _54 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.09523809523809523 - nodes in this community are weakly interconnected._
- **Why does `Backup` connect `Backup` to `MainActivity.kt`, `TextEntity`, `BeatMeter`, `AudioViewModel.kt`, `EditorScreen.kt`, `HistoryScreen.kt`, `AppGraph`, `TextDao`, `Backup.kt`, `EditorViewModelTest.kt`, `.push`, `DiffView`?**
  _High betweenness centrality (0.089) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.04756871035940803 - nodes in this community are weakly interconnected._
- **Why does `TextEntity` connect `TextEntity` to `.encode`, `LibraryScreen.kt`, `SyncTest`, `EditorViewModel.kt`, `SyncLogic.kt`, `TextDao`, `rememberReducedMotion`, `ShareInstruScreen.kt`, `Backup.kt`, `assertequals`, `EditorViewModelTest.kt`, `QuickIdeaActivity.kt`, `ColorNoteImport`, `DiffView`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **Should `LibraryScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06060606060606061 - nodes in this community are weakly interconnected._