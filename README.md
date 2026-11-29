# सिद्धान्तसूत्र — SS-01 to SS-08 research dossiers

Repository: `siddhanta-sutra` · Maven group `org.siddhanta` · target Java package `org.siddhanta.sutra` · artifact `siddhanta-sutra-core`.

This is the segregated edition of the previously supplied 23-algorithm mapping. Eight broad research families retain their original meanings. Some modern algorithms intentionally map to two families. SS-04 remains a distinct combinatorial family even though it has no direct row in the original 23 algorithms. SS-09 and SS-10 are cross-cutting layers, not replacements for any of the eight. No implementation or benchmark was newly executed. Historical data and mathematical qualifications remain distinct from proposed extensions.

## Flat repository structure

```text
siddhanta-sutra/shared/dossiers/
├── README.md
├── SS-01.md
├── SS-02.md
├── SS-03.md
├── SS-04.md
├── SS-05.md
├── SS-06.md
├── SS-07.md
├── SS-08.md
├── evidence/
└── MANIFEST.csv
```

The eight standalone Markdown files and the master README are at the same directory level.

## Cycle register

| Cycle | Name | Mathematical combination | Original mappings | Status |
|---|---|---|---|---|
| [SS-01](SS-01.md) | Direct proportional search | त्रैराशिक + दृष्टि + अभेद | Binary search (shared with SS-02) | C++ prototype implemented; Java-specific proportional route not yet validated. |
| [SS-02](SS-02.md) | Formula-compressed search | प्रतिचक्र + लय + सम्बन्ध + संक्षेप | Binary search; hash lookup (with SS-03); balanced BST (with SS-08) | C++ arithmetic-block prototype implemented; general Java compressed ordered index pending. |
| [SS-03](SS-03.md) | Mathematical exclusion search | कुट्टक + वेध + आवर्त | Linear search; hash lookup (with SS-02); Rabin–Karp (with SS-06) | SS-03U C++ regional index and SS-JS-01 Java scans implemented; general congruence solver and Java indexed route pending. |
| [SS-04](SS-04.md) | Direct combinatorial rank retrieval | नष्ट + उद्दिष्ट + अङ्कपाश | Direct access to combinatorial search spaces (additional original family) | Design only in Siddhanta Sutra; no new rank/unrank implementation or benchmark. |
| [SS-05](SS-05.md) | Graph and shortest-path search | दिशा + प्रतिचक्र + बहुचक्र | BFS; DFS; Dijkstra; A* (with SS-09) | Design only; graph research deferred beyond current array core. |
| [SS-06](SS-06.md) | Pattern and string search | लय + सममिति + वेध | Trie (with SS-08); KMP; Boyer–Moore; Rabin–Karp (with SS-03) | Design only; generic String comparator sorting is not string-pattern search. |
| [SS-07](SS-07.md) | Adaptive sorting | समन्वय + संक्षेप | All ten original sorting algorithms; shared routes SS-08 and SS-09 | C++ SS-07U and Java SS-JT-01, JT-02O, JT-03O implemented; remaining cases and large-scale gates open. |
| [SS-08](SS-08.md) | Multidimensional search and coordinate indexing | सर्वतोभद्र + शतपद | Balanced/unbalanced BST; trie; counting sort; external merge sort | Design only as a dedicated cycle; regional and digit partitioning are existing supporting mechanisms, not complete SS-08. |

## Scope freeze and dependencies

Phase 1A is core Java `int[]`, `long[]`, arbitrary `T[]` search/sort (no domain-specific object type). Prioritize SS-03 direct/unsorted and SS-07 primitive/stable comparator sorting; SS-01/02 support sorted or certified representations. Phase 1B List, Set, Map, Queue, Deque and custom collections follow core validation. Phase 1C parallel/concurrent. Phase 2 relational databases, Phase 3 distributed processing. Graph/string/combinatorial/multidimensional dossiers retain earlier design for completeness; they are not authorized current implementation tasks. External sort is deferred. Target name migration is not performed; original packages and source artifacts remain unchanged.

### SS-09 — गति + श्रेष्ठपथ (shared planner)

Select a **valid** strategy according to lifecycle cost:

$$T_{total}=T_{build}+Q T_{lookup}+U T_{update}+T_{sort}+T_{IO},\quad M_{peak}\le M_{budget}.$$

