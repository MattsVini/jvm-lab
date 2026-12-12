#!/usr/bin/env bash
# Starts one case with a small heap so problems show up fast.
# Usage: scripts/run.sh 1
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p dumps logs

case "${1:-}" in
  1) exec java -Xms64m -Xmx128m \
        -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=dumps/ \
        -Xlog:gc:file=logs/case1-gc.log:time,uptime \
        cases/Case1Memory.java ;;
  *) echo "usage: $0 <case number>" >&2; exit 1 ;;
esac
