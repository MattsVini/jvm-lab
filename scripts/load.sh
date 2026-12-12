#!/usr/bin/env bash
# Sends requests to a case, like real users would.
# Usage: scripts/load.sh <port> <path> [requests] [delay seconds]
set -euo pipefail
port=${1:?port}; path=${2:?path}; n=${3:-200}; delay=${4:-0.1}

for ((i = 1; i <= n; i++)); do
  if ! curl -s --max-time 5 "http://127.0.0.1:${port}${path}"; then
    echo "request $i failed"
  fi
  sleep "$delay"
done