Q = queries, U = updates (not numerical key span in this formula). Candidate selection based on data distribution, estimated occupancy, ordered runs, variable bits, comparator class count, repeated query frequency and memory. Sampling proposes only; verify any exact condition before excluding a region. Account for analysis and fallback. For two indexes A/B with build costs C_A,C_B and per-query latencies t_A,t_B, break-even Q=(C_B−C_A)/(t_A−t_B) when denominator nonzero and positive Q in scope. E.g. archived random 10M SS-03U build 266.669 ms vs flat hash 611.815 ms; 100K lookups 10.0703 vs 6.14892 ms gives ~8.8M queries. Not a new measurement, assumes no rebuilds or updates and fixed rates. This layer is partially realized in local sort/dense-route switches; a general unified planner is not implemented. It also cross-references A*, Introsort and Bucket sort exactly as in the original mapping.

### SS-10 — पूर्णसंयुक्तचक्र (shared integration)

Compose compatible exact representations: use one ordered directory for equality, ranges and sorted traversal where valid. Separate unsorted one-off from index-backed search; stable comparator-only sort from integer-key specialization; graph and string semantics from array lookup. Preserve input mutation rules, first/last/all positions, equality, hash collisions, nulls, comparator ordering, stability, object identity and output cardinality. A fallback must be exact and included in time/space bound. No general SS-10 production engine or database implementation is claimed.

## Original algorithm coverage (cross-reference)

The original baseline complexity tables are now embedded within each applicable cycle dossier; shared rows intentionally repeat. SS-09 remains in the original route. These are historical supplied bounds with implementation-dependent qualifications in the individual dossiers and the original mapping source; e.g. BFS/DFS full traversal versus early exit, tree root-hit best cases, hash load/distribution, Boyer–Moore variant, external I/O. Auxiliary space excludes input unless specified; output, index, temporary build memory and peak RSS/heap should be measured separately.

| Modern algorithm | Original route | Detailed dossiers |
|---|---|---|
| Linear search | SS-03 exclusion | [SS-03](SS-03.md) |
| Binary search | SS-01 + SS-02 | [SS-01](SS-01.md), [SS-02](SS-02.md) |
| Hash table lookup | SS-02 + SS-03 | [SS-02](SS-02.md), [SS-03](SS-03.md) |
| BFS | SS-05 | [SS-05](SS-05.md) |
| DFS | SS-05 | [SS-05](SS-05.md) |
| Dijkstra | SS-05 | [SS-05](SS-05.md) |
| A* | SS-05 + SS-09 | [SS-05](SS-05.md) |
| Balanced BST search | SS-02 + SS-08 | [SS-02](SS-02.md), [SS-08](SS-08.md) |
| Unbalanced BST search | SS-08 | [SS-08](SS-08.md) |
| Trie search | SS-06 + SS-08 | [SS-06](SS-06.md), [SS-08](SS-08.md) |
| KMP string search | SS-06 | [SS-06](SS-06.md) |
| Boyer–Moore | SS-06 | [SS-06](SS-06.md) |
| Rabin–Karp | SS-03 + SS-06 | [SS-03](SS-03.md), [SS-06](SS-06.md) |
| Quicksort | SS-07 | [SS-07](SS-07.md) |
| Merge sort | SS-07 | [SS-07](SS-07.md) |
| Heapsort | SS-07 | [SS-07](SS-07.md) |
| Timsort | SS-07 | [SS-07](SS-07.md) |
| Introsort | SS-07 + SS-09 | [SS-07](SS-07.md) |
| Insertion sort | SS-07 | [SS-07](SS-07.md) |
| Counting sort | SS-07 + SS-08 | [SS-07](SS-07.md), [SS-08](SS-08.md) |
| Radix sort | SS-07 | [SS-07](SS-07.md) |
| Bucket sort | SS-07 + SS-09 | [SS-07](SS-07.md) |
| External merge sort | SS-07 + SS-08 | [SS-07](SS-07.md), [SS-08](SS-08.md) |


## Java implementation crosswalk

The original broad SS cycles are **not** the same numbering as Java SS-JS/SS-JT. The following preserves the frozen implementation sequence and indicates the main broad families; mappings are cross-references, not renaming.

