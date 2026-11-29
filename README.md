# सिद्धान्तसूत्र — SS-01 to SS-08 research dossiers

Repository: `siddhanta-sutra` · Maven group `org.siddhanta` · target Java package `org.siddhanta.sutra` · artifact `siddhanta-sutra-core`.

Siddhanta Sutra (सिद्धान्तसूत्र) is a formula-driven algorithm research framework for exact search, stable and primitive sorting, combinatorial retrieval, graph traversal, string matching and multidimensional indexing. The framework organizes 23 comparison algorithms into eight complementary research families (SS-01–SS-08), supported by cost-based selection (SS-09) and integrated execution (SS-10). Its objective is measurable improvement in execution time, memory efficiency and computational complexity under explicit correctness and workload constraints.

## Documentation structure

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

Each research dossier contains Sanskrit textual foundations, translations, formulas, derivations, worked examples, algorithm specifications, complexity analysis, reference evidence and acceptance criteria.

## Research cycle register

| Cycle | Name | Mathematical combination | Algorithm coverage | Research status |
|---|---|---|---|---|
| [SS-01](SS-01.md) | Direct proportional search | त्रैराशिक + दृष्टि + अभेद | Binary search (shared with SS-02) | C++ proportional-search reference available. Java proportional-search implementation and validation pending. |
| [SS-02](SS-02.md) | Formula-compressed search | प्रतिचक्र + लय + सम्बन्ध + संक्षेप | Binary search; hash lookup (with SS-03); balanced BST (with SS-08) | C++ arithmetic-block reference available. Java compressed ordered index and unsorted extension pending. |
| [SS-03](SS-03.md) | Mathematical exclusion search | कुट्टक + वेध + आवर्त | Linear search; hash lookup (with SS-02); Rabin–Karp (with SS-06) | C++ regional-index and Java direct-scan reference evidence available. General congruence solver and Java regional index pending. |
| [SS-04](SS-04.md) | Direct combinatorial rank retrieval | नष्ट + उद्दिष्ट + अङ्कपाश | Direct access to combinatorial search spaces | Mathematical specification; rank/unrank implementation and performance validation pending. |
| [SS-05](SS-05.md) | Graph and shortest-path search | दिशा + प्रतिचक्र + बहुचक्र | BFS; DFS; Dijkstra; A* (with SS-09) | Mathematical specification; graph implementation and benchmarks deferred. |
| [SS-06](SS-06.md) | Pattern and string search | लय + सममिति + वेध | Trie (with SS-08); KMP; Boyer–Moore; Rabin–Karp (with SS-03) | Mathematical specification; string-pattern implementation and benchmarks pending. String comparator sorting is a separate workload. |
| [SS-07](SS-07.md) | Adaptive sorting | समन्वय + संक्षेप | All ten sorting algorithms; shared routes SS-08 and SS-09 | Primitive and stable-object sorting reference evidence available (SS-07U, SS-07-V1, SS-07-V2, SS-07-V3). Java source integration is complete; performance acceptance gates remain open. |
| [SS-08](SS-08.md) | Multidimensional search and coordinate indexing | सर्वतोभद्र + शतपद | Balanced/unbalanced BST; trie; counting sort; external merge sort | Mathematical specification; dedicated multidimensional index and benchmarks pending. Regional and digit partitioning provide supporting reference evidence. |

## Scope freeze and dependencies

Phase 1A is core Java `int[]`, `long[]`, arbitrary `T[]` search/sort (no domain-specific object type). Prioritize SS-03 direct/unsorted and SS-07 primitive/stable comparator sorting; SS-01 is an ordered specialization and SS-02 investigates both unsorted indexing and certified compressed representations. Phase 1B List, Set, Map, Queue, Deque and custom collections follow core validation. Phase 1C parallel/concurrent. Phase 2 relational databases, Phase 3 distributed processing. Graph, string, combinatorial and multidimensional algorithms are specified for subsequent research. External sorting is deferred. Target package: `org.siddhanta.sutra`. Reference source artifacts retain their own package names.

**Input policy:** Random, unsorted signed keys and arbitrary objects are the primary workloads for general search and sorting. Equality and original-position queries must not require sorting the source. Ordered lower-bound and progression-compressed retrieval remain specialized contracts. Optional indexes must count construction time and persistent storage; sorted or progression-friendly examples are secondary, not representative of general random input. See [SS-02 unsorted extension](SS-02.md) and [SS-03 direct search](SS-03.md).

### Input contracts and acceptance matrix

Sorting is an output operation; sorted input is not a general search prerequisite. Use arbitrary encounter order for equality lookup, index ingestion and sorting. An ordered view is a separate optional representation, with construction and original-position mapping charged explicitly. No input sorting is permitted merely to make a general equality query applicable to SS-01 or SS-02.

