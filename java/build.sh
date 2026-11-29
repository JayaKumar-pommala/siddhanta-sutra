#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
rm -rf build/classes build/test-classes build/bench-classes
mkdir -p build/classes build/test-classes build/bench-classes
javac --release 17 -d build/classes $(find src/main/java -name '*.java')
jar --create --file build/siddhanta-sutra-core.jar -C build/classes .
javac --release 17 -cp build/classes -d build/test-classes $(find src/test/java -name '*.java')
if find src/bench/java -name '*.java' -print -quit | grep -q .; then javac --release 17 -cp build/classes -d build/bench-classes $(find src/bench/java -name '*.java'); fi
