#!/bin/sh
set -eu
APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
SHA=423cb469ccc0ecc31f0e4e1c309976198ccb734cdcbb7029d4bda0f18f57e8d9
check() {
    if command -v sha256sum >/dev/null 2>&1; then sha256sum "$1" | cut -d ' ' -f1; else shasum -a 256 "$1" | cut -d ' ' -f1; fi
}
if [ ! -f "$JAR" ] || [ "$(check "$JAR")" != "$SHA" ]; then
    TMP="$JAR.download"
    trap 'rm -f "$TMP"' EXIT HUP INT TERM
    curl -fL --retry 2 -o "$TMP" https://raw.githubusercontent.com/gradle/gradle/v9.2.1/gradle/wrapper/gradle-wrapper.jar
    [ "$(check "$TMP")" = "$SHA" ] || { echo 'Gradle wrapper SHA256 mismatch' >&2; exit 1; }
    mv "$TMP" "$JAR"
fi
JAVA=java
if [ -n "${JAVA_HOME:-}" ]; then JAVA="$JAVA_HOME/bin/java"; fi
exec "$JAVA" ${JAVA_OPTS:-} ${GRADLE_OPTS:-} -Dorg.gradle.appname=gradlew -jar "$JAR" "$@"
