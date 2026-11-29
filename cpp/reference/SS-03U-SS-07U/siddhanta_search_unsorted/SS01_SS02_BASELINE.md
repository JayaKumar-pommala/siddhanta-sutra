# सिद्धान्त अन्वेषणचक्र — SS-01 / SS-02 research baseline

## Scope and evidence
New contemporary derived search research, separate from the SC prime-engine version sequence. Source inspiration: the prior SC-17 प्रतिचक्र, SC-21 गति, SC-26 बहुचक्र, SC-30 अभेद, SC-31 सममिति and SC-32 rank engine; the recovered Vedic Maths source records `CONSOLIDATED_FORMULAS.md`, `LILAVATI_STUDY.md` (त्रैराशिक 33), `IMPLEMENTATION_REGISTER.md` (कुट्टक), and documented अपवर्तन, नष्ट/उद्दिष्ट, अङ्कपाश and व्यस्तविधि. Native procedures are not historical computer algorithms. The earlier complete SC ZIP was not mounted in this session; this is a standalone prototype rather than a modification or complete new audit of that repository. No GitHub publication.

## Implemented exact contract
For a sorted nondecreasing array of unsigned 64-bit integer keys A and query x, return L(x) = number of A[i] < x. Return n if all keys are smaller. This gives the first possible matching position, including duplicate keys and absent keys. All methods use the same contract. The raw array is assumed sorted and static. No payload record compression or dynamic updates implemented.

### SS-01 — त्रैराशिक + दृष्टि + अभेद
Propose i = floor((x-A[0])*(n-1)/(A[n-1]-A[0])) after handling empty/outside/constant cases. If A[i]>=x and (i=0 or A[i-1]<x), return i. Otherwise use the exact half-range selected by A[i] to recover lower_bound. One proportional step, not unrestricted iterative interpolation. Time O(log n) worst, O(1) extra words, O(1) for a constant-step array and endpoint cases. 128-bit multiplication protects full-width key arithmetic; this bound uses the fixed-word machine model. Standard interpolation search is prior art; not a claim of a new general search complexity.

### SS-02 — प्रतिचक्र + लय + सम्बन्ध + संक्षेप
Certify nonoverlapping arithmetic blocks by adjacent differences. Store (first, last, step, global starting rank). Select the first block with last >= x. If x<=first or step=0, return start. Otherwise return start + ceil((x-first)/step). If no block, return n. Positive-step membership is equivalent to x in range and (x-first) divisible by step. Prefix rank of each block is stored in start. This proves exact lower_bound even across gaps or duplicate boundaries. If the encoding would not reduce allocated key storage, retain raw keys and use SS-01. Greedy block formation is not asserted to be optimal.

Build O(n), query O(log R+1), storage O(R) words where R is number of retained arithmetic blocks; raw fallback O(n) words, O(log n) search. One run gives O(1) query and O(1) representation. Worst case no asymptotic advantage over binary. Storage figures are replacement key representation, not extra index or total process memory; build includes original input and temporary vector capacity. No complete memory advantage is claimed if application must retain the original keys for other reasons.

## Benchmark
C++17 -O3, fixed RNG seed 32191, one million sorted keys per distribution, 100,000 scalar queries (half sampled existing keys and half numeric targets). Seven alternating rounds; median per-method batch time, no build or validation inside query time. Standard `std::lower_bound` and an independently coded bounded interpolation reference (eight steps then binary) compared with same exact lower-bound contract. The latter is not an optimized third-party library. Build timing is one measured construction. CSV records measured vector capacities times element size; object metadata, allocator overhead, payloads, peak build memory and RSS excluded. Four distributions: constant-step, piecewise-step, random gaps, repeated equal keys. All benchmark answers checked against standard lower_bound; 556,230 additional correctness comparisons of two SC routes, including duplicate and unsigned boundary cases. No actual PGM, Elias-Fano, Eytzinger, trie, hash, graph or sorting performance measurements in this release.

## Design roadmap (not implemented)
- SS-03 वेध / कुट्टक: congruence/range exclusion. Combine consistent residue constraints using gcd feasibility and an lcm period, then select admissible positions. Exact for structured inputs, not general unsorted search. Compare posting lists, bitmap indexes, B-trees and hash lookup with identical contracts.
- SS-04 नष्ट / उद्दिष्ट / अङ्कपाश: rank/unrank arrangements by counting branches; random access to structured combinatorial spaces, not arbitrary array search.
- SS-05 दिशा / प्रतिचक्र: bidirectional graph search with exact distance termination; compare BFS, Dijkstra and A* and modern bidirectional variants. General worst-case bounds remain.
- SS-06 लय / वेध: periodic string exclusion and exact verification, guaranteed linear fallback; compare KMP, Boyer-Moore, Rabin-Karp and Two-Way. No general sublinear worst-case text scan claim.
- SS-07 समन्वय / संक्षेप: adaptive natural-run merge and integer-coordinate sorting; compare std::sort, Timsort/Powersort, radix and stable merge, heapsort, external merge. Comparison sorting lower bound remains Ω(n log n) worst-case. Expanded output takes Ω(n). Measure build, sorting, update and query costs separately.

Modern reference reading: https://doi.org/10.1145/359545.359557 ; https://pgm.di.unipi.it/ ; https://arxiv.org/abs/1509.05053 ; https://iris.unive.it/handle/10278/5023383 . These are reference methods, not dependencies of the prototype.

## Reproduction
```
g++ -O3 -std=c++17 -Wall -Wextra search.cpp -o search
./search > benchmark.csv 2> validation.log
```
