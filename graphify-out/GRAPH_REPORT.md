# Graph Report - Noterial  (2026-12-15)

## Corpus Check
- 62 files · ~41,288 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 24 file(s) not represented in the graph (top: .xml 16, (none) 3, .pro 1)
- WARNING: 24 of 86 files seen (28%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1257 nodes · 3334 edges · 63 communities (27 shown, 36 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 101 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `e79a4220`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MainActivity.kt
- steps
- Theme.kt
- CLAUDE.md
- Noterial
- BackupUi.kt
- EditorViewModel
- SyncLogic.kt
- .encode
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
- AudioLogic.kt
- BackupUi.kt
- ColorNoteImportUi.kt
- ColorNoteImport.kt
- ColorNoteImportFlow
- TextDao
- Entities.kt
- AudioViewModel
- AppGraph
- AboutScreen
- rememberReducedMotion
- MemoRow
- Lexique
- IdeaContent
- IdeaWidget
- AudioLogicTest
- Item
- NoterialNav
- SaveStatus
- Merge
- DiffView
- .init
- TrashScreen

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
- `EmptyIllustration()` --calls--> `MorphShape`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/Common.kt → app/src/main/java/io/karelisio/noterial/ui/Permissions.kt
- `AudioViewModel` --calls--> `BeatMeter`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/audio/AudioViewModel.kt → app/src/main/java/io/karelisio/noterial/audio/BeatMeter.kt
- `Lexique` --calls--> `Phonetizer`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/rhyme/Lexique.kt → app/src/main/java/io/karelisio/noterial/rhyme/Phonetizer.kt
- `EditorScreen()` --calls--> `EditorViewModel`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt → app/src/main/java/io/karelisio/noterial/ui/editor/EditorViewModel.kt
- `MorphingBadge()` --calls--> `rememberReducedMotion()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/Permissions.kt → app/src/main/java/io/karelisio/noterial/ui/Common.kt

## Import Cycles
- None detected.

## Communities (63 total, 36 thin omitted)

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

### Community 8 - "EditorViewModel"
Cohesion: 0.07
Nodes (12): BlockType, COUPLET, INTRO, OUTRO, PONT, REFRAIN, VRAC, EditorViewModel (+4 more)

### Community 12 - "SyncLogic.kt"
Cohesion: 0.16
Nodes (8): folderName(), githubCopy(), merge(), Plan, plan(), slug(), textPath(), SyncLogicTest

### Community 13 - ".encode"
Cohesion: 0.19
Nodes (4): blockLabel(), MarkdownCodec, plain(), MarkdownCodecTest

### Community 14 - "Updater.kt"
Cohesion: 0.09
Nodes (20): checkDue(), compareVersions(), parseRelease(), Release, Updater, UpdateReceiver, UpdateState, Available (+12 more)

### Community 16 - "LibraryViewModel.kt"
Cohesion: 0.11
Nodes (5): LibraryViewModel, Sort, CREATED, TITLE, UPDATED

### Community 17 - "Page"
Cohesion: 0.07
Nodes (23): Hero(), OnboardingScreen(), Page, BATTERY, COPY, GITHUB, IMPORT, INSTALL (+15 more)

### Community 20 - "RhymeWave.kt"
Cohesion: 0.07
Nodes (7): EditorScreen(), drawWave(), Placed, RhymeWave, RhymeWaveOverlay(), wordCenters(), rature()

### Community 21 - "RhymeEngine"
Cohesion: 0.09
Nodes (19): isVowelLetter(), Phonetizer, rules(), syllableCount(), Analysis, Rhyme, RhymeEngine, RhymeQuality (+11 more)

### Community 23 - "ColorNoteImport"
Cohesion: 0.07
Nodes (8): ColorNoteImport, Failure, Note, Reason, DAMAGED, NOT_COLORNOTE, WRONG_PASSWORD, ColorNoteImportTest

### Community 24 - ".push"
Cohesion: 0.21
Nodes (4): RemoteScan, RemoteText, GitHub, memosDir()

### Community 30 - "AudioLogic.kt"
Cohesion: 0.15
Nodes (7): formatDuration(), formatSpeed(), memoDir(), memoFile(), snapSpeed(), InstruBar(), InstruMenu()

### Community 32 - "BackupUi.kt"
Cohesion: 0.09
Nodes (7): click(), confirm(), grab(), haptic(), OnChange(), reject(), tick()

### Community 34 - "ColorNoteImport.kt"
Cohesion: 0.06
Nodes (10): BeatMeter, ftsQuery(), DiffKind, ADDED, REMOVED, SAME, DiffLine, lineDiff() (+2 more)

### Community 36 - "ColorNoteImportFlow"
Cohesion: 0.12
Nodes (13): Busy(), ColorNoteImportFlow(), ColorNoteImportScreen(), ColorNoteImportViewModel, ImportState, AskPassword, Done, Failed (+5 more)

### Community 41 - "Entities.kt"
Cohesion: 0.18
Nodes (8): BlockEntity, SyncEntity, TextEntity, TextFts, VersionEntity, NoterialDb, Doc, saveIdea()

### Community 43 - "AudioViewModel"
Cohesion: 0.24
Nodes (3): AudioViewModel, Prompter(), PrompterOverlay()

### Community 44 - "AppGraph"
Cohesion: 0.18
Nodes (3): deleteOrphanMemos(), AppGraph, NoterialApp

### Community 46 - "rememberReducedMotion"
Cohesion: 0.26
Nodes (9): cascade(), EmptyIllustration(), EmptyState(), rememberReducedMotion(), SaveStatusChip(), sharedContainer(), LibraryScreen(), SectionLabel() (+1 more)

### Community 47 - "MemoRow"
Cohesion: 0.30
Nodes (7): Memo, memosOf(), BlockMemos(), Elapsed(), MemoRow(), Recorder(), RecordingDot()

### Community 55 - "NoterialNav"
Cohesion: 0.31
Nodes (6): BackupConnect, Editor, ImportColorNote, NoterialNav(), VersionHistory, SettingsScreen()

### Community 57 - "SaveStatus"
Cohesion: 0.40
Nodes (5): SaveStatus, ERROR, PENDING, SAVED, SENT

### Community 58 - "Merge"
Cohesion: 0.50
Nodes (4): Merge, COPY, IMPORT, SAME

### Community 59 - "DiffView"
Cohesion: 0.36
Nodes (6): DiffView(), formatDate(), HistoryScreen(), Legend(), Quad, VersionCard()

## Knowledge Gaps
- **47 isolated node(s):** `IMPORT`, `COPY`, `SAME`, `Idle`, `Checking` (+42 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 371 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **36 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppGraph` connect `AppGraph` to `EditorScreen.kt`, `Updater.kt`, `TextDao`, `LibraryViewModel.kt`, `Backup.kt`, `HistoryScreen.kt`, `Permissions.kt`, `Onboarding.kt`, `RhymeUi.kt`, `AudioLogic.kt`, `Prompter.kt`, `BackupUi.kt`, `ColorNoteImportUi.kt`, `IdeaWidget.kt`, `EditorViewModel.kt`, `QuickIdeaActivity.kt`, `TextDao`, `TrashScreen.kt`, `Lexique`?**
  _High betweenness centrality (0.102) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EditorViewModel` (e.g. with `EditorScreen()` and `History`) actually correct?**
  _`EditorViewModel` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `IMPORT`, `COPY`, `SAME` to the rest of the system?**
  _47 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08666666666666667 - nodes in this community are weakly interconnected._
- **Why does `TextEntity` connect `Entities.kt` to `ColorNoteImport.kt`, `LibraryScreen.kt`, `EditorViewModel.kt`, `QuickIdeaActivity.kt`, `TextDao`, `EditorViewModel`, `SyncLogic.kt`, `.encode`, `TextDao`, `LibraryViewModel.kt`, `Backup.kt`, `ColorNoteImport`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.062388591800356503 - nodes in this community are weakly interconnected._
- **Why does `BlockEntity` connect `Entities.kt` to `ColorNoteImport.kt`, `EditorScreen.kt`, `EditorViewModel.kt`, `QuickIdeaActivity.kt`, `TextDao`, `EditorViewModel`, `AudioViewModel`, `SyncLogic.kt`, `.encode`, `ColorNoteImport`, `Prompter.kt`?**
  _High betweenness centrality (0.054) - this node is a cross-community bridge._