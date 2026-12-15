# Graph Report - Noterial  (2026-12-15)

## Corpus Check
- 10 files · ~2,956 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 17 file(s) not represented in the graph (top: .xml 10, (none) 3, .pro 1)

## Summary
- 83 nodes · 79 edges · 12 communities (6 shown, 6 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f4a1c0ea`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MainActivity.kt
- steps
- android-release.yml
- CLAUDE.md
- env
- Noterial
- on

## God Nodes (most connected - your core abstractions)
1. `steps` - 8 edges
2. `env` - 7 edges
3. `Noterial` - 5 edges
4. `with` - 4 edges
5. `on` - 3 edges
6. `build` - 3 edges
7. `MainActivity` - 3 edges
8. `push` - 2 edges
9. `permissions` - 2 edges
10. `concurrency` - 2 edges

## Surprising Connections (you probably didn't know these)
- None detected - all connections are within the same source files.

## Import Cycles
- None detected.

## Communities (12 total, 6 thin omitted)

### Community 1 - "steps"
Cohesion: 0.15
Nodes (13): runs-on, steps, jobs, build, id, if, name, run (+5 more)

### Community 3 - "android-release.yml"
Cohesion: 0.24
Nodes (5): concurrency, group, name, permissions, contents

### Community 4 - "CLAUDE.md"
Cohesion: 0.29
Nodes (5): Architecture (`app/src/main/java/io/karelisio/noterial`), Commandes, Délégation, graphify, Standards

### Community 5 - "env"
Cohesion: 0.29
Nodes (7): ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_PASSWORD, GH_TOKEN, KEYSTORE, V, env

### Community 6 - "Noterial"
Cohesion: 0.33
Nodes (5): Choix faits quand la demande laissait le choix, Guide pour un ami, Licences, Noterial, Étapes manuelles (mainteneur)

### Community 8 - "on"
Cohesion: 0.50
Nodes (4): on, push, workflow_dispatch, branches

## Knowledge Gaps
- **6 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `steps` connect `steps` to `env`?**
  _High betweenness centrality (0.110) - this node is a cross-community bridge._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.12418300653594772 - nodes in this community are weakly interconnected._
- **Why does `jobs` connect `steps` to `android-release.yml`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._