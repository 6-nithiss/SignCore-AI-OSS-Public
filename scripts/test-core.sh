#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
D=$(mktemp -d); trap 'rm -rf "$D"' EXIT
javac --release 17 -d "$D" practice/src/main/java/org/signcore/oss/practice/Motion.java tests/MotionTest.java
java -cp "$D" MotionTest
