#!/usr/bin/env bash
set -Eeuo pipefail
cd "$(dirname "$0")/.."
export GRADLE_USER_HOME=${OSS_GRADLE_HOME:-$HOME/.cache/signcore-oss-gradle}
export ANDROID_HOME=${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}
[[ -f "$ANDROID_HOME/platforms/android-35/android.jar" ]]
bash scripts/test-core.sh
node tests/demo-test.js
python3 scripts/studio-audit.py prepare
studio_tmp=$(mktemp -d)
trap 'rm -rf "$studio_tmp"' EXIT
cat > "$studio_tmp/check.gradle" <<'EOF'
gradle.projectsEvaluated {
 def app=gradle.rootProject.project(':app')
 app.tasks.register('studioInventory'){
  doLast {
   def ids=app.configurations.debugRuntimeClasspath.incoming.resolutionResult.allComponents.collect{it.id}
   def modules=ids.findAll{it instanceof org.gradle.api.artifacts.component.ModuleComponentIdentifier}
   app.rootProject.file('studio-deps').text=modules.collect{it.displayName}.sort().join('\n')
  }
 }
}
EOF
sed '/^"\$exe" --no-daemon/,$d' scripts/build-android.sh > scripts/.studio-gradle
grep -q '^exe=' scripts/.studio-gradle
source scripts/.studio-gradle
rm scripts/.studio-gradle
"$exe" --no-daemon -I "$studio_tmp/check.gradle" :app:studioInventory
python3 scripts/studio-audit.py dependencies
"$exe" --no-daemon :app:assembleDebug :app:lintDebug :app:testDebugUnitTest
apk=app/build/outputs/apk/debug/app-debug.apk
tools=$(find "$ANDROID_HOME/build-tools" -name apksigner | sort -V | tail -1)
"$tools" verify --verbose "$apk"
python3 scripts/studio-audit.py apk "$apk" "$(dirname "$tools")/aapt"
