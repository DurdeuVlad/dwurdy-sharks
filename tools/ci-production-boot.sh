#!/usr/bin/env bash
# Starts a real NeoForge dedicated server with the release jar from build/libs and a GeckoLib
# release, summons every mod mob, applies effects, lets everything tick and scans the log.
#
# Usage: tools/ci-production-boot.sh <neoforge-version> <geckolib-version> [workdir]
#   e.g. tools/ci-production-boot.sh 26.1.2.130 5.5.3
set -euo pipefail

NEOFORGE="${1:?neoforge version, e.g. 26.1.2.130}"
GECKOLIB="${2:?geckolib version, e.g. 5.5.3}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
WORK="${3:-$ROOT/build/production-boot/neoforge-$NEOFORGE-geckolib-$GECKOLIB}"
MC=26.1.2

MOD_JAR="$(ls "$ROOT"/build/libs/dwurdysharks-*.jar | grep -v -- '-sources' | head -n 1)"
[ -f "$MOD_JAR" ] || { echo "No mod jar in build/libs; run ./gradlew build first." >&2; exit 1; }

rm -rf "$WORK" && mkdir -p "$WORK/mods"
cd "$WORK"
. "$ROOT/tools/server-lib.sh"

curl -fsSL --retry 4 -o installer.jar \
  "https://maven.neoforged.net/releases/net/neoforged/neoforge/$NEOFORGE/neoforge-$NEOFORGE-installer.jar"
java -jar installer.jar --installServer > installer.out 2>&1 || { tail -n 40 installer.out; exit 1; }
curl -fsSL --retry 4 -o "mods/geckolib-neoforge-$MC-$GECKOLIB.jar" \
  "https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/com/geckolib/geckolib-neoforge-$MC/$GECKOLIB/geckolib-neoforge-$MC-$GECKOLIB.jar"
cp "$MOD_JAR" mods/
ls -l mods

echo "eula=true" > eula.txt
# An empty server pauses after a minute by default, which would stop the mobs from ticking.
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
pause-when-empty-seconds=-1
EOF
echo "-Xmx2G" > user_jvm_args.txt
start_server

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
rcon "${CMDS[@]}" | tee rcon-summon.out

summoned=$(grep -c 'Summoned new' rcon-summon.out || true)
expected=$(( $(echo $ENTITIES | wc -w) + 1 ))
if [ "$summoned" -ne "$expected" ]; then
  echo "Only $summoned of $expected summons succeeded" >&2; exit 1
fi

# Let them tick: AI, drying out on land, effects, spawn limits.
sleep 45
stop_server
check_log
echo "Production boot passed: NeoForge $NEOFORGE, GeckoLib $GECKOLIB, $(basename "$MOD_JAR")"
