# Graph Report - Noterial  (2026-12-16)

## Corpus Check
- 70 files · ~48,329 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 25 file(s) not represented in the graph (top: .xml 16, (none) 4, .pro 1)
- WARNING: 25 of 95 files seen (26%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1365 nodes · 3717 edges · 54 communities (28 shown, 26 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 129 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a221e0c2`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MainActivity.kt
- steps
- ColorNoteImportFlow
- CLAUDE.md
- Noterial
- BackupUi.kt
- EditorViewModel
- SyncLogic.kt
- Theme.kt
- SyncLogicTest.kt
- TextDao
- rememberReducedMotion
- ShareInstruScreen
- Backup.kt
- RhymeWave.kt
- ColorNoteImport
- .push
- Backup
- GitHub.kt
- UpdateSheet
- YouTubePlayer.kt
- Rature.kt
- TextEntity
- Entities.kt
- BeatMeter
- IdeaWidget.kt
- AudioViewModel.kt
- HistoryScreen.kt
- AppGraph
- InstruService
- .items
- Intent
- BackupDao
- AudioLogic.kt
- .check
- Updater.kt
- MorphingBadge
- AudioLogicTest
- Recorder
- DiffView

## God Nodes (most connected - your core abstractions)
1. `Backup` - 43 edges
2. `EditorViewModel` - 39 edges
3. `TextEntity` - 36 edges
4. `BlockEntity` - 33 edges
5. `TextDao` - 30 edges
6. `AppGraph` - 26 edges
7. `EditorScreen()` - 25 edges
8. `ColorNoteImport` - 25 edges
9. `rememberReducedMotion()` - 23 edges
10. `BackupDao` - 21 edges

## Surprising Connections (you probably didn't know these)
- `EditorScreen()` --calls--> `EditorViewModel`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/EditorViewModel.kt
- `InstruBar()` --calls--> `formatDuration()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/InstruBar.kt → app/src/main/java/io/karelisio/noterial/audio/AudioLogic.kt
- `Lexique` --calls--> `Phonetizer`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/rhyme/Lexique.kt → app/src/main/java/io/karelisio/noterial/rhyme/Phonetizer.kt
- `MemoRow()` --references--> `Memo`  [EXTRACTED]
  app/src/main/java/io/karelisio/noterial/audio/MemoUi.kt → app/src/main/java/io/karelisio/noterial/audio/AudioLogic.kt
- `EmptyIllustration()` --calls--> `MorphShape`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/Common.kt → app/src/main/java/io/karelisio/noterial/ui/Permissions.kt

## Import Cycles
- None detected.

## Communities (54 total, 26 thin omitted)

### Community 0 - "MainActivity.kt"
Cohesion: 0.09
Nodes (8): BackupConnect, Editor, ImportColorNote, MainActivity, NoterialNav(), ShareInstru, VersionHistory, SettingsScreen()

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
Cohesion: 0.09
Nodes (27): BackupSettings(), BusyButton(), ChooseStep(), clearText(), ConnectStep, CHOOSE, PASTE, RECOVER (+19 more)

### Community 8 - "EditorViewModel"
Cohesion: 0.05
Nodes (13): BlockType, COUPLET, INTRO, OUTRO, PONT, REFRAIN, VRAC, Doc (+5 more)

### Community 12 - "SyncLogic.kt"
Cohesion: 0.14
Nodes (11): folderName(), Merge, merge(), COPY, IMPORT, SAME, Plan, plan() (+3 more)

### Community 14 - "SyncLogicTest.kt"
Cohesion: 0.07
Nodes (21): hasMorphe(), openYouTube(), youTubeId(), youTubeLink(), youTubeWatchUrl(), MiniPlayer(), YouTubeMiniPlayer(), endWords() (+13 more)

### Community 15 - "TextDao"
Cohesion: 0.13
Nodes (3): LibraryItem, RecentInstru, TextDao

### Community 16 - "rememberReducedMotion"
Cohesion: 0.06
Nodes (25): ftsQuery(), cascade(), EmptyIllustration(), EmptyState(), rememberReducedMotion(), SaveStatus, ERROR, PENDING (+17 more)

### Community 17 - "ShareInstruScreen"
Cohesion: 0.40
Nodes (3): copyInstru(), displayName(), ShareInstruScreen()

### Community 18 - "Backup.kt"
Cohesion: 0.08
Nodes (3): BackupWorker, RemoteScan, RemoteText

### Community 21 - "RhymeWave.kt"
Cohesion: 0.06
Nodes (25): isVowelLetter(), Phonetizer, rules(), syllableCount(), Analysis, Rhyme, RhymeEngine, RhymeQuality (+17 more)

### Community 23 - "ColorNoteImport"
Cohesion: 0.07
Nodes (9): ColorNoteImport, Failure, Note, Reason, DAMAGED, NOT_COLORNOTE, WRONG_PASSWORD, Result (+1 more)

### Community 29 - "UpdateSheet"
Cohesion: 0.24
Nodes (7): AboutScreen(), lexiqueCredit(), Actions(), Changelog(), inline(), UpdateCheckItem(), UpdateSheet()

### Community 30 - "YouTubePlayer.kt"
Cohesion: 0.07
Nodes (7): click(), confirm(), grab(), haptic(), OnChange(), reject(), tick()

### Community 32 - "TextEntity"
Cohesion: 0.17
Nodes (10): Prompter(), PrompterOverlay(), isYouTube(), githubCopy(), BlockEntity, blockLabel(), TextEntity, MarkdownCodec (+2 more)

### Community 33 - "Entities.kt"
Cohesion: 0.15
Nodes (5): SyncEntity, TextFts, TitledBlock, VersionEntity, NoterialDb

### Community 35 - "IdeaWidget.kt"
Cohesion: 0.08
Nodes (4): IdeaContent(), IdeaWidget, IdeaWidgetReceiver, TextRow()

### Community 36 - "AudioViewModel.kt"
Cohesion: 0.08
Nodes (10): applyLoop(), attachYouTube(), js(), nextLoopStep(), pause(), play(), pollYouTube(), seekTo() (+2 more)

### Community 39 - "AppGraph"
Cohesion: 0.12
Nodes (3): deleteOrphanMemos(), NoterialApp, Lexique

### Community 42 - "Intent"
Cohesion: 0.22
Nodes (11): Release, Updater, UpdateState, Available, Checking, Downloading, Failed, Idle (+3 more)

### Community 44 - "AudioLogic.kt"
Cohesion: 0.13
Nodes (11): formatSpeed(), Memo, memoDir(), memoFile(), memosOf(), snapSpeed(), tapTempo(), changeSpeed() (+3 more)

### Community 47 - ".check"
Cohesion: 0.27
Nodes (4): checkDue(), compareVersions(), parseRelease(), UpdaterTest

### Community 49 - "MorphingBadge"
Cohesion: 0.06
Nodes (25): playerView(), Hero(), OnboardingScreen(), Page, BATTERY, COPY, GITHUB, IMPORT (+17 more)

### Community 51 - "Recorder"
Cohesion: 0.50
Nodes (6): formatDuration(), BlockMemos(), Elapsed(), MemoRow(), Recorder(), RecordingDot()

### Community 60 - "DiffView"
Cohesion: 0.36
Nodes (7): DiffView(), formatDate(), HistoryScreen(), Legend(), plain(), Quad, VersionCard()

## Knowledge Gaps
- **48 isolated node(s):** `Checking`, `Idle`, `UpToDate`, `Idle`, `Reading` (+43 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 403 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **26 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppGraph` connect `HistoryScreen.kt` to `IdeaWidget.kt`, `Prompter.kt`, `EditorScreen.kt`, `BackupUi.kt`, `AppGraph`, `EditorViewModel`, `BackupDao`, `AudioLogic.kt`, `ColorNoteImportUi.kt`, `Onboarding.kt`, `TextDao`, `rememberReducedMotion`, `Updater.kt`, `Backup.kt`, `Permissions.kt`, `QuickIdeaActivity.kt`, `InstruBar.kt`, `YouTubePlayer.kt`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EditorViewModel` (e.g. with `EditorScreen()` and `History`) actually correct?**
  _`EditorViewModel` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Checking`, `Idle`, `UpToDate` to the rest of the system?**
  _48 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08901515151515152 - nodes in this community are weakly interconnected._
- **Why does `Backup` connect `Backup` to `MainActivity.kt`, `Entities.kt`, `EditorScreen.kt`, `AppGraph`, `.items`, `SyncLogic.kt`, `Onboarding.kt`, `Backup.kt`, `.push`, `GitHub.kt`?**
  _High betweenness centrality (0.068) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.062388591800356503 - nodes in this community are weakly interconnected._
- **Why does `TextEntity` connect `TextEntity` to `Entities.kt`, `LibraryScreen.kt`, `HistoryScreen.kt`, `EditorViewModel`, `BackupDao`, `SyncLogic.kt`, `TextDao`, `rememberReducedMotion`, `Backup.kt`, `QuickIdeaActivity.kt`, `ColorNoteImport`?**
  _High betweenness centrality (0.065) - this node is a cross-community bridge._