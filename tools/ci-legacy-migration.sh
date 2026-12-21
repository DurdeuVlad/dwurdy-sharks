#!/usr/bin/env bash
# Proves that a world saved with Ben's Sharks ids (benssharks:*) loads with its sharks, blocks
# and items intact under Dwurdy Sharks (compat/LegacyBensSharksIds.java).
#
# 1. Starts the production server prepared by tools/ci-production-boot.sh and saves fixtures:
#    a named persistent bull shark, a shark plush block, a chest holding shark teeth, and a
#    player-less world with the mod's registry ids recorded in level.dat.
# 2. Rewrites every dwurdysharks:* id in the saved world to benssharks:*.
# 3. Starts the server again and checks that all three fixtures are back under dwurdysharks:*.
#
# Usage: tools/ci-legacy-migration.sh <server dir from ci-production-boot.sh>
set -euo pipefail

SERVER="${1:?server dir}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
RCON="python3 $ROOT/tools/rcon.py"
cd "$SERVER"
SERVER_PID=""
# run.sh starts java as a child, so stop the child too or a failed run keeps the ports busy.
trap '[ -n "$SERVER_PID" ] && { pkill -P "$SERVER_PID" 2>/dev/null; kill "$SERVER_PID" 2>/dev/null; } || true' EXIT

start_server() {
  rm -f logs/latest.log
  ./run.sh nogui > console.out 2>&1 &
  SERVER_PID=$!
  for _ in $(seq 1 120); do
    if grep -q 'Done (' logs/latest.log 2>/dev/null; then return 0; fi
    if ! kill -0 "$SERVER_PID" 2>/dev/null; then echo "Server exited during startup" >&2; tail -n 80 console.out; exit 1; fi
    sleep 5
  done
  echo "Server did not finish starting" >&2; exit 1
}

stop_server() {
  $RCON "save-all flush" "stop" > /dev/null || true
  wait "$SERVER_PID" || true
}

rm -rf world crash-reports
start_server
$RCON "forceload add 0 0" \
  "setblock 2 100 2 minecraft:water" \
  "summon dwurdysharks:bull_shark 2 100 2 {PersistenceRequired:1b,NoAI:1b,CustomName:'\"LegacyBull\"'}" \
  "setblock 4 100 4 dwurdysharks:shark_plush_block" \
  "setblock 6 100 6 minecraft:chest{Items:[{Slot:0b,id:\"dwurdysharks:shark_tooth\",Count:5b}]}" \
  "execute if entity @e[type=dwurdysharks:bull_shark,name=LegacyBull]" \
  "execute if block 4 100 4 dwurdysharks:shark_plush_block" \
  "execute if block 6 100 6 minecraft:chest{Items:[{id:\"dwurdysharks:shark_tooth\"}]}" | tee legacy-before.out
[ "$(grep -ac 'Test passed' legacy-before.out)" -eq 3 ] || { echo "Fixtures were not created" >&2; exit 1; }
stop_server

python3 "$ROOT/tools/legacy_world_rewrite.py" world
if grep -rqa 'dwurdysharks:bull_shark' world/entities world/region 2>/dev/null; then
  echo "Rewrite left dwurdysharks ids behind" >&2; exit 1
fi

start_server
sleep 5
$RCON "execute if entity @e[type=dwurdysharks:bull_shark,name=LegacyBull]" \
  "execute if block 4 100 4 dwurdysharks:shark_plush_block" \
  "execute if block 6 100 6 minecraft:chest{Items:[{id:\"dwurdysharks:shark_tooth\",Count:5b}]}" | tee legacy-after.out
stop_server

grep -a 'Remapped .* legacy benssharks ids' logs/latest.log || { echo "No remap was logged" >&2; exit 1; }
passed=$(grep -ac 'Test passed' legacy-after.out || true)
if [ "$passed" -ne 3 ]; then
  echo "Only $passed of 3 fixtures survived the benssharks -> dwurdysharks migration" >&2; exit 1
fi
echo "Legacy migration passed: shark, block and item from a benssharks world all loaded."
