# सिद्धान्तसूत्र — Search and Sorting Algorithm Mappings

**Repository:** `siddhanta-sutra`  
**Group ID:** `org.siddhanta`  
**Base package:** `org.siddhanta.sutra`  
**Artifact ID:** `siddhanta-sutra-core`  
**Research scope:** 13 search algorithms and 10 sorting algorithms from the supplied reference list, mapped to the previously proposed Siddhānta Search (SS) research cycles and chakra combinations.

## 1. Purpose and scope

This document consolidates the original algorithm-to-chakra mappings from the search and sorting design discussion. It is a research reference, not a claim that all 23 proposed replacements have been implemented or that they universally outperform modern algorithms.

The active project scope is core Java search and sorting for `int[]`, `long[]` and arbitrary `T[]` objects, including custom comparators, key extractors, duplicates and stable object sorting. Collection adapters (`List`, `Set`, `Map`, etc.) follow core validation. Relational databases and external-memory processing remain future phases. Graph and string algorithms are retained here for completeness of the original mapping, not promoted to current implementation priorities.

**Notation:** `n` = number of elements (text length for string search); `V` = vertices; `E` = edges; `m` = pattern/key length; `k` = key range or number of digit buckets as appropriate; `d` = number of digits (search depth in the A* discussion); `σ` = alphabet size; `b` = branching factor; `M` = available external-sort memory. Space generally excludes the input itself; for indexes, it includes the index representation. The baseline complexity columns below preserve the supplied reference table; qualifications are given in Section 6.

## 2. Search algorithms — original mappings, time and space

| # | Modern algorithm | Best time | Average time | Worst time | Space | Previously proposed SS route | Optimization target |
|---:|---|---|---|---|---|---|---|
| 1 | Linear search | O(1) | O(n) | O(n) | O(1) | SS-03 exclusion | Sublinear search for structured inputs |
| 2 | Binary search | O(1) | O(log n) | O(log n) | O(1) iterative / O(log n) recursive | SS-01 + SS-02 | Constant-time structured search |
| 3 | Hash table lookup | O(1) | O(1) | O(n) | O(n) | SS-02 + SS-03 | Constant-time structured lookup with less storage |
| 4 | BFS | O(V + E) | O(V + E) | O(V + E) | O(V) | SS-05 | Smaller explored region |
| 5 | DFS | O(V + E) | O(V + E) | O(V + E) | O(V) | SS-05 | Dependency-based branch elimination |
| 6 | Dijkstra | O((V + E) log V) with binary heap | O((V + E) log V) | O((V + E) log V) | O(V + E) / O(V) | SS-05 | Reduced frontier exploration |
| 7 | A* | Depends on heuristic | Depends on heuristic | Exponential in worst case | O(b^d) generally; graph version O(V + E) | SS-05 + SS-09 | Stronger admissible constraints |
| 8 | Balanced BST search | O(log n) | O(log n) | O(log n) | O(n) | SS-02 + SS-08 | Compressed ordered indexing |
| 9 | Unbalanced BST search | O(log n) | O(log n) | O(n) | O(n) | SS-08 | Avoid degeneration |
| 10 | Trie search | O(m) | O(m) | O(m) | O(total characters × alphabet) / O(total nodes) | SS-06 + SS-08 | Shared prefix compression |
| 11 | KMP string search | O(n + m) | O(n + m) | O(n + m) | O(m) | SS-06 | Less repeated verification |
| 12 | Boyer–Moore | O(n/m) typical | Sublinear in practice | O(nm) | O(m + σ) | SS-06 | Stronger exact exclusion |
| 13 | Rabin–Karp | O(n + m) | O(n + m) | O(nm) | O(1) / O(m) | SS-03 + SS-06 | Collision-safe mathematical filtering |

### 2.1. Expanded chakra mapping

The following expands each original SS route using the original cycle definitions in Section 4; it does not introduce a new cycle numbering scheme.