| Family | Primary input | When ordered data is appropriate |
|---|---|---|
| SS-01 | Certified ordered view for proportional lower bound; arbitrary source routed elsewhere | Required for the ordered algorithm only |
| SS-02 | Arbitrary unsorted source; optional lossless compression and original-position postings | Certified ordered arithmetic blocks for specialized queries |
| SS-03 | Arbitrary random signed primitive arrays and custom objects | Optional internal heavy-bucket directory; original input stays unchanged |
| SS-04 | Unordered inventory with explicitly defined arrangement order | Canonical enumeration order, not sorting the original data |
| SS-05 | Arbitrarily ordered graph edges/adjacency | Priority queues and layers are internal structures |
| SS-06 | Arbitrary text/pattern sequences and unordered dictionary keys | Character sequence order is intrinsic; never sort text |
| SS-07 | Random unsorted primitive arrays and arbitrary objects | Ordered, reverse and sparse disorder are secondary controls |
| SS-08 | Arbitrary unordered records, keys and coordinate points | Internal ordered directory/postings, with build/storage cost |

### Reproducible illustrative fixture

Generated with Python `random.Random(20261128)` and 24 inclusive uniform integer draws from -1000 to 1000. Positions 8 and 19 are then set to the value at position 2 to exercise duplicates. This small fixture is for correctness illustration only, not a performance sample. The primary random benchmark must also include an unmodified full-width random stream.

```java
int[] A = {
    -57, -766, 503, 813, 597, -805,
    -971, 310, 503, -201, -263, 911,
    123, 769, 427, -884, -524, 524,
    -266, 503, 319, 815, 13, -612
};
```

| Query | First index | Last index | All original indices |
|---:|---:|---:|---|
| 503 | 2 | 19 | 2, 8, 19 |
| -971 | 6 | 6 | 6 |
| 911 | 11 | 11 | 11 |
| 500 | -1 | -1 | None |
| 1200 | -1 | -1 | None |

### Benchmark design for general random data

Use at least five independent fixed seeds per workload and paired identical arrays across implementations. Test 1K, 100K, 1M, 10M and 100M where resources allow. Separate full-width signed random, high-cardinality random, deliberately injected duplicates, clustered, skewed and adversarial distributions. Ordered, descending, exact progression and nearly ordered cases are secondary controls. For lookup, sample hits at early/middle/late positions, absent keys *inside* the occupied range and outside it; certify absence independently. Use matched first/last/all/membership semantics and preserve original order. Report per-query and batch latency, build/update costs, result allocation, scratch allocation, peak live memory and total lifecycle cost. For sort, verify multiset and stable identity order against actual Java APIs. No speed or space improvement is accepted from a favorable example alone.

### SS-09 — गति + श्रेष्ठपथ (shared planner)

Select a **valid** strategy according to lifecycle cost:

$$
T_{total}=T_{build}+Q T_{lookup}+U T_{update}+T_{sort}+T_{IO},\quad M_{peak}\le M_{budget}.
$$

Q = queries, U = updates (not numerical key span in this formula). Candidate selection based on data distribution, estimated occupancy, ordered runs, variable bits, comparator class count, repeated query frequency and memory. Sampling proposes only; verify any exact condition before excluding a region. Account for analysis and fallback. For two indexes A/B with build costs C_A,C_B and per-query latencies t_A,t_B, break-even Q=(C_B−C_A)/(t_A−t_B) when denominator nonzero and positive Q in scope. 

#### Worked example — Index break-even point

Reference workload: 10 million random keys.

| Measurement | SS-03U | Flat hash |
|---|---:|---:|
| Build time (ms) | 266.669 | 611.815 |
| 100,000 lookups (ms) | 10.0703 | 6.14892 |

$$
Q=\frac{611.815-266.669}{(10.0703-6.14892)/100000}\approx 8.8\times 10^6
$$

This is an illustrative projection from reference measurements, assuming no rebuilds or updates and fixed rates.

 Reference sort and dense-route switches illustrate local strategy selection. A general unified planner remains a research objective. Applicable comparison algorithms include A*, Introsort and Bucket sort.

### SS-10 — पूर्णसंयुक्तचक्र (shared integration)

Compose compatible exact representations: use one ordered directory for equality, ranges and sorted traversal where valid. Separate unsorted one-off from index-backed search; stable comparator-only sort from integer-key specialization; graph and string semantics from array lookup. Preserve input mutation rules, first/last/all positions, equality, hash collisions, nulls, comparator ordering, stability, object identity and output cardinality. A fallback must be exact and included in time/space bound. Production integration and database implementation remain outside the current acceptance scope.

## Algorithm coverage and research routes

