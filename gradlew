#!/usr/bin/env sh
# Lightweight Gradle bootstrapper for this educational project.
# It downloads the pinned Gradle distribution once and then executes it.
set -eu

GRADLE_VERSION="8.9"
GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
GRADLE_HOME="$GRADLE_USER_HOME/manual-wrapper/gradle-$GRADLE_VERSION"

if [ ! -x "$GRADLE_HOME/bin/gradle" ]; then
    mkdir -p "$GRADLE_USER_HOME/manual-wrapper"
    ARCHIVE="$GRADLE_USER_HOME/manual-wrapper/gradle-$GRADLE_VERSION-bin.zip"
    URL="https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"
    echo "Downloading Gradle $GRADLE_VERSION..."
    if command -v curl >/dev/null 2>&1; then
        curl -fL "$URL" -o "$ARCHIVE"
    elif command -v wget >/dev/null 2>&1; then
        wget -O "$ARCHIVE" "$URL"
    else
        echo "curl or wget is required to download Gradle." >&2
        exit 1
    fi
    unzip -q -o "$ARCHIVE" -d "$GRADLE_USER_HOME/manual-wrapper"
    rm -f "$ARCHIVE"
fi

exec "$GRADLE_HOME/bin/gradle" "$@"
