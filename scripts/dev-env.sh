#!/usr/bin/env bash
# Source this file, do not execute it:
#   source scripts/dev-env.sh
#
# It configures the Android toolchain that lives on this development machine and
# creates local.properties (gitignored) when missing.

# AGP 9 requires JDK 17+. JDK 21 is installed; the default JDK 25 is too new.
export JAVA_HOME="${JAVA_HOME_OVERRIDE:-/usr/lib/jvm/java-21-openjdk-amd64}"
export PATH="$JAVA_HOME/bin:$HOME/.local/bin:$PATH"

# Keep the SDK and Gradle caches off the small repository volume.
export ANDROID_HOME="${ANDROID_HOME_OVERRIDE:-/tmp/android-sdk}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export GRADLE_USER_HOME="${GRADLE_USER_HOME_OVERRIDE:-/tmp/gradle}"

_repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

if [ ! -d "$ANDROID_HOME" ]; then
  printf 'warning: Android SDK not found at %s\n' "$ANDROID_HOME" >&2
  printf '         install it with the commands in progress.md\n' >&2
fi

if [ ! -f "$_repo_root/local.properties" ]; then
  printf 'sdk.dir=%s\n' "$ANDROID_HOME" > "$_repo_root/local.properties"
fi

printf 'JAVA_HOME=%s\nANDROID_HOME=%s\nGRADLE_USER_HOME=%s\n' \
  "$JAVA_HOME" "$ANDROID_HOME" "$GRADLE_USER_HOME"