| Modern algorithm | Combined chakras / mathematical procedures | Intended operation |
|---|---|---|
| Linear search | कुट्टक + वेध + आवर्त | Exclude incompatible structured regions; direct scan for arbitrary unindexed input |
| Binary search | त्रैराशिक + दृष्टि + अभेद; प्रतिचक्र + लय + सम्बन्ध + संक्षेप | Propose a position, verify boundaries, recover directly within certified progressions |
| Hash table lookup | प्रतिचक्र + लय + सम्बन्ध + संक्षेप; कुट्टक + वेध + आवर्त | Formula-compressed keys and exact compatible-region retrieval |
| BFS | दिशा + प्रतिचक्र + बहुचक्र | Forward/reverse frontier exploration where the problem allows it |
| DFS | दिशा + प्रतिचक्र + बहुचक्र | Reverse dependencies and safe branch pruning |
| Dijkstra | दिशा + प्रतिचक्र + बहुचक्र | Bidirectional weighted search with exact termination conditions |
| A* | दिशा + प्रतिचक्र + बहुचक्र; गति + श्रेष्ठपथ | Select admissible constraints and minimum-cost frontier strategy |
| Balanced BST | प्रतिचक्र + लय + सम्बन्ध + संक्षेप; सर्वतोभद्र + शतपद | Compress ordered regions and recover exact positions |
| Unbalanced BST | सर्वतोभद्र + शतपद | Hierarchical coordinate routing; investigate balanced representations |
| Trie | लय + सममिति + वेध; सर्वतोभद्र + शतपद | Reuse shared prefixes and exact hierarchical character coordinates |
| KMP | लय + सममिति + वेध | Reuse verified periodic/prefix relationships |
| Boyer–Moore | लय + सममिति + वेध | Skip only provably incompatible alignments |
| Rabin–Karp | कुट्टक + वेध + आवर्त; लय + सममिति + वेध | Mathematical filters and exact verification of candidate matches |

## 3. Sorting algorithms — original mappings, time and space

| # | Modern algorithm | Best time | Average time | Worst time | Space | Stable? | Previously proposed SS route | Optimization target |
|---:|---|---|---|---|---|---|---|---|
| 1 | Quicksort | O(n log n) | O(n log n) | O(n²) | O(log n) avg stack; O(n) worst | No | SS-07 | Exploit existing order |
| 2 | Merge sort | O(n log n) | O(n log n) | O(n log n) | O(n) | Yes | SS-07 | Reduced merging workload |
| 3 | Heapsort | O(n log n) | O(n log n) | O(n log n) | O(1) | No | SS-07 | Reduced comparisons and storage |
| 4 | Timsort | O(n) | O(n log n) | O(n log n) | O(n) | Yes | SS-07 | Additional mathematical-region compression |
| 5 | Introsort | O(n log n) | O(n log n) | O(n log n) | O(log n) | No | SS-07 + SS-09 | Adaptive mathematical selection |
| 6 | Insertion sort | O(n) | O(n²) | O(n²) | O(1) | Yes | SS-07 | Bounded local correction |
| 7 | Counting sort | O(n + k) | O(n + k) | O(n + k) | O(k) or O(n + k) | Yes if implemented carefully | SS-07 + SS-08 | Sparse coordinate counting |
| 8 | Radix sort | O(d(n + k)) | O(d(n + k)) | O(d(n + k)) | O(n + k) | Depends on variant | SS-07 | Adaptive coordinate decomposition |
| 9 | Bucket sort | O(n + k) | O(n + k) average | O(n²) | O(n + k) | Yes if sub-sort is stable | SS-07 + SS-09 | Mathematically balanced partitions |
| 10 | External merge sort | O(n log n) | O(n log n) | O(n log n) | O(M) memory / O(n) external | Yes | SS-07 + SS-08 | Compressed runs and reduced I/O |

### 3.1. Expanded chakra mapping

SS-07's original named combination is समन्वय + संक्षेप. The earlier sorting design also identifies लय (runs), आवर्त (digit decomposition), अभेद (repeated-value/invariant-coordinate compression) and श्रेष्ठपथ (selection) as supporting operations.

| Modern algorithm | Primary SS chakra mapping | Intended operation |
|---|---|---|
| Quicksort | समन्वय + संक्षेप | Detect existing ordered regions; avoid unnecessary partition work |
| Merge sort | समन्वय + संक्षेप | Merge fewer runs and skip already ordered boundaries |
| Heapsort | समन्वय + संक्षेप | Investigate fewer comparisons and reference movements without increasing space |
| Timsort | समन्वय + संक्षेप | Compress mathematical regions; improve adaptive stable run handling |
| Introsort | समन्वय + संक्षेप; गति + श्रेष्ठपथ | Select the least expensive valid sort and fallback |
| Insertion sort | समन्वय + संक्षेप | Limit local correction to small unresolved regions |
| Counting sort | समन्वय + संक्षेप; सर्वतोभद्र + शतपद | Count occupied coordinates without forcing a huge dense range |
| Radix sort | समन्वय + संक्षेप | Use आवर्त and अभेद to partition by relevant digits only |
| Bucket sort | समन्वय + संक्षेप; गति + श्रेष्ठपथ | Choose partition width and handle skewed regions |
| External merge sort | समन्वय + संक्षेप; सर्वतोभद्र + शतपद | Compressed ordered runs and hierarchical memory/disk regions (future phase) |

