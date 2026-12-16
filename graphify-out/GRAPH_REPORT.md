# Graph Report - Noterial  (2026-12-16)

## Corpus Check
- 62 files · ~42,061 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 25 file(s) not represented in the graph (top: .xml 16, (none) 4, .pro 1)
- WARNING: 25 of 87 files seen (29%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1268 nodes · 3371 edges · 60 communities (32 shown, 28 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 109 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `016ef947`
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
- .encode
- Release
- TextDao
- rememberReducedMotion
- AppPermission
- Backup.kt
- RhymeWave.kt
- RhymeEngine
- ColorNoteImport
- .push
- Backup
- GitHub.kt
- RhymeUi.kt
- InstruBar
- Permissions.kt
- ColorNoteImport.kt
- ColorNoteImportFlow
- EditorViewModel.kt
- Rature.kt
- Entities.kt
- AudioViewModel
- remember
- UpdateSheet
- .check
- Recorder
- DiffKind
- MemoRow
- Page
- AudioLogicTest
- Item
- Updater.kt
- .onCreate
- SyncLogic.kt
- DiffView

## God Nodes (most connected - your core abstractions)
1. `Backup` - 43 edges
2. `EditorViewModel` - 36 edges
3. `TextEntity` - 35 edges
4. `AudioViewModel` - 35 edges
5. `BlockEntity` - 31 edges
6. `TextDao` - 27 edges
7. `ColorNoteImport` - 25 edges
8. `AppGraph` - 24 edges
9. `rememberReducedMotion()` - 22 edges
10. `BackupDao` - 21 edges

## Surprising Connections (you probably didn't know these)
- `OnboardingScreen()` --calls--> `rememberPermissions()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/Onboarding.kt → app/src/main/java/io/karelisio/noterial/ui/Permissions.kt
- `EmptyIllustration()` --calls--> `MorphShape`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/Common.kt → app/src/main/java/io/karelisio/noterial/ui/Permissions.kt
- `Hero()` --calls--> `MorphingBadge()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/Onboarding.kt → app/src/main/java/io/karelisio/noterial/ui/Permissions.kt
- `MorphingBadge()` --calls--> `rememberReducedMotion()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/Permissions.kt → app/src/main/java/io/karelisio/noterial/ui/Common.kt
- `OnboardingScreen()` --calls--> `PermissionAction()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/Onboarding.kt → app/src/main/java/io/karelisio/noterial/ui/Permissions.kt

## Import Cycles
- None detected.

## Communities (60 total, 28 thin omitted)

### Community 0 - "MainActivity.kt"
Cohesion: 0.08
Nodes (6): BackupConnect, Editor, ImportColorNote, NoterialNav(), VersionHistory, SettingsScreen()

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
Cohesion: 0.09
Nodes (31): BackupSettings(), BusyButton(), ChooseStep(), clearText(), ConnectStep, CHOOSE, PASTE, RECOVER (+23 more)

### Community 8 - "EditorViewModel"
Cohesion: 0.07
Nodes (12): BlockType, COUPLET, INTRO, OUTRO, PONT, REFRAIN, VRAC, EditorViewModel (+4 more)

### Community 12 - "SyncLogic.kt"
Cohesion: 0.26
Nodes (4): Plan, slug(), textPath(), SyncLogicTest

### Community 13 - ".encode"
Cohesion: 0.22
Nodes (4): merge(), MarkdownCodec, plain(), MarkdownCodecTest

### Community 14 - "Release"
Cohesion: 0.22
Nodes (11): Release, Updater, UpdateState, Available, Checking, Downloading, Failed, Idle (+3 more)

### Community 15 - "TextDao"
Cohesion: 0.06
Nodes (9): deleteOrphanMemos(), BackupDao, LibraryItem, TextDao, NoterialApp, IdeaContent(), IdeaWidget, IdeaWidgetReceiver (+1 more)

### Community 16 - "rememberReducedMotion"
Cohesion: 0.06
Nodes (23): cascade(), EmptyIllustration(), EmptyState(), rememberReducedMotion(), SaveStatus, ERROR, PENDING, SAVED (+15 more)

### Community 17 - "AppPermission"
Cohesion: 0.18
Nodes (6): AppPermission, BATTERY, INSTALL, MIC, NOTIFICATIONS, PermissionsState

### Community 20 - "RhymeWave.kt"
Cohesion: 0.13
Nodes (6): EditorScreen(), drawWave(), Placed, RhymeWave, RhymeWaveOverlay(), wordCenters()

### Community 21 - "RhymeEngine"
Cohesion: 0.07
Nodes (20): Lexique, isVowelLetter(), Phonetizer, rules(), syllableCount(), Analysis, Rhyme, RhymeEngine (+12 more)

### Community 23 - "ColorNoteImport"
Cohesion: 0.07
Nodes (9): ColorNoteImport, Failure, Note, Reason, DAMAGED, NOT_COLORNOTE, WRONG_PASSWORD, Result (+1 more)

### Community 24 - ".push"
Cohesion: 0.20
Nodes (3): RemoteScan, RemoteText, GitHub

### Community 30 - "InstruBar"
Cohesion: 0.38
Nodes (3): snapSpeed(), InstruBar(), InstruMenu()

### Community 31 - "Permissions.kt"
Cohesion: 0.18
Nodes (6): AnimatedCheck(), MorphingBadge(), MorphShape, PermissionAction(), PermissionsScreen(), rememberPermissions()

### Community 34 - "ColorNoteImport.kt"
Cohesion: 0.09
Nodes (3): BeatMeter, ftsQuery(), FtsQueryTest

### Community 36 - "ColorNoteImportFlow"
Cohesion: 0.12
Nodes (13): Busy(), ColorNoteImportFlow(), ColorNoteImportScreen(), ColorNoteImportViewModel, ImportState, AskPassword, Done, Failed (+5 more)

### Community 41 - "Entities.kt"
Cohesion: 0.21
Nodes (9): githubCopy(), BlockEntity, SyncEntity, TextEntity, TextFts, VersionEntity, NoterialDb, Doc (+1 more)

### Community 43 - "AudioViewModel"
Cohesion: 0.23
Nodes (3): AudioViewModel, Prompter(), PrompterOverlay()

### Community 44 - "remember"
Cohesion: 0.24
Nodes (6): click(), confirm(), grab(), haptic(), reject(), tick()

### Community 45 - "UpdateSheet"
Cohesion: 0.24
Nodes (7): AboutScreen(), lexiqueCredit(), Actions(), Changelog(), inline(), UpdateCheckItem(), UpdateSheet()

### Community 46 - ".check"
Cohesion: 0.29
Nodes (4): checkDue(), compareVersions(), parseRelease(), UpdaterTest

### Community 47 - "Recorder"
Cohesion: 0.67
Nodes (4): BlockMemos(), Elapsed(), Recorder(), RecordingDot()

### Community 49 - "DiffKind"
Cohesion: 0.27
Nodes (7): DiffKind, ADDED, REMOVED, SAME, DiffLine, lineDiff(), LineDiffTest

### Community 50 - "MemoRow"
Cohesion: 0.29
Nodes (4): Memo, memoDir(), memoFile(), MemoRow()

### Community 51 - "Page"
Cohesion: 0.22
Nodes (9): Page, BATTERY, COPY, GITHUB, IMPORT, INSTALL, INTRO, MIC (+1 more)

### Community 52 - "AudioLogicTest"
Cohesion: 0.18
Nodes (5): AbLoop, formatDuration(), formatSpeed(), memosOf(), AudioLogicTest

### Community 58 - "SyncLogic.kt"
Cohesion: 0.14
Nodes (8): folderName(), memosDir(), Merge, COPY, IMPORT, SAME, plan(), blockLabel()

### Community 59 - "DiffView"
Cohesion: 0.29
Nodes (6): DiffView(), formatDate(), HistoryScreen(), Legend(), Quad, VersionCard()

## Knowledge Gaps
- **48 isolated node(s):** `REPO`, `TOKEN`, `PASTE`, `CHOOSE`, `RECOVER` (+43 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 375 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **28 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppGraph` connect `EditorViewModel.kt` to `BackupUi.kt`, `SettingsScreen.kt`, `Prompter.kt`, `EditorScreen.kt`, `UpdateUi.kt`, `remember`, `TextDao`, `ColorNoteImportUi.kt`, `rememberReducedMotion`, `Backup.kt`, `AudioLogicTest`, `RhymeEngine`, `Updater.kt`, `DiffView`, `Onboarding.kt`, `RhymeUi.kt`, `Permissions.kt`?**
  _High betweenness centrality (0.096) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EditorViewModel` (e.g. with `EditorScreen()` and `History`) actually correct?**
  _`EditorViewModel` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `REPO`, `TOKEN`, `PASTE` to the rest of the system?**
  _48 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08266129032258064 - nodes in this community are weakly interconnected._
- **Why does `TextEntity` connect `Entities.kt` to `ColorNoteImport.kt`, `LibraryScreen.kt`, `EditorViewModel.kt`, `UpdateUi.kt`, `EditorViewModel`, `SyncLogic.kt`, `.encode`, `TextDao`, `rememberReducedMotion`, `Backup.kt`, `ColorNoteImport`, `SyncLogic.kt`?**
  _High betweenness centrality (0.085) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.062388591800356503 - nodes in this community are weakly interconnected._
- **Why does `EditorViewModel` connect `EditorViewModel` to `MainActivity.kt`, `EditorViewModel.kt`, `Entities.kt`, `MemoRow`, `RhymeWave.kt`, `DiffView`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._