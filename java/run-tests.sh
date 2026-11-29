#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
./build.sh
for test in Verification ObjectVerificationV2 ObjectVerificationV3 ProfileVerification; do
  java -Xmx768m -cp build/classes:build/test-classes org.siddhanta.sutra.verification.$test
done
