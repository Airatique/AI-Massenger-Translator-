#!/usr/bin/env bash
# Idempotent repository bootstrap for the AI Messenger Android app.
#
# Runs after the repository is checked out into /workspace. The system
# toolchain (JDK 21, Android SDK, Gradle 9.3.1) is provided by .cursor/Dockerfile.
set -euo pipefail

# Resolve the repository root (this script lives in <repo>/.cursor).
REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "${REPO_ROOT}"

# Point Gradle at the Android SDK. ANDROID_HOME is exported by the image; fall
# back to the well-known path so this also works if run outside the image.
echo "sdk.dir=${ANDROID_HOME:-/opt/android-sdk}" > local.properties

# The debug build type is signed with a local debug keystore (see
# app/build.gradle.kts -> signingConfigs.debugConfig). It is gitignored, so
# generate it if missing. Credentials match .github/workflows/build-debug-apk.yml.
if [ ! -f debug.keystore ]; then
  keytool -genkeypair -v \
    -keystore debug.keystore \
    -storepass android \
    -alias androiddebugkey \
    -keypass android \
    -keyalg RSA \
    -keysize 2048 \
    -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=US"
fi

# Warm the Gradle/AGP dependency cache and verify the toolchain end-to-end.
# assembleDebug is the project's primary development build and is idempotent
# (Gradle skips up-to-date work on subsequent runs).
gradle --no-daemon --stacktrace :app:assembleDebug
