#!/usr/bin/env bash
# Compiles the agent, the injector and the demo, and packs the agent jar.
set -euo pipefail
cd "$(dirname "$0")/../agent"

rm -rf build
mkdir -p build
javac -d build src/*.java
jar --create --file build/agent.jar --manifest manifest.txt \
    -C build RegisterAgent.class -C build 'RegisterAgent$1.class'
echo "built agent/build/agent.jar"
