#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/jvm
javac -d build/jvm app/src/main/java/id/dot/pulse/Reading.java tests/ReadingTest.java app/src/main/java/id/dot/pulse/AdbData.java tests/AdbDataTest.java tests/AdbProtocolTest.java app/src/main/java/id/dot/pulse/SamplingPolicy.java tests/SamplingPolicyTest.java
java -cp build/jvm id.dot.pulse.ReadingTest
java -cp build/jvm id.dot.pulse.AdbDataTest
java -cp build/jvm id.dot.pulse.AdbProtocolTest
java -cp build/jvm id.dot.pulse.SamplingPolicyTest
