# सिद्धान्त अन्वेषणचक्र — Java Core, SS-JS-01 + SS-JT-01

## Scope and release decision
Pure Java array algorithms, independent of Java Collections wrappers and relational databases. Signed `int[]`, `long[]`, arbitrary `T[]` with equality, predicates, generic and primitive key extractors, and comparators. This is a standalone Phase 1A research release, not a production guarantee. Java 17 class-file target; actual build/test/runtime OpenJDK 21.0.12.1. Optional vector module compiled and tested on JDK 21, requires `jdk.incubator.vector`; not claimed portable to every Java 17 runtime. No JNI or third-party runtime dependency. No remote repository publication. [Worker ledger](research/WORKERS.md).

## Mathematical provenance
Prior [C++ dossier](research/PRIOR_CPP_DOSSIER.md) was reopened. Use दिशा, दृष्टि, वेध, अभेद, आवर्त, सम्बन्ध, परिवर्तन, संक्षेप, लय, सममिति and प्रतिचक्र as project research labels. Place-value decomposition and reverse recovery are derived engineering applications of the previously discussed mathematical relationships, not ancient statements of computer search, SIMD, radix sort or permutation algorithms. Coordinate histograms, in-place MSD radix/flag distribution, stable LSD and natural merges are established techniques. No claim of a new asymptotic lower bound or fresh manuscript collation. Full SC32 archive was not available in this session; formula selection is restricted to the earlier documented relationships and prior C++ experiment. Modern implementations are independent references; basic language utilities (array copying, fill, comparators, JDK vector primitives) are used as tools.

## SS-JS-01 — दृष्टि + वेध: exact unsorted search
For arbitrary A, first(x) = min{i:A[i]=x}, last(x) = max{i:A[i]=x}, or -1 if the set is empty. Membership is first>=0. All returns an int[] of matching positions in encounter order; output is O(k), no repeated evaluation of a predicate. In an unchecked arbitrary array every unexamined position can hide the only match; exact absence or last possible hit needs Ω(n) accesses. Direct search is O(n) worst, O(1) extra for first/last/contains (best O(1)); all is O(n+k) time and O(k) extra including result/growing buffer. The portable `first`/`last` are scalar after the lane ablation did not consistently improve latency. `firstLanes`/`lastLanes` compare 8 int or 4 long keys as a block using exact equality, then determine the earliest/latest matching lane. For B lanes, E_j=[A_(i+j)=x], and skip iff OR_j E_j=0. Vector profile uses exact JDK comparison masks; select firstTrue/lastTrue and scalar tail. No probabilistic fingerprints, no index, no input mutation. On this runtime preferred vectors have 16 int and 8 long lanes. Actual SIMD instruction selection is a JVM decision.
Object operations use ordinary equality (including null), predicates, `Function<T,K>`, `ToIntFunction<T>` and `ToLongFunction<T>`. Extractors/predicates are evaluated once per visited element, in direction of traversal; no speculative callback execution. Generic objects have no guaranteed numeric structure, hence worst O(n). Assumes no concurrent mutation while operating and valid stable equality/comparator contracts.

## SS-JT-01 — अभेद + आवर्त + वेध + परिवर्तन + संक्षेप
For a block, V=OR_i(A_i XOR A_0). Any zero bit in V is invariant. If V=0, all keys equal. Ascending returns unchanged; descending primitive keys can be reversed. Otherwise select the highest varying byte h=floor(log2 V)/8. For signed w-bit integers, z=x XOR 2^(w-1) maps signed order to unsigned order. d_j(x)=(z>>>8j)&255. Count C_b=Σ_i[d_j(A_i)=b], prefix O_b=lo+Σ_{t<b}C_t, next-free P_b=O_b. Move each displaced key to its digit region at P_b, then increment P_b. Each step finalizes a destination; no lost/duplicated key. The source is revisited until its digit is correct. Within each resulting region recurse only on lower varying bytes. Constant higher bits do not affect relative signed order. Global-mask profile skips invariant bytes; optional local profile recomputes V within subregions. Insertion for <=32 keys is bounded local placement. Three reusable arrays per depth (counts/starts/next); no per-partition allocation.
Dense range: if U=max-min+1 is safely bounded (cap 65,536 and small compared to n), compute C_j=Σ[x=min+j] then reconstruct C_j copies of min+j. Long span overflow is rejected by the guard. Primitive sorting is in-place except scratch counters and is not stable as a record permutation. For d<=4/8 byte levels, B=256, P partition nodes, cost O(d*n+B*P+32*n), with P<=d*n/33, hence O(n) for fixed 32/64-bit words and constants. For variable-width keys do not claim general linear comparison sorting. Auxiliary O(B*d) counters (12,288 / 24,576 raw bytes) or O(U) dense counters, plus fixed-depth recursion and Java array headers. Dense counting time O(n+U). Already ordered scan O(n).

