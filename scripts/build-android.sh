#!/usr/bin/env bash
# Build only; no upload, no automatic SDK license acceptance, no model download.
set -euo pipefail
cd "$(dirname "$0")/.."
SDK=${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}
if [ -z "$SDK" ] || [ ! -f "$SDK/platforms/android-35/android.jar" ]; then
  echo 'BLOCKED: install Android SDK platform 35 and applicable build tools after accepting the SDK terms.' >&2; exit 2
fi
export ANDROID_HOME="$SDK" ANDROID_SDK_ROOT="$SDK"
export GRADLE_USER_HOME="${OSS_GRADLE_HOME:-$HOME/.cache/signcore-oss-gradle}"
version=8.9
sha=d725d707bfabd4dfdc958c624003b3c80accc03f7037b5122c4b1d0ef15cecab
base="$GRADLE_USER_HOME/verified-distributions/$sha"
exe="$base/gradle-$version/bin/gradle"
# Pin the official binary archive; never trust a newly fetched checksum alone.
if [ ! -x "$exe" ]; then
  mkdir -p "$base"
  tmp=$(mktemp -d); trap 'rm -rf "$tmp"' EXIT
  curl --proto '=https' --tlsv1.2 --fail --location --retry 2 "https://services.gradle.org/distributions/gradle-$version-bin.zip" -o "$tmp/gradle.zip"
  printf '%s  %s\n' "$sha" "$tmp/gradle.zip" | sha256sum -c -
  unzip -q "$tmp/gradle.zip" -d "$base"
fi
"$exe" --no-daemon :app:assembleDebug :app:lintDebug
