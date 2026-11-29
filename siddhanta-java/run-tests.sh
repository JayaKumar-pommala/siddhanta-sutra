#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
./build.sh
java -Xmx768m -cp build/classes:build/test-classes org.siddhanta.core.Verification