| Java cycle | Mathematical combination | Primary family references | Status |
|---|---|---|---|
| SS-JS-01 | दृष्टि + वेध | SS-03 direct scan | Implemented; scalar default, optional vector |
| SS-JS-02 | अभेद + सम्बन्ध | SS-02/03 invariant search | Planned |
| SS-JS-03 | बहुचक्र + आवर्त | SS-03/08 partition | Planned in Java; C++ SS-03U prior |
| SS-JS-04 | प्रतिचक्र + संक्षेप | SS-02/03 | Planned |
| SS-JS-05 | लय + सममिति | SS-02/06 | Planned |
| SS-JS-06 | गति + श्रेष्ठपथ | SS-09 | Planned |
| SS-JS-07 | पूर्णसंयुक्तचक्र | SS-10 | Planned |
| SS-JT-01 | अभेद + दृष्टि | SS-07 | Implemented |
| SS-JT-02 | आवर्त + वेध | SS-07/08 | Dedicated cycle pending; supporting mechanisms exist |
| SS-JT-03 | सम्बन्ध + परिवर्तन | SS-07 | Dedicated cycle pending |
| SS-JT-04 | लय + सममिति | SS-07 | Dedicated cycle pending |
| SS-JT-05 | प्रतिचक्र + संक्षेप | SS-07 | Dedicated cycle pending |
| SS-JT-06 | गति + श्रेष्ठपथ | SS-09 | Planned |
| SS-JT-07 | पूर्णसंयुक्तचक्र | SS-10 | Planned |
| SS-JT-02O | वस्तुचक्र, bounded stable object sorting | SS-07 | Implemented optional CompactObjectSort |
| SS-JT-03O | सममिति + अभेद + प्रतिचक्र + संक्षेप | SS-07 | Implemented RegionalObjectSort; 14/14 historical final measured groups won |
| SS-JT-04O | Further object optimization | SS-07 | Proposed |

## Acceptance gates (mandatory)

Use actual Java APIs and independent optimized modern implementations as comparisons. Same array values, exact matching semantics, stable identity contract, comparator/extractor cost, signedness, distribution, query cardinality and thread count. Warm and cold costs separate; do not compare indexed warm lookup to unprepared scan without build accounting. JMH multiple forks and full-size warmup; current archived runs ad hoc, executed on Java 21 with Java 17 classfile compatibility. Test multiple seeds, sizes 1K/100K/1M/10M then larger within memory; present/missing inside range, duplicates, random, clustered, skewed, adversarial, ordered/reverse and sparse disorder. Record per-query latency, throughput, build/update time, comparisons, moves, thread allocations, peak live heap/RSS, GC and worst-case complexity. A profile is not a speed winner if it merely matches Java; if it wins time but loses memory, record trade-off. Preserve failures and fallback routes. Lower bounds: exact unindexed arbitrary unsorted search Ω(n) worst; unrestricted comparison sort Ω(n log n) comparisons worst; explicit k output Ω(k). These limits apply to new designs as well as references.

## Sanskrit source register

Each individual dossier now includes the relevant recovered full Devanagari verse/group/sūtra, English translation, terminology, formula, witness-local locator and derived application. The electronic source anthology was reopened using text retrieval, but its raw file could not be materialized; the cited passages are transcribed in the eight dossiers rather than copying the complete 194-locus anthology. Some passages appear in multiple families on purpose. No historical chakra-chart verse is asserted without recovered text.

| Cycle | Recovered passage/group records |
|---|---:|
| [SS-01](SS-01.md) | 5 |
| [SS-02](SS-02.md) | 4 |
| [SS-03](SS-03.md) | 7 |
| [SS-04](SS-04.md) | 22 |
| [SS-05](SS-05.md) | 4 |
| [SS-06](SS-06.md) | 7 |
| [SS-07](SS-07.md) | 9 |
| [SS-08](SS-08.md) | 6 |

**Distinct source records across the eight files:** 41. A record may contain multiple verses or a verse plus a half-verse. These are all relevant passages recovered for the mappings in this documentation cycle, not all verses of the original treatises or a complete manuscript collation.

## Evidence and provenance

Original mappings: [ORIGINAL_MAPPINGS.md](evidence/ORIGINAL_MAPPINGS.md). Reopened C++ SS-01/02 and SS-03U/07U source/dossiers/CSV, plus Java core and JT-02O/03O dossiers, benchmarks and validations. The source-backed details are identified as historical implementation; new proposed algorithm details, examples and qualifications are editorial mathematical elaborations. Earlier Sanskrit formula references are now supplemented with recovered original text and English translations in the standalone dossiers; the exact historical chart passages remain an open source-evidence gap. No fresh manuscript or complete SC32 source collation was performed. See each dossier for specific links. Older package names preserved; no repository, source-code or publication changes. Evidence copies preserve original bytes; manifest includes SHA-256.
