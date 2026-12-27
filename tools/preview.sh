#!/bin/bash
# Draw creatures offline in seconds. usage: preview.sh OUTDIR [size] [yaw] ids...|all      ("id+" = attacking state)
# Compiles wip/ + src against the Gradle class path (cached in build/preview/cp.txt), never touches the mod's own build output.
cd "$(dirname "$0")/.."; P=build/preview; mkdir -p $P/classes "$1"
J=$(ls -d ~/.gradle/jdks/*17*/ 2>/dev/null | head -1)bin; [ -x "$J/javac" ] || J=$(dirname "$(command -v javac)")
if [ ! -s $P/cp.txt ]; then
  echo 'allprojects { afterEvaluate { tasks.register("printCp") { doLast { println "CP=" + sourceSets.main.compileClasspath.asPath } } } }' > $P/cp.gradle
  ./gradlew -q -I $P/cp.gradle printCp | sed -n 's/^CP=//p' > $P/cp.txt
fi
cp wip/*.java src/main/java/com/poppy/mod/creature/
"$J/javac" -nowarn -proc:none -d $P/classes -cp "$(cat $P/cp.txt)" $(find src/main/java -name '*.java') tools/preview/Preview.java 2>&1 | grep -A2 "error:" | head -40
"$J/java" $PREVIEW_OPTS -cp "$P/classes:src/main/resources:$(cat $P/cp.txt)" com.poppy.mod.client.Preview "$1" "${2:-480}" "${3:-25}" "${@:4}" 2>&1 | grep -v "Picked up\|SLF4J\|WARN\|DEBUG"
