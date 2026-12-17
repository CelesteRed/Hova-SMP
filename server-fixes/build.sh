#!/usr/bin/env bash
# Builds hova-server-fixes-<version>.jar into server-fixes/build/ (and pack/mods, so singleplayer gets it too).
# Uses the Windows JDK 21 and libraries the Modrinth App already downloaded (incl. NeoForge 21.1.267, for the client mixins). Then: python3 tools/pack_tool.py refresh
set -euo pipefail
VERSION=1.4.0
HERE="$(cd "$(dirname "$0")" && pwd)"
JDK="/mnt/c/Program Files/Eclipse Adoptium/jdk-21.0.10.7-hotspot/bin"
L=/mnt/c/Users/celes/AppData/Roaming/ModrinthApp/meta/libraries
SABLE="${SABLE_JAR:-$HERE/libs/sable-neoforge-1.21.1-2.0.6.jar}"
[ -f "$SABLE" ] || { mkdir -p "$HERE/libs"; curl -sL -o "$SABLE" "https://cdn.modrinth.com/data/T9PomCSv/versions/fg9dTRz9/sable-neoforge-1.21.1-2.0.6.jar"; }
CP="$(wslpath -w "$SABLE")"
# Simple Discord Link + CraterLib (server-only bridge) for SdlinkCommandFilterMixin
for u in https://cdn.modrinth.com/data/Sh0YauEf/versions/gRJBLNWh/SimpleDiscordLink-Universal-3.4.5.jar \
         https://cdn.modrinth.com/data/Nn8Wasaq/versions/e962b1SA/CraterLib-Neoforge-1.21-3.1.3.jar; do
  f="$HERE/libs/${u##*/}"; [ -f "$f" ] || curl -sL -o "$f" "$u"; CP="$CP;$(wslpath -w "$f")"
done
for m in waystones-neoforge-1.21.1-21.1.47.jar balm-neoforge-1.21.1-21.0.67.jar; do
  [ -f "$HERE/libs/$m" ] || cp "/tmp/hova/server/mods/$m" "$HERE/libs/$m"
  CP="$CP;$(wslpath -w "$HERE/libs/$m")"
done
for j in net/neoforged/fancymodloader/loader/4.0.45/loader-4.0.45.jar \
         org/joml/joml/1.10.8/joml-1.10.8.jar \
         net/fabricmc/sponge-mixin/0.15.4+mixin.0.8.7/sponge-mixin-0.15.4+mixin.0.8.7.jar \
         org/ow2/asm/asm-tree/9.9/asm-tree-9.9.jar \
         org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar \
         net/neoforged/neoforge/21.1.267/neoforge-21.1.267-client.jar \
         net/neoforged/neoforge/21.1.267/neoforge-21.1.267-universal.jar \
         net/minecraft/client/1.21.1-20240808.144430/client-1.21.1-20240808.144430-srg.jar \
         net/neoforged/bus/8.0.5/bus-8.0.5.jar \
         com/mojang/brigadier/1.3.10/brigadier-1.3.10.jar \
         com/mojang/datafixerupper/8.0.16/datafixerupper-8.0.16.jar \
         com/mojang/authlib/6.0.54/authlib-6.0.54.jar \
         com/mojang/logging/1.2.7/logging-1.2.7.jar \
         com/google/guava/guava/32.1.2-jre/guava-32.1.2-jre.jar \
         it/unimi/dsi/fastutil/8.5.12/fastutil-8.5.12.jar; do
  CP="$CP;$(wslpath -w "$L/$j")"
done
B="$HERE/build"; rm -rf "$B/classes"; mkdir -p "$B/classes"
SRC=(); while IFS= read -r f; do SRC+=("$(wslpath -w "$f")"); done < <(find "$HERE/src/main/java" -name '*.java')
"$JDK/javac.exe" --release 21 -encoding UTF-8 -proc:none -cp "$CP" -d "$(wslpath -w "$B/classes")" "${SRC[@]}"
cp -r "$HERE/src/main/resources/." "$B/classes/"
# The file name stays hova-server-fixes-1.0.0.jar so unsup replaces it in place (old .mrpacks contain that name;
# a second copy under another name would be a duplicate mod id). The real version lives in mods.toml.
OUT="$B/hova-server-fixes-1.0.0.jar"; rm -f "$OUT"
"$JDK/jar.exe" --create --file "$(wslpath -w "$OUT")" -C "$(wslpath -w "$B/classes")" .
rm -f "$HERE/../pack/mods/"hova-server-fixes*.jar; cp "$OUT" "$HERE/../pack/mods/"
echo "Built $OUT and copied it to pack/mods. Run 'python3 tools/pack_tool.py refresh' next."
