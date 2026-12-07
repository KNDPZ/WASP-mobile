#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
mkdir -p .test-classes
javac -d .test-classes app/src/main/java/online/playy/waspslate/ServerAddress.java app/src/main/java/online/playy/waspslate/ServerProbe.java tests/ServerAddressTest.java tests/ServerProbeTest.java
java -cp .test-classes ServerAddressTest
java --add-modules jdk.httpserver -cp .test-classes ServerProbeTest
rm -rf .test-classes

# Standalone Java version comparator has no Android SDK dependency.
work_dir=$(mktemp -d)
trap 'rm -rf "$work_dir"' EXIT
javac -d "$work_dir" app/src/main/java/online/playy/waspslate/VersionOrder.java tests/VersionOrderTest.java
java -cp "$work_dir" VersionOrderTest

# Exercise the actual offline AES-GCM record codec on the JVM. AndroidKeyStore
# hardware behavior itself still needs a real-device smoke test.
javac -d "$work_dir" app/src/main/java/online/playy/waspslate/OfflineGcmBlocks.java tests/OfflineGcmBlocksTest.java
java -cp "$work_dir" online.playy.waspslate.OfflineGcmBlocksTest
