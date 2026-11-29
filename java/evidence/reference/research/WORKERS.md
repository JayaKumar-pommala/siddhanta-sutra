# Phase 1A — worker ledger

Execution model: separate logical workstreams executed and integrated in this session. Independent autonomous worker agents were not available; these are workstream IDs, not claims of separately launched agents. No background task or remote repository publication. Search/sort core only, no List/Set/Map adapters or databases.

| Worker | Research task | Delivered evidence | Status |
|---|---|---|---|
| W01 — formula and scope | Reopen prior C++ dossier; map documented SC invariants, direction, exclusion, partitioning, position recovery and place-value relationships to Java array operations | `research/PRIOR_CPP_DOSSIER.md`, `README.md` | Complete for this cycle; no new manuscript audit and no reinspection of the full SC32 archive |
| W02 — SS-JS-01 primitive | Exact first/last/all/contains; portable scalar and independent lane experiment; optional JDK vector module | `SiddhantaSearch.java`, `VectorSearch.java`, vector CSV/logs | Implemented and verified; vector speed benefit conditional; portable lane route not promoted |
| W03 — SS-JS-01 arbitrary objects | Equality, null, primitive/generic extractors, predicates and encounter order | `SiddhantaSearch.java`, `Verification.java`, final search CSV | Implemented; generic extraction remains linear and no measured general speed advantage |
| W04 — SS-JT-01 primitive | Fused invariant/order/range scan; signed byte partition; direct placement; bounded dense count | `SiddhantaSort.java`, primitive sort rows | Implemented; substantial gain against JDK sort for several distributions; slower than LSD on random keys |
| W05 — SS-JT-01 arbitrary objects | Stable int and long key ordering, key extraction once, permutation cycles; comparator-based natural merges | `SiddhantaSort.java`, object benchmark rows | Implemented; numeric-key speed gain with added memory; comparator-only remains experimental |
| W06 — verification | Independent scalar/stream oracle, JDK sort oracle, identity and stability checks, extremes, nulls, callback counts | `Verification.java`, `verification.json`, vector checks and benchmark logs | 625,684 core assertions, zero observed failures; 21,672 vector assertions per run (same test shape, separate seeds) |
| W07 — modern references | Actual OpenJDK Arrays.sort and Arrays.asList().indexOf; independent scalar and adaptive LSD references; thread allocation measurements | `Bench.java`, `VectorBench.java`, CSV evidence | Complete for available references; JMH, third-party primitive libraries, parallel sort and Java 17 runtime still pending |
| W08 — integration | Compile with Java 17 target; separate optional JDK vector build; archive and reproducibility instructions | `build.sh`, `build-vector.sh`, JARs, manifest | Complete; OpenJDK 21 runtime tested |

## Cycle gates

- SS-JS-01: implemented; portable direct search is O(n), vector route faster on selected large primitive workloads; no universal win. No persistent index in this cycle.
- SS-JT-01: implemented; primitive fixed-width order and stable numeric-key object paths verified. Comparator-only path correct on tested data but slower, not promoted as a performance replacement.
- SS-JS-02 through JS-07 and SS-JT-02 through JT-07: pending formal research cycles. Coordinate partition and destination permutation already used as compatible supporting operations in JT-01; do not mark the subsequent standalone cycles complete.
- Phase 1B List/Set/Map/Queue/Deque and custom collection adapters: deferred until core algorithms are validated and optimized.
- Phase 2 relational database search/sort: deferred.