## 4. Original SS research cycle definitions

| Cycle | Original mathematical combination | Primary objective |
|---|---|---|
| SS-01 | त्रैराशिक + दृष्टि + अभेद | Direct proportional search |
| SS-02 | प्रतिचक्र + लय + सम्बन्ध + संक्षेप | Formula-compressed search |
| SS-03 | कुट्टक + वेध + आवर्त | Mathematical exclusion search |
| SS-04 | नष्ट + उद्दिष्ट + अङ्कपाश | Direct combinatorial rank retrieval |
| SS-05 | दिशा + प्रतिचक्र + बहुचक्र | Graph and shortest-path search |
| SS-06 | लय + सममिति + वेध | Pattern and string search |
| SS-07 | समन्वय + संक्षेप | Adaptive sorting |
| SS-08 | सर्वतोभद्र + शतपद | Multidimensional search |
| SS-09 | गति + श्रेष्ठपथ | Automatic minimum-cost selection |
| SS-10 | पूर्णसंयुक्तचक्र | Consolidated hybrid search engine |

### 4.1. Principal mathematical relationships from the original design

| Cycle | Relationship | Conditions and use |
|---|---|---|
| SS-01 | `i = floor((x − A[0]) × (n − 1) / (A[n−1] − A[0]))` | Sorted nonconstant input; a proposal, not a proof. Verify lower-bound boundaries and use exact fallback. |
| SS-02 | `A[i] = a + i×d`; `i = (x−a)/d`; lower bound `ceil((x−a)/d)` | Certified increasing arithmetic progression with positive difference, valid range and exact divisibility for membership; constant blocks separate. |
| SS-03 | `gcd(m,n) divides (b−a)`; `m t + (a−b) = n s`; `x = x0 + t×lcm(m,n)` | Compatibility and solution family for two congruences. The last `t` is a free integer parameter, not necessarily the same solution of the preceding equation. |
| SS-04 | `q = floor(r/(n−1)!)`; `r' = r mod (n−1)!` | Zero-based rank recovery for distinct-element permutations, with valid rank and repeated reduction of the remaining choices. |
| SS-05 | `min(Qf) + min(Qb) ≥ μ` | Bidirectional Dijkstra stopping rule under valid frontier, distance and best-complete-path invariants; nonnegative weights. |
| SS-06 | `P[i] = P[i+p]` | Certified pattern period `p` on its applicable indices. Periodicity alone does not establish a match. |
| SS-07 | `T(n,R) = O(n log R + n)` | Multi-run merge of `R` known ordered runs; O(R) merge state with separate output stream; output array costs O(n) if needed. |
| SS-08 | `(a,b) → (floor(a/s),floor(b/s),a mod s,b mod s)` | Lossless tiled coordinate mapping for positive tile side `s`; no search speed guarantee by mapping alone. |
| SS-09 | `Ttotal = Tbuild + Q×Tlookup + U×Tupdate + Tsort + TIO` | Estimate total execution cost under an explicit memory budget; select only a valid route. |
| SS-10 | Combine compatible exact representations and operations | Composition must preserve equality, ordering, stability and correctness contracts. |

These are derived computer-algorithm applications of the existing mathematical research, not historical claims that Sanskrit texts describe these modern algorithms.

## 5. Java implementation cross-reference and research order

The SS-01–10 mapping is the original broad algorithm design. The later Java-specific identifiers below are a separate implementation series; they do not replace the original mapping numbers.

| Java cycle | Mathematical combination | Scope |
|---|---|---|
| SS-JS-01 | दृष्टि + वेध | Unsorted direct search without preprocessing |
| SS-JS-02 | अभेद + सम्बन्ध | Invariant mathematical search relationships |
| SS-JS-03 | बहुचक्र + आवर्त | Coordinate partitioning |
| SS-JS-04 | प्रतिचक्र + संक्षेप | Minimum-space retrieval and indexing |
| SS-JS-05 | लय + सममिति | Recurring search relationships |
| SS-JS-06 | गति + श्रेष्ठपथ | Adaptive search selection |
| SS-JS-07 | पूर्णसंयुक्तचक्र | Combined search engine |
| SS-JT-01 | अभेद + दृष्टि | Invariant numerical coordinates |
| SS-JT-02 | आवर्त + वेध | Mathematical partitioning |
| SS-JT-03 | सम्बन्ध + परिवर्तन | Direct destination determination |
| SS-JT-04 | लय + सममिति | Recurring values and natural runs |
| SS-JT-05 | प्रतिचक्र + संक्षेप | Minimum-memory rearrangement |
| SS-JT-06 | गति + श्रेष्ठपथ | Adaptive sorting selection |
| SS-JT-07 | पूर्णसंयुक्तचक्र | Combined sorting engine |

