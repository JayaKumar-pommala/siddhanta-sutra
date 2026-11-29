#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
./build.sh
mkdir -p reproduced
for size in 1000 100000 1000000 10000000; do
  rounds=5; [[ $size == 10000000 ]] && rounds=3
  java -Xms768m -Xmx768m -cp build/classes:build/bench-classes org.siddhanta.sutra.benchmarks.Bench "$size" "$rounds" all > "reproduced/benchmark_$size.csv" 2> "reproduced/benchmark_$size.log"
done
