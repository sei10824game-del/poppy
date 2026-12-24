#!/bin/bash
# usage: shot.sh out.png "id,id;id,id" [yaw] [gap] [dist]   (gap/dist 0 = fit to size)
# Every ';' group (and every -Dpoppy.film frame) becomes one cell of the contact sheet; see DevShot for the other switches.
cd "$(dirname "$0")/.."
[ -d run/world ] || { echo "run ./gradlew runGameTestServer once first (creates run/world)"; exit 1; }
mkdir -p run/saves; rm -rf run/saves/shot && cp -r run/world run/saves/shot
rm -f run/screenshots/poppy_*.png
export JAVA_TOOL_OPTIONS="$JAVA_TOOL_OPTIONS -Dpoppy.shot=$2 -Dpoppy.yaw=${3:-180} -Dpoppy.gap=${4:-0} -Dpoppy.dist=${5:-0}"
timeout 560 xvfb-run -a -s "-screen 0 1280x720x24" ./gradlew -q runClient --args="--quickPlaySingleplayer shot --width 1280 --height 720" > /tmp/poppy_client.log 2>&1
python3 - "$1" "${COLS:-3}" <<'PY'
import glob, sys
from PIL import Image
f = [Image.open(p).convert("RGB") for p in sorted(glob.glob("run/screenshots/poppy_*.png"))]
if not f: sys.exit("no screenshots, see /tmp/poppy_client.log")
if len(f) == 1: f[0].save(sys.argv[1]); sys.exit()
c = min(int(sys.argv[2]), len(f)); w, h = f[0].width // 2, f[0].height // 2
s = Image.new("RGB", (w * c, h * ((len(f) + c - 1) // c)))
for i, im in enumerate(f): s.paste(im.resize((w, h), Image.LANCZOS), (i % c * w, i // c * h))
s.save(sys.argv[1])
PY
