#!/usr/bin/env bash
# Temporary: print page screenshots as base64 into the log for review.
set -euo pipefail
cd "$(dirname "$0")/../public"
python3 -m http.server 8766 >/dev/null 2>&1 &
server=$!
trap 'kill $server' EXIT
sleep 1
for page in "" chapter-3 chapter-4; do
  google-chrome --headless=new --disable-gpu --no-sandbox --hide-scrollbars \
    --window-size=1400,2600 --virtual-time-budget=5000 \
    --screenshot=/tmp/shot.png "http://localhost:8766/#/$page" 2>/dev/null
  echo "BEGIN-SHOT ${page:-home}"
  base64 -w0 /tmp/shot.png; echo
  echo "END-SHOT"
done