## Stable arbitrary-object sorting
### Integer keys — प्रतिचक्र + सम्बन्ध
Extract k_i exactly once per object, encode P_i=((long)k_i<<32)|i. Signed long comparison orders signed int keys, then nonnegative source indices. Sorting these packed words establishes stable order even though the primitive kernel is not stable. Apply the resulting source permutation by cycles, marking bit 31 of the source index as visited (valid array indices are nonnegative). No second object array. Dense route computes destination D_i=O_(k_i-min)+Σ_{j<i}[k_j=k_i], overwrites packed words with destination indices, then exchanges object references and destination positions until each record is at its assigned destination. This preserves every reference and relative order of equal keys. O(n) for fixed-width keys, 8n raw bytes plus counters. Already ordered still allocates the extracted key storage.
### Long keys
Extract one long per object. Stable coordinate scatter of an int position array in increasing byte significance: D_i=O_b+prefix count of earlier positions with byte b. Skip invariant bytes, use two position buffers and apply the final source permutation by cycles. O(d*n+d*256) time; raw 8n key bytes + 8n position bytes + histogram. Stable.
### Arbitrary comparator
Detect nondecreasing runs and strictly decreasing runs (reverse only strictly decreasing, so equal elements never reverse). Pairwise stable merge, copy the shorter run to a reusable Object[] of at most floor(n/2) references. Ties choose the left element on forward merge, right element on backward merge. O(n) best for ordered data, O(n log n) worst for a valid comparator, O(n) auxiliary references. This comparator-only experiment is slower than JDK TimSort on the main samples; preserve as research, not preferred replacement. Comparator may implement nested/composite keys or null ordering.

## Measured search results
Mixed queries, 24 per batch at 1M and 10M, alternating present and verified absent. Values are milliseconds per batch, medians of five rounds. The vector profile is optional, not automatically substituted into the core API.
| n | Key | Scalar | Portable lanes | JDK vector | Vector speed ratio vs scalar |
|---:|---|---:|---:|---:|---:|
| 1,000,000 | int | 3.317 | 3.152 | 0.888 | 3.74× |
| 1,000,000 | long | 3.456 | 3.213 | 1.759 | 1.96× |
| 10,000,000 | int | 36.579 | 35.531 | 22.068 | 1.66× |
| 10,000,000 | long | 50.110 | 50.190 | 47.164 | 1.06× |

At 10M long absent queries the vector profile is slightly slower than scalar; early-hit overhead can also lose. Memory bandwidth and JVM compilation dominate some large scans. All these measured primitive scan batches allocate zero bytes on the current Java thread. Portable lane benchmark at 1M/10M initial run and final search run differs slightly; use matched rows within one run. Final generic object equality at 1M is approximately tied with `Arrays.asList().indexOf`; primitive extraction remains slower than specialized direct-field loop. No claim of generic sublinear search.

## Primitive sorting — 10M keys, actual Java measurements
Milliseconds per full sort, median of three rotated rounds. Input reset and reference verification outside timing, scratch allocations and structural analysis inside.
| Type | Distribution | OpenJDK Arrays.sort | Independent adaptive LSD | SS-JT-01 |
|---|---|---:|---:|---:|
| int | random | 764.079 | 92.379 | 288.736 |
| int | duplicates | 502.187 | 77.470 | 21.414 |
| int | clustered | 779.023 | 66.801 | 166.857 |
| int | nearly_sorted | 348.277 | 103.448 | 217.370 |
| int | ascending | 2.757 | 9.131 | 15.077 |
| int | descending | 12.163 | 12.079 | 18.998 |
| int | sparse_bits | 138.929 | 107.672 | 281.262 |
| int | equal | 2.048 | 10.110 | 15.808 |
| long | random | 786.982 | 255.793 | 301.505 |
| long | duplicates | 395.100 | 153.644 | 21.118 |
| long | clustered | 625.493 | 103.216 | 177.913 |
| long | nearly_sorted | 252.603 | 192.403 | 278.514 |
| long | ascending | 2.795 | 8.320 | 11.411 |
| long | descending | 13.217 | 11.371 | 17.041 |
| long | sparse_bits | 347.594 | 245.835 | 534.230 |
| long | equal | 2.896 | 8.263 | 12.398 |

Random int scratch allocations: SS 12600 bytes; LSD 40001056 bytes. Random long scratch: SS 25128 bytes; LSD 80001056 bytes. JDK sort allocated zero bytes on these random runs: the memory advantage is over the auxiliary-array radix reference, not JDK quicksort. Allocated bytes on benchmark thread are not peak heap/RSS; input, clone, oracle and retained payload memory excluded.

## Arbitrary-object sorting — 1M records
Actual stable object-array order with identity verification after each run. One key extraction per element for numeric routes. Milliseconds per sort, five rounds.
| Key type | Distribution | JDK stable Arrays.sort | SS-JT-01 |
|---|---|---:|---:|
| object_int | random | 354.408 | 147.994 |
| object_int | duplicates | 220.192 | 83.151 |
| object_int | nearly_sorted | 22.383 | 33.076 |
| object_int | ascending | 3.515 | 3.163 |
| object_long | random | 392.470 | 169.141 |
| object_long | duplicates | 235.749 | 118.058 |
| object_long | nearly_sorted | 25.431 | 39.029 |
| object_long | ascending | 4.513 | 2.623 |
| object_comparator | random | 481.082 | 813.517 |
| object_comparator | duplicates | 362.691 | 683.923 |
| object_comparator | nearly_sorted | 108.220 | 371.032 |
| object_comparator | ascending | 73.886 | 301.219 |

