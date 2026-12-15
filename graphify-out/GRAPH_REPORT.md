# Graph Report - agent-a1b2111f2319dd5ef  (2026-12-15)

## Corpus Check
- 62 files · ~41,152 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 25 file(s) not represented in the graph (top: .xml 16, (none) 4, .pro 1)
- WARNING: 25 of 87 files seen (29%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1256 nodes · 3331 edges · 59 communities (29 shown, 30 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 100 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a60ee3a3`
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
- BackupUi.kt
- ColorNoteImport.kt
- ColorNoteImportFlow
- EditorViewModel.kt
- Updater.kt
- Entities.kt
- AudioViewModel
- .check
- AppGraph
- UpdateSheet
- .analyze
- History
- EditorScreen
- Lexique
- IdeaContent
- IdeaWidget
- RhymeEngineTest
- Item
- .onCreate
- SaveStatus
- Merge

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
- `rature()` --calls--> `rememberReducedMotion()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/Rature.kt → app/src/main/java/io/karelisio/noterial/ui/Common.kt
- `EditorScreen()` --calls--> `Placed`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/RhymeWave.kt
- `EditorScreen()` --calls--> `RhymeWave`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/RhymeWave.kt
- `EmptyIllustration()` --calls--> `MorphShape`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/Common.kt → app/src/main/java/io/karelisio/noterial/ui/Permissions.kt
- `AudioViewModel` --calls--> `BeatMeter`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/AudioViewModel.kt → app/src/main/java/io/karelisio/noterial/audio/BeatMeter.kt

## Import Cycles
- None detected.

## Communities (59 total, 30 thin omitted)

### Community 0 - "MainActivity.kt"
Cohesion: 0.09
Nodes (7): BackupConnect, Editor, ImportColorNote, MainActivity, NoterialNav(), VersionHistory, SettingsScreen()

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
Cohesion: 0.12
Nodes (27): BackupSettings(), BusyButton(), ChooseStep(), clearText(), ConnectStep, CHOOSE, PASTE, RECOVER (+19 more)

### Community 12 - "SyncLogic.kt"
Cohesion: 0.15
Nodes (8): folderName(), memosDir(), merge(), Plan, plan(), slug(), textPath(), SyncLogicTest

### Community 13 - ".encode"
Cohesion: 0.16
Nodes (10): blockLabel(), MarkdownCodec, DiffView(), formatDate(), HistoryScreen(), Legend(), plain(), Quad (+2 more)

### Community 14 - "Release"
Cohesion: 0.30
Nodes (10): Release, UpdateState, Available, Checking, Downloading, Failed, Idle, Installing (+2 more)

### Community 15 - "TextDao"
Cohesion: 0.10
Nodes (3): BackupDao, LibraryItem, TextDao

### Community 16 - "LibraryViewModel.kt"
Cohesion: 0.08
Nodes (16): cascade(), EmptyIllustration(), EmptyState(), rememberReducedMotion(), SaveStatusChip(), sharedContainer(), LibraryScreen(), SectionLabel() (+8 more)

### Community 17 - "Page"
Cohesion: 0.07
Nodes (23): Hero(), OnboardingScreen(), Page, BATTERY, COPY, GITHUB, IMPORT, INSTALL (+15 more)

### Community 18 - "Backup.kt"
Cohesion: 0.08
Nodes (3): BackupWorker, RemoteScan, RemoteText

### Community 20 - "RhymeWave.kt"
Cohesion: 0.09
Nodes (6): drawWave(), Placed, RhymeWave, RhymeWaveOverlay(), wordCenters(), rature()

### Community 21 - "RhymeEngine"
Cohesion: 0.29
Nodes (6): Rhyme, RhymeEngine, RhymeQuality, ASSONANCE, RICHE, SUFFISANTE

### Community 23 - "ColorNoteImport"
Cohesion: 0.11
Nodes (9): ColorNoteImport, Failure, Note, Reason, DAMAGED, NOT_COLORNOTE, WRONG_PASSWORD, Result (+1 more)

### Community 29 - "RhymeUi.kt"
Cohesion: 0.13
Nodes (7): RhymeBar(), RhymeChip(), rhymeColors(), rhymeHighlights(), RhymeSheet(), rhymesOf(), SyllableGutter()

### Community 30 - "DiffKind"
Cohesion: 0.27
Nodes (7): DiffKind, ADDED, REMOVED, SAME, DiffLine, lineDiff(), LineDiffTest

### Community 32 - "BackupUi.kt"
Cohesion: 0.08
Nodes (8): AppGraph, click(), confirm(), grab(), haptic(), OnChange(), reject(), tick()

### Community 34 - "ColorNoteImport.kt"
Cohesion: 0.06
Nodes (3): BeatMeter, ftsQuery(), FtsQueryTest

### Community 36 - "ColorNoteImportFlow"
Cohesion: 0.12
Nodes (13): Busy(), ColorNoteImportFlow(), ColorNoteImportScreen(), ColorNoteImportViewModel, ImportState, AskPassword, Done, Failed (+5 more)

### Community 37 - "EditorViewModel.kt"
Cohesion: 0.12
Nodes (7): BlockType, COUPLET, INTRO, OUTRO, PONT, REFRAIN, VRAC

### Community 41 - "Entities.kt"
Cohesion: 0.18
Nodes (8): githubCopy(), BlockEntity, SyncEntity, TextEntity, TextFts, VersionEntity, NoterialDb, saveIdea()

### Community 42 - "AudioViewModel"
Cohesion: 0.05
Nodes (19): AbLoop, formatDuration(), formatSpeed(), Memo, memoDir(), memoFile(), memosOf(), snapSpeed() (+11 more)

### Community 43 - ".check"
Cohesion: 0.29
Nodes (4): checkDue(), compareVersions(), parseRelease(), UpdaterTest

### Community 45 - "UpdateSheet"
Cohesion: 0.24
Nodes (7): AboutScreen(), lexiqueCredit(), Actions(), Changelog(), inline(), UpdateCheckItem(), UpdateSheet()

### Community 46 - ".analyze"
Cohesion: 0.35
Nodes (4): isVowelLetter(), Phonetizer, rules(), syllableCount()

### Community 48 - "EditorScreen"
Cohesion: 0.24
Nodes (3): Analysis, EditorScreen(), cardColor()

### Community 57 - "SaveStatus"
Cohesion: 0.40
Nodes (5): SaveStatus, ERROR, PENDING, SAVED, SENT

### Community 58 - "Merge"
Cohesion: 0.50
Nodes (4): Merge, COPY, IMPORT, SAME

## Knowledge Gaps
- **47 isolated node(s):** `Checking`, `Idle`, `UpToDate`, `Idle`, `Reading` (+42 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 371 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **30 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppGraph` connect `BackupUi.kt` to `LibraryScreen.kt`, `EditorScreen.kt`, `TextDao`, `LibraryViewModel.kt`, `Backup.kt`, `HistoryScreen.kt`, `Permissions.kt`, `Common.kt`, `RhymeUi.kt`, `InstruBar.kt`, `ColorNoteImportUi.kt`, `IdeaWidget.kt`, `EditorViewModel.kt`, `SettingsScreen.kt`, `QuickIdeaActivity.kt`, `Updater.kt`, `AudioViewModel`, `AppGraph`, `Lexique`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EditorViewModel` (e.g. with `EditorScreen()` and `History`) actually correct?**
  _`EditorViewModel` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Checking`, `Idle`, `UpToDate` to the rest of the system?**
  _47 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08522727272727272 - nodes in this community are weakly interconnected._
- **Why does `TextEntity` connect `Entities.kt` to `ColorNoteImport.kt`, `LibraryScreen.kt`, `EditorViewModel.kt`, `QuickIdeaActivity.kt`, `EditorViewModel`, `SyncLogic.kt`, `.encode`, `TextDao`, `LibraryViewModel.kt`, `Backup.kt`, `ColorNoteImport`?**
  _High betweenness centrality (0.079) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.062388591800356503 - nodes in this community are weakly interconnected._
- **Why does `Backup` connect `Backup` to `MainActivity.kt`, `EditorScreen.kt`, `BackupUi.kt`, `EditorViewModel`, `Entities.kt`, `SyncLogic.kt`, `.encode`, `AppGraph`, `Backup.kt`, `Item`, `.push`, `.write`, `GitHub.kt`, `Common.kt`?**
  _High betweenness centrality (0.072) - this node is a cross-community bridge._