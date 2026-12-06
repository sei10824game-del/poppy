#!/bin/bash
# Visual regression: photograph every creature in groups of 8 into tools/qa/new/, then diff against tools/qa/baseline/.
#   tools/qa.sh            -> shoot + compare (prints per-image change %)
#   tools/qa.sh baseline   -> shoot and store as the new baseline
cd "$(dirname "$0")/.."
mode=${1:-compare}; out=tools/qa/new; [ "$mode" = baseline ] && out=tools/qa/baseline
mkdir -p "$out"
ids=$(grep -ho 'CreatureDef.of("[a-z_]*"' src/main/java/com/poppy/mod/creature/Batch*.java | sed 's/.*("//;s/"//' | sort | tr '\n' ' ')
set -- $ids; i=0
while [ $# -gt 0 ]; do
  grp=""; for k in 1 2 3 4 5 6 7 8; do [ $# -gt 0 ] && grp="$grp,$1" && shift; done
  i=$((i+1)); JAVA_TOOL_OPTIONS="$JAVA_TOOL_OPTIONS -Dpoppy.still=1" tools/shot.sh "$out/g$i.png" "${grp#,}" 180 3.3 10
done
[ "$mode" = baseline ] || python3 tools/qa_diff.py tools/qa/baseline tools/qa/new
