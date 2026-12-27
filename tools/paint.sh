#!/bin/bash
# Repaint the faces (Faces.java, tools/paint/Painter.java) into skin_atlas.png. Needs the class path cached by tools/preview.sh, and Pillow.
cd "$(dirname "$0")/.."; P=build/preview; [ -s $P/cp.txt ] || tools/preview.sh $P/tmp 64 0 huggy_wuggy >/dev/null
mkdir -p $P/classes; cp wip/*.java src/main/java/com/poppy/mod/creature/
javac -nowarn -proc:none -d $P/classes -cp "$(cat $P/cp.txt)" $(find src/main/java -name '*.java') tools/paint/Painter.java 2>&1 | grep -A2 "error:" | head -40
java -Djava.awt.headless=true -cp "$P/classes:src/main/resources:$(cat $P/cp.txt)" com.poppy.mod.client.Painter 2>&1 | grep -v "Picked up\|SLF4J\|WARN\|DEBUG"
python3 -c "
from PIL import Image
f = 'src/main/resources/assets/poppyplaytime/textures/entity/skin_atlas.png'; Image.open(f).save(f, optimize=True)"
