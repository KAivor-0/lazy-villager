#!/usr/bin/env sh
# Builds Lazy Villager for every Minecraft version in versions/ and copies the jars to dist/.
# Usage: ./build-all.sh [--test]   (--test also runs the game tests on both loaders)
set -e
cd "$(dirname "$0")"
tasks=build
[ "$1" = "--test" ] && tasks="build :fabric:runGameTest :neoforge:runGameTestServer"
mkdir -p dist
failed=""
for f in versions/*.properties; do
    mc=$(basename "$f" .properties)
    echo "=== Minecraft $mc ==="
    if ./gradlew $tasks -Pmc="$mc" --console=plain; then
        for jar in fabric/build/"$mc"/libs/*.jar neoforge/build/"$mc"/libs/*.jar; do
            case "$jar" in *-sources.jar) ;; *) cp "$jar" dist/ ;; esac
        done
    else
        failed="$failed $mc"
    fi
done
ls dist
[ -z "$failed" ] || { echo "FAILED:$failed"; exit 1; }
echo "All versions built."
