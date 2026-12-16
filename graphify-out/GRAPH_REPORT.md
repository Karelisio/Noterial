# Graph Report - Noterial  (2026-12-16)

## Corpus Check
- 63 files · ~42,527 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 25 file(s) not represented in the graph (top: .xml 16, (none) 4, .pro 1)
- WARNING: 25 of 88 files seen (28%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1277 nodes · 3420 edges · 46 communities (26 shown, 20 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 112 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `50a3251a`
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
- .mergeFrom
- AppGraph
- TextDao
- Updater.kt
- AppPermission
- Backup.kt
- RhymeWave.kt
- RhymeEngine
- ColorNoteImport
- .push
- Backup
- GitHub.kt
- Common.kt
- RhymeUi.kt
- SaveStatus
- Permissions.kt
- ColorNoteImport.kt
- ColorNoteImportFlow
- MemoUi.kt
- Rature.kt
- AudioViewModel
- remember
- UpdateUi.kt
- ColorNoteImportUi.kt
- Page
- Item

## God Nodes (most connected - your core abstractions)
1. `Backup` - 43 edges
2. `EditorViewModel` - 37 edges
3. `TextEntity` - 35 edges
4. `AudioViewModel` - 35 edges
5. `BlockEntity` - 32 edges
6. `TextDao` - 28 edges
7. `AppGraph` - 25 edges
8. `ColorNoteImport` - 25 edges
9. `rememberReducedMotion()` - 22 edges
10. `BackupDao` - 21 edges

## Surprising Connections (you probably didn't know these)
- `EditorScreen()` --calls--> `EditorViewModel`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/EditorViewModel.kt
- `Lexique` --calls--> `Phonetizer`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/rhyme/Lexique.kt → app/src/main/java/io/karelisio/noterial/rhyme/Phonetizer.kt
- `EmptyIllustration()` --calls--> `MorphShape`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/Common.kt → app/src/main/java/io/karelisio/noterial/ui/Permissions.kt
- `AudioViewModel` --calls--> `BeatMeter`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/AudioViewModel.kt → app/src/main/java/io/karelisio/noterial/audio/BeatMeter.kt
- `MorphingBadge()` --calls--> `rememberReducedMotion()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/Permissions.kt → app/src/main/java/io/karelisio/noterial/ui/Common.kt

## Import Cycles
- None detected.

## Communities (46 total, 20 thin omitted)

### Community 0 - "MainActivity.kt"
Cohesion: 0.07
Nodes (12): BackupConnect, Editor, ImportColorNote, MainActivity, NoterialNav(), VersionHistory, AboutScreen(), lexiqueCredit() (+4 more)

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
Cohesion: 0.08
Nodes (30): BackupSettings(), BusyButton(), ChooseStep(), clearText(), ConnectStep, CHOOSE, PASTE, RECOVER (+22 more)

### Community 8 - "EditorViewModel"
Cohesion: 0.06
Nodes (13): BlockType, COUPLET, INTRO, OUTRO, PONT, REFRAIN, VRAC, Doc (+5 more)

### Community 12 - "SyncLogic.kt"
Cohesion: 0.13
Nodes (10): folderName(), Merge, COPY, IMPORT, SAME, Plan, plan(), slug() (+2 more)

### Community 13 - ".mergeFrom"
Cohesion: 0.40
Nodes (4): RemoteScan, RemoteText, memosDir(), merge()

### Community 14 - "AppGraph"
Cohesion: 0.09
Nodes (8): deleteOrphanMemos(), AppGraph, NoterialApp, Lexique, IdeaContent(), IdeaWidget, IdeaWidgetReceiver, TextRow()

### Community 15 - "TextDao"
Cohesion: 0.05
Nodes (21): githubCopy(), BackupDao, BlockEntity, blockLabel(), LibraryItem, SyncEntity, TextEntity, TextFts (+13 more)

### Community 16 - "Updater.kt"
Cohesion: 0.06
Nodes (22): LibraryViewModel, Sort, COLOR, CREATED, TITLE, UPDATED, checkDue(), compareVersions() (+14 more)

### Community 17 - "AppPermission"
Cohesion: 0.18
Nodes (6): AppPermission, BATTERY, INSTALL, MIC, NOTIFICATIONS, PermissionsState

### Community 20 - "RhymeWave.kt"
Cohesion: 0.13
Nodes (6): EditorScreen(), drawWave(), Placed, RhymeWave, RhymeWaveOverlay(), wordCenters()

### Community 21 - "RhymeEngine"
Cohesion: 0.09
Nodes (19): isVowelLetter(), Phonetizer, rules(), syllableCount(), Analysis, Rhyme, RhymeEngine, RhymeQuality (+11 more)

### Community 23 - "ColorNoteImport"
Cohesion: 0.07
Nodes (8): ColorNoteImport, Failure, Note, Reason, DAMAGED, NOT_COLORNOTE, WRONG_PASSWORD, ColorNoteImportTest

### Community 28 - "Common.kt"
Cohesion: 0.11
Nodes (10): cascade(), EmptyIllustration(), EmptyState(), rememberReducedMotion(), SaveStatusChip(), sharedContainer(), LibraryScreen(), SectionLabel() (+2 more)

### Community 30 - "SaveStatus"
Cohesion: 0.40
Nodes (5): SaveStatus, ERROR, PENDING, SAVED, SENT

### Community 31 - "Permissions.kt"
Cohesion: 0.13
Nodes (6): AnimatedCheck(), MorphingBadge(), MorphShape, PermissionAction(), PermissionsScreen(), rememberPermissions()

### Community 34 - "ColorNoteImport.kt"
Cohesion: 0.06
Nodes (10): BeatMeter, ftsQuery(), DiffKind, ADDED, REMOVED, SAME, DiffLine, lineDiff() (+2 more)

### Community 36 - "ColorNoteImportFlow"
Cohesion: 0.17
Nodes (8): ColorNoteImportViewModel, ImportState, AskPassword, Done, Failed, Idle, Reading, Writing

### Community 38 - "MemoUi.kt"
Cohesion: 0.12
Nodes (4): BlockMemos(), Elapsed(), Recorder(), RecordingDot()

### Community 42 - "AudioViewModel"
Cohesion: 0.05
Nodes (15): AbLoop, formatDuration(), formatSpeed(), Memo, memoDir(), memoFile(), memosOf(), snapSpeed() (+7 more)

### Community 44 - "remember"
Cohesion: 0.21
Nodes (7): click(), confirm(), grab(), haptic(), OnChange(), reject(), tick()

### Community 45 - "UpdateUi.kt"
Cohesion: 0.12
Nodes (5): Actions(), Changelog(), inline(), UpdateCheckItem(), UpdateSheet()

### Community 48 - "ColorNoteImportUi.kt"
Cohesion: 0.16
Nodes (5): Busy(), ColorNoteImportFlow(), ColorNoteImportScreen(), Panel(), PasswordDialog()

### Community 51 - "Page"
Cohesion: 0.22
Nodes (9): Page, BATTERY, COPY, GITHUB, IMPORT, INSTALL, INTRO, MIC (+1 more)

## Knowledge Gaps
- **48 isolated node(s):** `INTRO`, `COUPLET`, `REFRAIN`, `PONT`, `OUTRO` (+43 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 378 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **20 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppGraph` connect `AppGraph` to `LibraryScreen.kt`, `IdeaWidget.kt`, `Prompter.kt`, `EditorScreen.kt`, `BackupUi.kt`, `QuickIdeaActivity.kt`, `AudioViewModel`, `remember`, `TextDao`, `ColorNoteImportUi.kt`, `Updater.kt`, `Backup.kt`, `HistoryScreen.kt`, `RhymeUi.kt`, `Permissions.kt`?**
  _High betweenness centrality (0.087) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EditorViewModel` (e.g. with `EditorScreen()` and `History`) actually correct?**
  _`EditorViewModel` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `INTRO`, `COUPLET`, `REFRAIN` to the rest of the system?**
  _48 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06852497096399536 - nodes in this community are weakly interconnected._
- **Why does `AudioViewModel` connect `AudioViewModel` to `ColorNoteImport.kt`, `RhymeWave.kt`, `EditorScreen.kt`, `MemoUi.kt`?**
  _High betweenness centrality (0.072) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.062388591800356503 - nodes in this community are weakly interconnected._
- **Why does `TextEntity` connect `TextDao` to `ColorNoteImport.kt`, `LibraryScreen.kt`, `Prompter.kt`, `QuickIdeaActivity.kt`, `EditorViewModel`, `SyncLogic.kt`, `Updater.kt`, `Backup.kt`, `ColorNoteImport`?**
  _High betweenness centrality (0.061) - this node is a cross-community bridge._