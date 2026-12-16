#!/usr/bin/env bash
# Serves the release build, opens each page in headless Chrome, and checks
# that the app actually drew it (text, typeset math, SVG).
set -euo pipefail

cd "$(dirname "$0")/../public"
python3 -m http.server 8765 >/dev/null 2>&1 &
server=$!
trap 'kill $server' EXIT
sleep 1

chrome=$(command -v google-chrome || command -v chromium || command -v chromium-browser)

check() {
  local page=$1; shift
  local dom
  dom=$("$chrome" --headless=new --disable-gpu --no-sandbox \
          --virtual-time-budget=5000 --dump-dom "http://localhost:8765/#/$page" 2>/dev/null)
  for text in "$@"; do
    if ! grep -qF -- "$text" <<<"$dom"; then
      echo "Missing \"$text\" on #/$page. Page started with:"
      head -c 3000 <<<"$dom"
      exit 1
    fi
  done
  echo "ok: #/$page"
}

check ""          "Contents" "The Machine with Input"
check "chapter-3" "Charles and David" 'class="katex"' "<polyline"
check "chapter-4" "All twelve states" 'class="katex"' "(a, j)" "<marker"