Complexity tables appear within each applicable research dossier; overlapping mappings are intentional. Bounds are subject to implementation-dependent qualifications; e.g. BFS/DFS full traversal versus early exit, tree root-hit best cases, hash load/distribution, Boyer–Moore variant, external I/O. Auxiliary space excludes input unless specified; output, index, temporary build memory and peak RSS/heap should be measured separately.

| Modern algorithm | Research route | Detailed dossiers |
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

SS-01–SS-08 define language-independent mathematical research families. Implemented releases use `SS-<family>-V<version>` and language-native package names such as `ss07.v3`. Planned research tasks are distinguished from implemented releases. The following crosswalk specifies their mathematical scope and implementation status.

| Release or research task | Mathematical combination | Primary family references | Workstream / reference evidence |
|---|---|---|---|
| SS-03-V1 | दृष्टि + वेध | SS-03 direct scan | Integrated: scalar and optional vector scans |
| Search task 02 | अभेद + सम्बन्ध | SS-02/03 invariant search | Planned |
| Search task 03 | बहुचक्र + आवर्त | SS-03/08 partition | Java planned; C++ SS-03U reference |
| Search task 04 | प्रतिचक्र + संक्षेप | SS-02/03 | Planned |
| Search task 05 | लय + सममिति | SS-02/06 | Planned |
| Search task 06 | गति + श्रेष्ठपथ | SS-09 | Planned |
| Search task 07 | पूर्णसंयुक्तचक्र | SS-10 | Planned |
| SS-07-V1 | अभेद + दृष्टि | SS-07 | Integrated: primitive and object sorting |
| Sorting task 02 | आवर्त + वेध | SS-07/08 | Dedicated cycle pending; supporting reference mechanisms available |
| Sorting task 03 | सम्बन्ध + परिवर्तन | SS-07 | Dedicated cycle pending |
| Sorting task 04 | लय + सममिति | SS-07 | Dedicated cycle pending |
| Sorting task 05 | प्रतिचक्र + संक्षेप | SS-07 | Dedicated cycle pending |
| Sorting task 06 | गति + श्रेष्ठपथ | SS-09 | Planned |
| Sorting task 07 | पूर्णसंयुक्तचक्र | SS-10 | Planned |
| SS-07-V2 | वस्तुचक्र, bounded stable object sorting | SS-07 | Integrated: `CompactSort` |
| SS-07-V3 | सममिति + अभेद + प्रतिचक्र + संक्षेप | SS-07 | Integrated: four independent sorting profiles; historical 14/14 final measured groups won |
| SS-07-V4 (proposed) | Further object optimization | SS-07 | Proposed |

## Acceptance gates (mandatory)

Use actual Java APIs and independent optimized modern implementations as comparisons. Same array values, exact matching semantics, stable identity contract, comparator/extractor cost, signedness, distribution, query cardinality and thread count. Warm and cold costs separate; do not compare indexed warm lookup to unprepared scan without build accounting. JMH multiple forks and full-size warmup; archived reference runs ad hoc, executed on Java 21 with Java 17 classfile compatibility. Test multiple seeds, sizes 1K/100K/1M/10M then larger within memory; present/missing inside range, duplicates, random, clustered, skewed, adversarial, ordered/reverse and sparse disorder. Record per-query latency, throughput, build/update time, comparisons, moves, thread allocations, peak live heap/RSS, GC and worst-case complexity. A profile is not a speed winner if it merely matches Java; if it wins time but loses memory, record trade-off. Preserve failures and fallback routes. Lower bounds: exact unindexed arbitrary unsorted search Ω(n) worst; unrestricted comparison sort Ω(n log n) comparisons worst; explicit k output Ω(k). These limits apply to all proposed and reference algorithms.

## Sanskrit source register

Each dossier includes relevant Devanagari verse/group/sūtra records, English translations, terminology, formulas, witness-local locators and derived applications. The source anthology comprises 194 loci; the documented selections are not an exhaustive reproduction. Repeated passages support independent reading of each dossier. Historical chakra-chart attribution requires verified source text.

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

**Distinct source records across the eight files:** 41. A record may contain multiple verses or a verse plus a half-verse. The register covers the relevant available textual records, not complete treatises or a manuscript collation.

## Reference evidence and provenance

The [algorithm mapping register](evidence/ORIGINAL_MAPPINGS.md), C++ prototypes, Java core research and SS-07-V2/SS-07-V3 results provide supporting evidence. Each dossier links to its applicable sources, benchmark data and validation records. These records establish results for their documented workloads only; target-package implementation has been migrated and regression-tested; independent performance reproducibility and production acceptance are assessed separately. Sanskrit textual evidence and derived computing procedures are explicitly distinguished. Exact historical chart passages remain pending verification. Evidence files are maintained in their original form with SHA-256 integrity records in [MANIFEST.csv](MANIFEST.csv).

For the input-domain review, see [review findings and verification scope](evidence/INPUT_DOMAIN_REVIEW.md).
