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
  local log=/tmp/chrome-$RANDOM.log
  dom=$("$chrome" --headless=new --disable-gpu --no-sandbox \
          --enable-logging=stderr --v=0 \
          --virtual-time-budget=5000 --dump-dom "http://localhost:8765/#/$page" 2>"$log")
  for text in "$@"; do
    if ! grep -qF -- "$text" <<<"$dom"; then
      echo "Missing \"$text\" on #/$page. Page started with:"
      head -c 3000 <<<"$dom"
      echo
      echo "Math elements:"
      grep -oE 'class="math[^"]*"[^>]*>.{0,200}' <<<"$dom" | head -5 || true
      echo "Browser console:"
      grep -i 'console' "$log" | head -20 || true
      exit 1
    fi
  done
  echo "ok: #/$page"
}

check ""          "Contents" "The Machine with Input"
check "chapter-2" "Try it: the letter code" 'class="katex"' "IBM" "<marker" "For the study group"
check "chapter-3" "Charles and David" 'class="katex"' "<polyline" "what is a system" "For the study group"
check "chapter-4" "Try it: turn the switch" "Try it: all twelve states" 'class="katex"' "(a, j)" "<marker" "the coupling" "For the study group"
