#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
bash build.sh
mkdir -p evidence/SS-07/v3/reproduction
CP=build/classes:build/bench-classes
for type in 0 1 2; do
 for d in 0 1 2; do
  seed=83109; if [[ "$type" == 2 && "$d" != 0 ]]; then seed=83108; fi
  if [[ "$type" != 2 && "$d" == 2 ]]; then seed=83110; fi
  java -Xms1g -Xmx1g -cp "$CP" org.siddhanta.sutra.benchmarks.RegionalBench 1000000 5 "$type" "$d" 32768 64 "$seed" confirm > "evidence/SS-07/v3/reproduction/release-final-1m-$type-$d.csv"
 done
 java -Xms1g -Xmx1g -cp "$CP" org.siddhanta.sutra.benchmarks.RegionalBench 100000 5 "$type" 0 32768 64 83111 confirm > "evidence/SS-07/v3/reproduction/release-final-100k-$type-0.csv"
done
java -Xms1g -Xmx1g -cp "$CP" org.siddhanta.sutra.benchmarks.RegionalBench 1000000 5 2 3 32768 64 83110 confirm > evidence/SS-07/v3/reproduction/release-final-1m-2-3.csv
java -Xms1g -Xmx1g -cp "$CP" org.siddhanta.sutra.benchmarks.OpaqueComparatorBench 1000000 83112 > evidence/SS-07/v3/reproduction/release-final-opaque-1m.csv
for test in Verification ObjectVerificationV2 ObjectVerificationV3; do java -Xms1g -Xmx1g -cp build/classes:build/test-classes org.siddhanta.sutra.verification.$test; done
