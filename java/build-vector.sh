#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
./build.sh
mkdir -p build/vector-classes
javac --add-modules jdk.incubator.vector -cp build/classes:build/bench-classes -d build/vector-classes $(find src/vector/java -name '*.java')
jar --create --file build/siddhanta-sutra-vector.jar -C build/vector-classes org/siddhanta/sutra/ss03/v1/vector/VectorSearch.class
