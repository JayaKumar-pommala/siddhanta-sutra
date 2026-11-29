# Siddhanta Sutra — Input-domain review

Reviewed all eight dossiers and master README against the requirement that general equality search and sorting accept arbitrary random unsorted data. The input archive was checked against its extracted files. The research family names and Sanskrit source evidence are preserved.

| Cycle | Review finding | Revision |
|---|---|---|
| SS-01 | Endpoint/proportional search invalid on unsorted arrays | Explicit ordered-only precondition, counterexample, dispatch to SS-03, ordered-view build and position cost |
| SS-02 | Existing min/max illustration favors a high-value query; random blocks can overlap | Seeded random fixture, in-range miss and all-block survival, compressed ordered representation separate |
| SS-03 | Unsorted direct/index routes valid; random index latency slower than hash reference | Seeded mixed queries and precise original-index contract; no blanket complexity gain |
| SS-04 | A ranking order is needed; numerical sorting is not necessary | Encounter-order arbitrary inventory example |
| SS-05 | Edge order is irrelevant; reverse adjacency and queues cost memory | Shuffled directed weighted graph example |
| SS-06 | Text sequence order is intrinsic, sorting destroys search semantics | Irregular string and unordered dictionary examples |
| SS-07 | Existing examples emphasize invariants and sparse disorder | Random signed input and stable duplicate ID permutation; adaptive fallback obligation |
| SS-08 | Coordinate mapping does not itself provide an index | Unsorted records, duplicate original IDs, boundary filtering, directory and output-order cost |

## Verification scope

The added array, permutation, string, graph and coordinate examples were checked with executable Python reference calculations. Original blockquoted Sanskrit lines and all archived evidence files are byte-preserved (verse line comparison for dossier text). No algorithm implementation or runtime benchmark was executed. No live GitHub rendering check or fresh Sanskrit witness audit was performed. Original benchmark results remain reference results; random-input superiority is open for SS-03 lookup, and worst-case sublinear auxiliary storage is open for comparator-only object sorting. The new random fixture is a reproducible illustration, not a statistically sufficient performance dataset.
