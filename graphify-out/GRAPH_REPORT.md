# Graph Report - Noterial  (2026-12-15)

## Corpus Check
- 28 files · ~10,288 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 19 file(s) not represented in the graph (top: .xml 11, (none) 3, .pro 1)

## Summary
- 438 nodes · 760 edges · 20 communities (9 shown, 11 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 6 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `ba2833d4`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MainActivity.kt
- steps
- Theme.kt
- CLAUDE.md
- Noterial
- EditorViewModel
- TextEntity
- Common.kt
- TextDao
- EditorViewModel.kt
- LibraryViewModel.kt
- History

## God Nodes (most connected - your core abstractions)
1. `EditorViewModel` - 29 edges
2. `TextDao` - 23 edges
3. `TextEntity` - 22 edges
4. `BlockEntity` - 20 edges
5. `BlockType` - 12 edges
6. `LibraryItem` - 9 edges
7. `EmptyState()` - 9 edges
8. `BlockItem()` - 9 edges
9. `NoterialNav()` - 8 edges
10. `NoterialDb` - 8 edges

## Surprising Connections (you probably didn't know these)
- `SettingsScreen()` --calls--> `EmptyState()`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/SettingsScreen.kt → app/src/main/java/io/karelisio/noterial/ui/Common.kt
- `EditorViewModel` --calls--> `History`  [INFERRED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorViewModel.kt → app/src/main/java/io/karelisio/noterial/ui/editor/History.kt
- `NoterialNav()` --calls--> `EditorScreen()`  [EXTRACTED]
  app/src/main/java/io/karelisio/noterial/MainActivity.kt → app/src/main/java/io/karelisio/noterial/ui/editor/EditorScreen.kt
- `AppGraph` --references--> `TextDao`  [EXTRACTED]
  app/src/main/java/io/karelisio/noterial/NoterialApp.kt → app/src/main/java/io/karelisio/noterial/data/TextDao.kt
- `Doc` --references--> `TextEntity`  [EXTRACTED]
  app/src/main/java/io/karelisio/noterial/ui/editor/EditorViewModel.kt → app/src/main/java/io/karelisio/noterial/data/Entities.kt

## Import Cycles
- None detected.

## Communities (20 total, 11 thin omitted)

### Community 0 - "MainActivity.kt"
Cohesion: 0.07
Nodes (9): Editor, MainActivity, NoterialNav(), LibraryScreen(), SectionLabel(), SortMenu(), ConfirmDialog(), TrashScreen() (+1 more)

### Community 1 - "steps"
Cohesion: 0.06
Nodes (29): runs-on, steps, concurrency, group, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_PASSWORD, GH_TOKEN (+21 more)

### Community 4 - "CLAUDE.md"
Cohesion: 0.29
Nodes (5): Architecture (`app/src/main/java/io/karelisio/noterial`), Commandes, Délégation, graphify, Standards

### Community 6 - "Noterial"
Cohesion: 0.33
Nodes (5): Choix faits quand la demande laissait le choix, Guide pour un ami, Licences, Noterial, Étapes manuelles (mainteneur)

### Community 8 - "EditorViewModel"
Cohesion: 0.10
Nodes (12): BlockType, COUPLET, INTRO, OUTRO, PONT, REFRAIN, VRAC, BlockItem() (+4 more)

### Community 12 - "TextEntity"
Cohesion: 0.13
Nodes (8): BlockEntity, blockLabel(), LibraryItem, TextEntity, TextFts, NoterialDb, MarkdownCodec, MarkdownCodecTest

### Community 13 - "Common.kt"
Cohesion: 0.08
Nodes (8): EmptyState(), SaveStatus, ERROR, PENDING, SAVED, SENT, SaveStatusChip(), sharedContainer()

### Community 17 - "LibraryViewModel.kt"
Cohesion: 0.11
Nodes (5): LibraryViewModel, Sort, CREATED, TITLE, UPDATED

### Community 18 - "History"
Cohesion: 0.18
Nodes (4): ftsQuery(), History, FtsQueryTest, HistoryTest

## Knowledge Gaps
- **13 isolated node(s):** `INTRO`, `COUPLET`, `REFRAIN`, `PONT`, `OUTRO` (+8 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 212 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **11 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TextEntity` connect `TextEntity` to `LibraryScreen.kt`, `EditorViewModel`, `TextDao`, `EditorViewModel.kt`, `LibraryViewModel.kt`?**
  _High betweenness centrality (0.152) - this node is a cross-community bridge._
- **What connects `INTRO`, `COUPLET`, `REFRAIN` to the rest of the system?**
  _13 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07394957983193277 - nodes in this community are weakly interconnected._
- **Why does `EditorViewModel` connect `EditorViewModel` to `EditorViewModel.kt`, `History`, `TextEntity`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.062388591800356503 - nodes in this community are weakly interconnected._
- **Why does `BlockEntity` connect `TextEntity` to `EditorViewModel`, `EditorViewModel.kt`, `EditorScreen.kt`, `TextDao`?**
  _High betweenness centrality (0.073) - this node is a cross-community bridge._
- **Should `Theme.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.12418300653594772 - nodes in this community are weakly interconnected._