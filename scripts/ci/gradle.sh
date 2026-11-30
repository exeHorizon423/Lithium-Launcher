#!/usr/bin/env bash
# Runs gradle and turns compiler errors into annotations.
set -o pipefail
gradle "$@" --no-daemon 2>&1 | tee gradle.log
status=$?
if [ $status -ne 0 ]; then
  grep -E 'error:|^e: |AAPT|What went wrong' -A3 gradle.log | head -60 \
    | python3 -c 'import sys; print("::error title=Build failed::" + sys.stdin.read().replace("%","%25").replace("\r","").replace("\n","%0A"))'
fi
exit $status
