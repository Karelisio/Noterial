# Graph Report - Noterial  (2026-12-22)

## Corpus Check
- 77 files · ~54,874 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 26 file(s) not represented in the graph (top: .xml 16, (none) 4, .properties 2)
- WARNING: 26 of 103 files seen (25%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1493 nodes · 4053 edges · 62 communities (37 shown, 25 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 138 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `14d4df2e`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MainActivity.kt
- steps
- Result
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
- RhymeQuality
- EditorScreen

## God Nodes (most connected - your core abstractions)
1. `Backup` - 56 edges
2. `TextEntity` - 45 edges
3. `BlockEntity` - 42 edges
4. `TextDao` - 32 edges
5. `AppGraph` - 29 edges
6. `EditorScreen()` - 26 edges
7. `BackupDao` - 26 edges
8. `ColorNoteImport` - 25 edges
9. `SyncTest` - 24 edges
10. `rememberReducedMotion()` - 23 edges

## Surprising Connections (you probably didn't know these)
- `EditorScreen()` --calls--> `EditorViewModel`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/EditorViewModel.kt
- `EditorScreen()` --calls--> `RhymeBar()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/RhymeUi.kt
- `EditorScreen()` --calls--> `rhymeColors()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/RhymeUi.kt
- `EditorScreen()` --calls--> `Placed`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/RhymeWave.kt
- `EditorScreen()` --calls--> `RhymeWave`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/RhymeWave.kt

## Import Cycles
- None detected.

## Communities (62 total, 25 thin omitted)

### Community 0 - "MainActivity.kt"
Cohesion: 0.05
Nodes (20): Busy(), ColorNoteImportFlow(), ColorNoteImportScreen(), Panel(), PasswordDialog(), BackupConnect, Editor, ImportColorNote (+12 more)

### Community 1 - "steps"
Cohesion: 0.05
Nodes (39): env, runs-on, steps, concurrency, group, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_PASSWORD (+31 more)

### Community 4 - "CLAUDE.md"
Cohesion: 0.29
Nodes (5): Architecture (`app/src/main/java/io/karelisio/noterial`), Commandes, Délégation, graphify, Standards

### Community 6 - "Noterial"
Cohesion: 0.33
Nodes (5): Choix faits quand la demande laissait le choix, Guide pour un ami, Licences, Noterial, Étapes manuelles (mainteneur)

### Community 7 - "BackupUi.kt"
Cohesion: 0.07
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
Nodes (10): BackupDao, LibraryItem, MemoSyncEntity, RecentInstru, SyncEntity, TextFts, TitledBlock, VersionEntity (+2 more)

### Community 16 - "rememberReducedMotion"
Cohesion: 0.08
Nodes (12): ftsQuery(), LibraryScreen(), SectionLabel(), SelectionBar(), SortMenu(), LibraryViewModel, Sort, COLOR (+4 more)

### Community 21 - "RhymeWave.kt"
Cohesion: 0.13
Nodes (5): drawWave(), Placed, RhymeWave, RhymeWaveOverlay(), wordCenters()

### Community 23 - "ColorNoteImport"
Cohesion: 0.06
Nodes (16): ColorNoteImport, Failure, Note, Reason, DAMAGED, NOT_COLORNOTE, WRONG_PASSWORD, ColorNoteImportViewModel (+8 more)

### Community 25 - "Backup"
Cohesion: 0.13
Nodes (3): Backup, BackupState, TokenCipher

### Community 27 - "Permissions.kt"
Cohesion: 0.15
Nodes (5): AnimatedCheck(), MorphingBadge(), MorphShape, PermissionAction(), PermissionsScreen()

### Community 30 - "YouTubePlayer.kt"
Cohesion: 0.09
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
Cohesion: 0.05
Nodes (24): AboutScreen(), lexiqueCredit(), OnChange(), checkDue(), compareVersions(), parseRelease(), Release, Updater (+16 more)

### Community 44 - "AudioLogic.kt"
Cohesion: 0.16
Nodes (7): AbLoop, formatSpeed(), Memo, memoFile(), memosOf(), tapTempo(), AudioLogicTest

### Community 46 - "Composable"
Cohesion: 0.28
Nodes (8): Rhyme, RhymeBar(), RhymeChip(), rhymeColors(), rhymeHighlights(), RhymeSheet(), rhymesOf(), SyllableGutter()

### Community 49 - "AppPermission"
Cohesion: 0.19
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
Cohesion: 0.14
Nodes (6): cascade(), EmptyIllustration(), EmptyState(), rememberReducedMotion(), SaveStatusChip(), sharedContainer()

### Community 62 - "Page"
Cohesion: 0.22
Nodes (9): Page, BATTERY, COPY, GITHUB, IMPORT, INSTALL, INTRO, MIC (+1 more)

### Community 63 - "InstruBar"
Cohesion: 0.32
Nodes (5): snapSpeed(), changeSpeed(), InstruBar(), InstruMenu(), TapTempo()

### Community 66 - "RhymeQuality"
Cohesion: 0.33
Nodes (5): Analysis, RhymeQuality, ASSONANCE, RICHE, SUFFISANTE

## Knowledge Gaps
- **54 isolated node(s):** `Idle`, `Reading`, `Checking`, `Idle`, `UpToDate` (+49 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 426 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **25 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppGraph` connect `ShareInstruScreen.kt` to `LibraryScreen.kt`, `EditorScreen.kt`, `BackupUi.kt`, `EditorViewModel.kt`, `TextDao`, `rememberReducedMotion`, `Backup.kt`, `EditorViewModelTest.kt`, `Permissions.kt`, `YouTubePlayer.kt`, `IdeaWidget.kt`, `RhymeUi.kt`, `HistoryScreen.kt`, `SyncTest`, `.analyze`, `Updater.kt`, `AppGraph`, `AudioLogic.kt`, `ColorNoteImportUi.kt`, `assertequals`?**
  _High betweenness centrality (0.122) - this node is a cross-community bridge._
- **What connects `Idle`, `Reading`, `Checking` to the rest of the system?**
  _54 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05263157894736842 - nodes in this community are weakly interconnected._
- **Why does `BlockEntity` connect `TextEntity` to `.encode`, `IdeaWidget.kt`, `LibraryScreen.kt`, `EditorScreen.kt`, `SyncTest`, `EditorViewModel.kt`, `SyncLogic.kt`, `TextDao`, `ShareInstruScreen.kt`, `Backup.kt`, `assertequals`, `EditorViewModelTest.kt`, `ColorNoteImport`, `DiffView`?**
  _High betweenness centrality (0.067) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.04756871035940803 - nodes in this community are weakly interconnected._
- **Why does `Backup` connect `Backup` to `MainActivity.kt`, `TextEntity`, `BeatMeter`, `AudioViewModel.kt`, `EditorScreen.kt`, `HistoryScreen.kt`, `AppGraph`, `TextDao`, `Backup.kt`, `EditorViewModelTest.kt`, `.push`, `DiffView`?**
  _High betweenness centrality (0.055) - this node is a cross-community bridge._
- **Should `LibraryScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.042986425339366516 - nodes in this community are weakly interconnected._