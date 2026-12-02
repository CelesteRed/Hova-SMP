#!/usr/bin/env bash
# Builds hova-taskbar-fix-<version>.jar and copies it into pack/mods (replacing older copies).
# Runs from WSL with the Windows JDK 21 and the libraries the Modrinth App already downloaded.
# Then run: python3 tools/pack_tool.py refresh
set -euo pipefail
VERSION=1.0.2
HERE="$(cd "$(dirname "$0")" && pwd)"
JDK="/mnt/c/Program Files/Eclipse Adoptium/jdk-21.0.10.7-hotspot/bin"
L=/mnt/c/Users/celes/AppData/Roaming/ModrinthApp/meta/libraries
CP=""
for j in net/neoforged/neoforge/21.1.267/neoforge-21.1.267-universal.jar \
         net/neoforged/bus/8.0.5/bus-8.0.5.jar \
         net/neoforged/fancymodloader/loader/4.0.45/loader-4.0.45.jar \
         org/lwjgl/lwjgl-glfw/3.3.3/lwjgl-glfw-3.3.3.jar \
         org/lwjgl/lwjgl/3.3.3/lwjgl-3.3.3.jar \
         org/slf4j/slf4j-api/2.0.16/slf4j-api-2.0.16.jar \
         net/neoforged/mergetool/2.0.0/mergetool-2.0.0-api.jar \
         net/neoforged/neoforge/21.1.267/neoforge-21.1.267-client.jar \
         net/minecraft/client/1.21.1-20240808.144430/client-1.21.1-20240808.144430-srg.jar; do
  CP="$CP;$(wslpath -w "$L/$j")"
done
B="$HERE/build"; rm -rf "$B"; mkdir -p "$B/classes"
"$JDK/javac.exe" --release 21 -encoding UTF-8 -cp "${CP#;}" -d "$(wslpath -w "$B/classes")" \
  "$(wslpath -w "$HERE/src/main/java/com/celestered/hovataskbarfix/TaskbarFix.java")"
cp -r "$HERE/src/main/resources/." "$B/classes/"
OUT="$B/hova-taskbar-fix-$VERSION.jar"
"$JDK/jar.exe" --create --file "$(wslpath -w "$OUT")" -C "$(wslpath -w "$B/classes")" .
rm -f "$HERE/../pack/mods/"hova-taskbar-fix-*.jar
cp "$OUT" "$HERE/../pack/mods/"
echo "Built $OUT and copied it to pack/mods. Run 'python3 tools/pack_tool.py refresh' next."