Numeric object sort wins against JDK comparator sorting on tested random and duplicate-heavy samples, but uses more allocated memory. Nearly sorted numeric objects and arbitrary-comparator workloads expose remaining disadvantages. Benchmark record is only a fixture; API is generic. Additional arbitrary custom equality objects and nulls tested.

## Validation and benchmark protocol
Core final assertions: 625,684 (185,040 search, 7,806 primitive sort, 432,838 object checks); zero observed errors. Optional vector verification: 21,672 direct first/last assertions per run, two seeds. All benchmark executions completed with status 0, every output verified outside timing. Primitive arrays up to 10M elements, object arrays up to 1M. Each size has a separate JVM, fixed 768 MiB initial/max heap, warmup on smaller data, rotated method order. 5 rounds at 1K/100K/1M; 3 rounds at 10M initial primitive and scan; vector runs 5 rounds. Actual JDK 21, AMD EPYC 9V74. Thread allocation via com.sun.management.ThreadMXBean. No JMH available: ad hoc measurements susceptible to JIT, GC and machine variability; 1K timings particularly noisy. No actual Java 17 runtime, 100M/1B, parallel sorting, JMH, third-party collection benchmarks or total process peak memory measurements. No full earlier SC repository regression required for this independent branch. No performance guarantee on other JVMs or distributions. The first benchmark_1m/10m search labels SS_JS_01 refer to initial portable lanes; the original generic equality path used a predicate wrapper. Final search CSV uses direct equals and explicitly named SS_lanes. Sorting source did not change between those runs. Core final default primitive search is scalar; vector is a separate explicit class.

## API usage
```java
import org.siddhanta.core.SiddhantaSearch;
import org.siddhanta.core.SiddhantaSort;
import java.util.Comparator;

record Data<T>(int code, long timestamp, T value) {}
Data<String>[] data = /* caller-provided array */ null;
// Works with any caller-supplied type, no reflection or inheritance.
int index = SiddhantaSearch.firstByInt(data, Data::code, 42);
int[] matches = SiddhantaSearch.allBy(data, Data::value, "target");
SiddhantaSort.sortByInt(data, Data::code);
SiddhantaSort.sortByLong(data, Data::timestamp);
SiddhantaSort.sort(data, Comparator.comparingInt(Data::code));
```
The snippet illustrates API calls; supply a non-null array. For primitives: `SiddhantaSearch.first(a,x)`, `last`, `all`, `contains`; `SiddhantaSort.sort(a)`. Optional `VectorSearch.first(a,x)` / `last(a,x)` on the separate JDK module. No collection wrappers.

## Reproduction
```bash
./build.sh
./run-tests.sh
./run-benchmarks.sh
./build-vector.sh
java --add-modules jdk.incubator.vector -Xms768m -Xmx768m \
  -cp build/classes:build/bench-classes:build/vector-classes \
  org.siddhanta.core.VectorBench 10000000 5
```
On Windows use `;` instead of `:` in classpath; invoke Bash via Git Bash/WSL, or compile main sources with `javac --release 17` and create a JAR using `jar`. `build/siddhanta-core.jar` is included; optional `build/siddhanta-vector.jar` requires JDK 21 with the incubator module. The benchmark runner writes `reproduced/` instead of altering archived evidence.

## Next research
SS-JS-02: exact invariant/region summaries and optional immutable reusable index; measure build+query trade-off vs real Java hash and optimized primitive libraries. SS-JT-02: reduce repeated digit partition reads and allocation-free small-order paths; improve clustered/random vs independent LSD. SS-JT-04 later: stronger natural-run handling, stable arbitrary comparator efficiency. Do not claim subsequent cycles complete. List/Set/Map/Queue/Deque and database integration deferred.

## SS-JT-02O — compact object sorting (optional V2)

See [new mathematical dossier](research/SS_JT_02O_DOSSIER.md), [worker ledger](research/SS_JT_02O_WORKERS.md), [release benchmark](evidence/v2-release-summary.csv) and [validation](evidence/v2-validation.json). Existing V1 code remains unchanged.

## SS-JT-03O — stable regional object sorting

`RegionalObjectSort.sort`, `sortByInt`, `sortByLong` are new optional object-sort APIs. See [dossier](research/SS_JT_03O_DOSSIER.md), [worker ledger](research/SS_JT_03O_WORKERS.md), [release benchmark](evidence/v3/release-summary.csv), [validation](evidence/v3/validation.json), and `run-jt03o-release.sh`. All 14 release groups beat actual `Arrays.sort` in both median time and allocated bytes; no universal claim.
