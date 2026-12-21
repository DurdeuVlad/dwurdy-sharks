#!/usr/bin/env bash
# Boots a real (production, SRG-named) Minecraft Forge 1.20.1 dedicated server with the
# release jar from build/libs and a GeckoLib release jar, then exercises the mod over RCON:
# every mod mob is summoned into water and left to tick, effects are applied, and the log is
# scanned for errors. This is the closest-to-player check CI can run: the dev GameTest server
# uses Mojang names and NeoForged's Forge fork, this uses the official Forge installer.
#
# Usage: tools/ci-production-boot.sh <forge-version> <geckolib-version> [workdir]
#   e.g. tools/ci-production-boot.sh 47.4.32 4.8.6
set -euo pipefail

FORGE_VERSION="${1:?forge version, e.g. 47.4.32}"
GECKOLIB_VERSION="${2:?geckolib version, e.g. 4.8.6}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
WORK="${3:-$ROOT/build/production-boot/forge-$FORGE_VERSION-geckolib-$GECKOLIB_VERSION}"
MC=1.20.1
RCON="python3 $ROOT/tools/rcon.py"

MOD_JAR="$(ls "$ROOT"/build/libs/dwurdysharks-*.jar | grep -v -- '-sources' | head -n 1)"
[ -f "$MOD_JAR" ] || { echo "No mod jar in build/libs; run ./gradlew build first." >&2; exit 1; }

rm -rf "$WORK" && mkdir -p "$WORK/mods"
cd "$WORK"

echo "::group::Install Forge $MC-$FORGE_VERSION server"
curl -fsSL --retry 4 -o installer.jar \
  "https://maven.minecraftforge.net/net/minecraftforge/forge/$MC-$FORGE_VERSION/forge-$MC-$FORGE_VERSION-installer.jar"
java -jar installer.jar --installServer > installer.out 2>&1 || { tail -n 40 installer.out; exit 1; }
echo "::endgroup::"

curl -fsSL --retry 4 -o "mods/geckolib-forge-$MC-$GECKOLIB_VERSION.jar" \
  "https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/software/bernie/geckolib/geckolib-forge-$MC/$GECKOLIB_VERSION/geckolib-forge-$MC-$GECKOLIB_VERSION.jar"
cp "$MOD_JAR" mods/
ls -l mods

echo "eula=true" > eula.txt
cat > server.properties <<'EOF'
online-mode=false
enable-rcon=true
rcon.password=dwurdytest
rcon.port=25575
level-seed=12345
spawn-protection=0
view-distance=6
simulation-distance=6
difficulty=normal
max-tick-time=-1
EOF
echo "-Xmx2G" > user_jvm_args.txt

./run.sh nogui > console.out 2>&1 &
SERVER_PID=$!
# run.sh starts java as a child, so stop the child too or a failed run keeps the ports busy.
cleanup() { pkill -P "$SERVER_PID" 2>/dev/null || true; kill "$SERVER_PID" 2>/dev/null || true; }
trap cleanup EXIT

for _ in $(seq 1 120); do
  if grep -q 'Done (' logs/latest.log 2>/dev/null; then break; fi
  if ! kill -0 "$SERVER_PID" 2>/dev/null; then echo "Server exited during startup" >&2; tail -n 80 console.out; exit 1; fi
  sleep 5
done
grep -q 'Done (' logs/latest.log || { echo "Server did not finish starting in 10 minutes" >&2; tail -n 80 logs/latest.log; exit 1; }

ENTITIES="axodile barracuda basking_shark blacktip_reef_shark blue_shark bonnethead_shark bull_shark
cookiecutter_shark greater_axodile greatwhiteshark greenland_shark krill land_shark lemon_shark mako_shark
megalodon nurse_shark pilot_fish remora thalassoger tiger_shark whale_shark whitetip_shark"

CMDS=("forceload add -48 -48 48 48" "fill -16 50 -16 24 62 16 minecraft:water")
x=-12
for e in $ENTITIES; do
  CMDS+=("summon dwurdysharks:$e $x 55 0 {PersistenceRequired:1b}")
  x=$((x + 1))
done
CMDS+=("effect give @e[type=dwurdysharks:bull_shark] dwurdysharks:frenzy 10"
       "effect give @e[type=dwurdysharks:tiger_shark] dwurdysharks:parasite 10"
       "summon dwurdysharks:bull_shark 0 70 30 {PersistenceRequired:1b}")
$RCON "${CMDS[@]}" | tee rcon-summon.out

# Every summon must have been accepted.
summoned=$(grep -ac 'Summoned new' rcon-summon.out || true)
expected=$(( $(echo $ENTITIES | wc -w) + 1 ))
if [ "$summoned" -lt "$expected" ]; then
  echo "Only $summoned of $expected summons succeeded" >&2; exit 1
fi

# Let them tick (AI, dryout for the beached one, effects, spawn caps on natural spawns).
sleep 60
$RCON "list" "stop" | tee rcon-stop.out || true
wait "$SERVER_PID" || true
trap - EXIT

# Fail on any error-level line or stack trace mentioning the mod, or any crash report.
if ls crash-reports/*.txt >/dev/null 2>&1; then
  echo "Crash report written:" >&2; cat crash-reports/*.txt >&2; exit 1
fi
if grep -nE '/(ERROR|FATAL)\]' logs/latest.log | grep -viE 'yggdrasil|authlib|minecraftservices|session|realms' ; then
  echo "Error-level log lines found (see above)" >&2; exit 1
fi
if grep -nE 'Exception|at net\.mcreator\.sharks' logs/latest.log | grep -viE 'yggdrasil|authlib|minecraftservices|UnknownHost|Tunnel|session' ; then
  echo "Exceptions found in the server log (see above)" >&2; exit 1
fi
grep -q 'Stopping server' logs/latest.log || { echo "Server did not stop cleanly" >&2; exit 1; }
echo "Production boot passed: Forge $MC-$FORGE_VERSION, GeckoLib $GECKOLIB_VERSION, $(basename "$MOD_JAR")"
