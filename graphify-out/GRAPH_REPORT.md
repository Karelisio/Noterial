# Graph Report - agent-ab19eb3da0ece4414  (2026-12-15)

## Corpus Check
- 57 files · ~36,639 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 21 file(s) not represented in the graph (top: .xml 12, (none) 4, .pro 1)
- WARNING: 21 of 78 files seen (27%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1150 nodes · 2944 edges · 43 communities (26 shown, 17 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 88 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a6c6582a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MainActivity.kt
- steps
- CLAUDE.md
- EditorScreen.kt
- Noterial
- BackupUi.kt
- EditorViewModel
- TextEntity
- Common.kt
- Updater.kt
- TextDao
- LibraryViewModel.kt
- Page
- Backup.kt
- RhymeUi.kt
- RhymeEngine
- ColorNoteImport
- .push
- Backup
- Permissions.kt
- GitHub.kt
- DiffKind
- ColorNoteImport.kt
- SaveStatus
- AudioViewModel
- AudioLogic.kt
- ColorNoteImportUi.kt
- AudioLogicTest
- InstruBar
- BlockMemos
- .init

## God Nodes (most connected - your core abstractions)
1. `Backup` - 43 edges
2. `EditorViewModel` - 36 edges
3. `AudioViewModel` - 35 edges
4. `TextEntity` - 32 edges
5. `BlockEntity` - 29 edges
6. `TextDao` - 26 edges
7. `ColorNoteImport` - 25 edges
8. `BackupDao` - 21 edges
9. `AppGraph` - 20 edges
10. `ColorNoteImportTest` - 20 edges

## Surprising Connections (you probably didn't know these)
- `Item` --calls--> `gitBlobSha()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/backup/Backup.kt → app/src/main/java/io/karelisio/noterial/backup/SyncLogic.kt
- `OnboardingScreen()` --calls--> `PermissionAction()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/Onboarding.kt → app/src/main/java/io/karelisio/noterial/ui/Permissions.kt
- `OnboardingScreen()` --calls--> `rememberPermissions()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/Onboarding.kt → app/src/main/java/io/karelisio/noterial/ui/Permissions.kt
- `Hero()` --calls--> `MorphingBadge()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/Onboarding.kt → app/src/main/java/io/karelisio/noterial/ui/Permissions.kt
- `Lexique` --calls--> `Phonetizer`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/rhyme/Lexique.kt → app/src/main/java/io/karelisio/noterial/rhyme/Phonetizer.kt

## Import Cycles
- None detected.

## Communities (43 total, 17 thin omitted)

### Community 0 - "MainActivity.kt"
Cohesion: 0.06
Nodes (15): BackupConnect, Editor, ImportColorNote, MainActivity, NoterialNav(), VersionHistory, AboutScreen(), lexiqueCredit() (+7 more)

### Community 1 - "steps"
Cohesion: 0.06
Nodes (29): runs-on, steps, concurrency, group, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_PASSWORD, GH_TOKEN (+21 more)

### Community 4 - "CLAUDE.md"
Cohesion: 0.29
Nodes (5): Architecture (`app/src/main/java/io/karelisio/noterial`), Commandes, Délégation, graphify, Standards

### Community 5 - "EditorScreen.kt"
Cohesion: 0.05
Nodes (3): Analysis, EditorScreen(), cardColor()

### Community 6 - "Noterial"
Cohesion: 0.33
Nodes (5): Choix faits quand la demande laissait le choix, Guide pour un ami, Licences, Noterial, Étapes manuelles (mainteneur)

### Community 7 - "BackupUi.kt"
Cohesion: 0.07
Nodes (30): BackupSettings(), BusyButton(), ChooseStep(), clearText(), ConnectStep, CHOOSE, PASTE, RECOVER (+22 more)

### Community 8 - "EditorViewModel"
Cohesion: 0.08
Nodes (11): BlockType, COUPLET, INTRO, OUTRO, PONT, REFRAIN, VRAC, Doc (+3 more)

### Community 12 - "TextEntity"
Cohesion: 0.05
Nodes (31): folderName(), gitBlobSha(), githubCopy(), memosDir(), Merge, merge(), COPY, IMPORT (+23 more)

### Community 13 - "Common.kt"
Cohesion: 0.14
Nodes (3): EmptyState(), SaveStatusChip(), sharedContainer()

### Community 14 - "Updater.kt"
Cohesion: 0.09
Nodes (20): checkDue(), compareVersions(), parseRelease(), Release, Updater, UpdateReceiver, UpdateState, Available (+12 more)

### Community 16 - "LibraryViewModel.kt"
Cohesion: 0.06
Nodes (11): deleteOrphanMemos(), ftsQuery(), AppGraph, NoterialApp, Lexique, LibraryViewModel, Sort, CREATED (+3 more)

### Community 17 - "Page"
Cohesion: 0.10
Nodes (16): Page, BATTERY, COPY, GITHUB, IMPORT, INSTALL, INTRO, MIC (+8 more)

### Community 18 - "Backup.kt"
Cohesion: 0.08
Nodes (3): BackupWorker, RemoteScan, RemoteText

### Community 20 - "RhymeUi.kt"
Cohesion: 0.09
Nodes (7): RhymeBar(), RhymeChip(), rhymeColors(), rhymeHighlights(), RhymeSheet(), rhymesOf(), SyllableGutter()

### Community 21 - "RhymeEngine"
Cohesion: 0.13
Nodes (11): isVowelLetter(), Phonetizer, rules(), syllableCount(), Rhyme, RhymeEngine, RhymeQuality, ASSONANCE (+3 more)

### Community 23 - "ColorNoteImport"
Cohesion: 0.08
Nodes (16): ColorNoteImport, Failure, Note, Reason, DAMAGED, NOT_COLORNOTE, WRONG_PASSWORD, ColorNoteImportViewModel (+8 more)

### Community 25 - "Backup"
Cohesion: 0.16
Nodes (4): Backup, Item, BackupState, Result

### Community 26 - "Permissions.kt"
Cohesion: 0.06
Nodes (5): AnimatedCheck(), MorphingBadge(), MorphShape, PermissionAction(), PermissionsScreen()

### Community 30 - "DiffKind"
Cohesion: 0.27
Nodes (7): DiffKind, ADDED, REMOVED, SAME, DiffLine, lineDiff(), LineDiffTest

### Community 35 - "SaveStatus"
Cohesion: 0.40
Nodes (5): SaveStatus, ERROR, PENDING, SAVED, SENT

### Community 36 - "AudioViewModel"
Cohesion: 0.18
Nodes (3): AudioViewModel, Prompter(), PrompterOverlay()

### Community 38 - "AudioLogic.kt"
Cohesion: 0.29
Nodes (4): Memo, memoDir(), memoFile(), MemoRow()

### Community 39 - "ColorNoteImportUi.kt"
Cohesion: 0.10
Nodes (5): Busy(), ColorNoteImportFlow(), ColorNoteImportScreen(), Panel(), PasswordDialog()

### Community 42 - "AudioLogicTest"
Cohesion: 0.16
Nodes (6): AbLoop, formatDuration(), formatSpeed(), memosOf(), snapSpeed(), AudioLogicTest

### Community 43 - "InstruBar"
Cohesion: 0.40
Nodes (3): InstruBar(), InstruMenu(), rememberReducedMotion()

### Community 47 - "BlockMemos"
Cohesion: 0.67
Nodes (4): BlockMemos(), Elapsed(), Recorder(), RecordingDot()

## Knowledge Gaps
- **47 isolated node(s):** `REPO`, `TOKEN`, `PASTE`, `CHOOSE`, `RECOVER` (+42 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 350 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **17 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppGraph` connect `LibraryViewModel.kt` to `LibraryScreen.kt`, `EditorScreen.kt`, `BackupUi.kt`, `ColorNoteImportUi.kt`, `AudioLogicTest`, `Updater.kt`, `TextDao`, `Backup.kt`, `RhymeUi.kt`, `HistoryScreen.kt`, `Permissions.kt`, `Onboarding.kt`, `Prompter.kt`?**
  _High betweenness centrality (0.108) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EditorViewModel` (e.g. with `EditorScreen()` and `History`) actually correct?**
  _`EditorViewModel` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `REPO`, `TOKEN`, `PASTE` to the rest of the system?**
  _47 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06280193236714976 - nodes in this community are weakly interconnected._
- **Why does `TextEntity` connect `TextEntity` to `ColorNoteImport.kt`, `LibraryScreen.kt`, `ColorNoteImportUi.kt`, `EditorViewModel`, `TextDao`, `LibraryViewModel.kt`, `Backup.kt`?**
  _High betweenness centrality (0.077) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.062388591800356503 - nodes in this community are weakly interconnected._
- **Why does `Backup` connect `Backup` to `MainActivity.kt`, `EditorScreen.kt`, `BackupUi.kt`, `TextEntity`, `.init`, `LibraryViewModel.kt`, `Backup.kt`, `.push`, `GitHub.kt`, `Onboarding.kt`, `.copy`?**
  _High betweenness centrality (0.050) - this node is a cross-community bridge._