### 5.1. Previously reported implementation evidence

- SS-01 / SS-02: native C++ proportional and formula-compressed sorted search prototype.
- SS-03U / SS-07U: native C++ unsorted regional index and adaptive in-place integer sorting prototypes.
- SS-JS-01 / SS-JT-01: Java core primitive and generic-object search/sort prototype, including optional vector search.
- SS-JT-02O: bounded-workspace stable object sorting, equivalence classes and sparse disorder correction.
- SS-JT-03O: regional stable object sorting; previous release benchmarks reported speed and allocation improvements over `Arrays.sort` on 14 tested groups. These results are workload-specific, not universal complexity guarantees.
- Graph/string/multidimensional cycles remain design mappings in this document; this does not imply a completed implementation of every mapped algorithm.

**Phase 1A:** core Java arrays and arbitrary objects. **Phase 1B:** collection extensions. **Phase 1C:** concurrent and parallel algorithms. **Phase 2:** relational databases. **Phase 3:** distributed processing. External sorting remains deferred until an applicable large-memory/storage phase.

### 5.2. Java comparison references

| Operation family | Relevant Java or independent comparison references |
|---|---|
| Unsorted search | Ordinary scalar loop, `ArrayList.indexOf`, `ArrayList.contains`, stream filtering; optional Vector API |
| Sorted search | `Arrays.binarySearch`, balanced tree lookup, interpolation search, PGM-index, Elias–Fano, Eytzinger layouts |
| Equality/index lookup | `HashMap`, `HashSet`, primitive maps, flat/perfect hashing, adaptive radix trees |
| Primitive sorting | `Arrays.sort(int[])`, `Arrays.sort(long[])`, `Arrays.parallelSort`, optimized radix/counting/flag sort |
| Stable arbitrary-object sorting | `Arrays.sort(T[], Comparator)`, TimSort, Powersort and stable low-memory alternatives |
| Collection-specific operations | `List.sort`, `TreeMap`, `TreeSet`, `BitSet`, optimized collections (later phase) |
| String and graph algorithms | KMP, Boyer–Moore, Rabin–Karp, Two-Way matching, BFS/DFS, Dijkstra and A* (future research) |

## 6. Complexity qualifications and acceptance gates

The baseline tables in Sections 2 and 3 are retained as supplied, rather than silently rewritten. Some entries depend on implementation or workload: BFS/DFS bounds describe full traversal; successful early termination can cost less. An unbalanced BST has O(1) root-hit best case and expected logarithmic search only under suitable tree-shape assumptions. Balanced BST search can also hit the root in O(1). String-search bounds depend on preprocessing, alphabet representation, match position and specific algorithm variant. External merge sort needs a separate I/O-complexity model. Hash lookup's expected constant cost depends on hashing and load; output-sensitive queries require at least O(number of results) work.

The optimization targets are research objectives, not unconditional guarantees:

- Arbitrary unsorted exact search without preprocessing has an Ω(n) worst-case inspection requirement. Structure or an index must be established before claiming sublinear lookup.
- Arbitrary comparison-only sorting has an Ω(n log n) worst-case comparison lower bound. Fixed-width integer keys, certified repeated classes, existing order and mathematical structure permit specialized improvements under their conditions.
- Measure index construction, lookup latency, updates, sorting time, allocated bytes, peak memory and fallback complexity separately. Preserve exact first/last/all-match semantics, duplicate handling, object identity and requested stability.
- Beat actual Java APIs on matched benchmarks, not merely textbook implementations. Keep losing profiles and unfavorable workloads in the evidence. Measure both cold setup and warmed queries, and compare like-for-like operations with identical stability and output contracts.
- No new algorithm execution or benchmark is claimed by this Markdown consolidation. The historical complexity values and mappings come from the user's supplied list and the earlier design discussion; expanded chakra columns are explicit cross-references to those original cycle definitions.

## 7. Quick reference (original summary)

- Fast lookup: hash table → O(1) average, O(n) worst.
- Sorted lookup: binary search → O(log n).
- Graph traversal: BFS/DFS → O(V + E) time, O(V) space.
- Weighted shortest path: Dijkstra → O((V + E) log V) with binary heap.
- General sorting: quicksort/introsort/timsort → O(n log n) average.
- Stable sorting: merge sort/timsort → O(n log n), O(n) extra space.
- In-place O(n log n): heapsort → O(1) extra space, not stable.
- Integer-key sorting: counting/radix → linear-like time for bounded key range/digit count.

**Research principle:** Mathematical determination over computational traversal, with exact verification and measured performance as the acceptance criteria.
