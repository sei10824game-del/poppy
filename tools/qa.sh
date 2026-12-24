#!/bin/bash
# Visual regression: photograph every creature (groups of 6, one client launch) into tools/qa/new/, then diff against tools/qa/baseline/.
#   tools/qa.sh            -> shoot + compare (prints per-image change %)
#   tools/qa.sh baseline   -> shoot and store as the new baseline
cd "$(dirname "$0")/.."
mode=${1:-compare}; out=tools/qa/new; [ "$mode" = baseline ] && out=tools/qa/baseline
mkdir -p "$out"; rm -f "$out"/g*.png
ids=$(grep -ho 'CreatureDef.of("[a-z_]*"' src/main/java/com/poppy/mod/creature/*.java | sed 's/.*("//;s/"//' | sort -u | awk '{printf "%s%s", $0, (NR % 6 ? "," : ";")}' | sed 's/[;,]$//')
JAVA_TOOL_OPTIONS="$JAVA_TOOL_OPTIONS -Dpoppy.still=1" tools/shot.sh "${TMPDIR:-/tmp}/poppy_sheet.png" "$ids" 205 || exit 1
i=0; for f in run/screenshots/poppy_*.png; do i=$((i+1)); cp "$f" "$out/g$i.png"; done
[ "$mode" = baseline ] || python3 tools/qa_diff.py tools/qa/baseline tools/qa/new
