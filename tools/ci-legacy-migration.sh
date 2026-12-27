#!/usr/bin/env bash
# Opens a world made with the real Ben's Sharks 1.3.0 (tools/fixtures) on the server prepared by
# tools/ci-production-boot.sh, and checks that mobs, blocks, items, enchantments and the game rule are
# intact under Dwurdy Sharks (compat/LegacyBensSharksIds.java, compat/LegacyBensSharksSaves.java).
#
# Usage: tools/ci-legacy-migration.sh <server dir from ci-production-boot.sh>
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
RCON="python3 $ROOT/tools/rcon.py"
cd "${1:?server dir}"
SERVER_PID=""
# run.sh starts java as a child, so stop the child too or a failed run keeps the ports busy.
trap '[ -n "$SERVER_PID" ] && { pkill -P "$SERVER_PID" 2>/dev/null; kill "$SERVER_PID" 2>/dev/null; } || true' EXIT

CHEST() { echo "execute if data block 1 -53 1 Items[{Slot:$1b,id:\"$2\"${3:+,$3}}]"; }
PLUSH="execute if data block 3 -53 1"
MOB="execute if entity @e"
# Ben's Sharks 1.3.0 calls the great white differently, and has a goblin shark that we do not: only that
# shark may be missing. Names inside an item (its enchantments) stay as they are, see check_serrated.
CHECKS=(
  "$(CHEST 0 dwurdysharks:shark_tooth Count:37b)"
  "$(CHEST 1 dwurdysharks:bonnethead_shark_bucket 'tag:{SharkData:{Health:2.0f}}')"
  "$(CHEST 2 dwurdysharks:cookiecutter_shark_bucket 'tag:{health:3.0d}')"
  "$(CHEST 3 dwurdysharks:jagged_helmet 'tag:{Damage:17,Enchantments:[{id:"minecraft:respiration",lvl:3s}]}')"
  "$(CHEST 4 dwurdysharks:jagged_chestplate 'tag:{Trim:{material:"minecraft:gold"}}')"
  "$(CHEST 5 dwurdysharks:shark_tooth_club 'tag:{Damage:5}')"
  "$(CHEST 6 dwurdysharks:maelstrom_bow 'tag:{Damage:9}')"
  "$(CHEST 7 dwurdysharks:spetum)"
  "$(CHEST 8 dwurdysharks:shark_plush_block Count:3b)"
  "$(CHEST 11 dwurdysharks:nurse_shark_spawn_egg Count:2b)"
  "$(CHEST 12 dwurdysharks:soup_sharkfin)"
  "$(CHEST 13 dwurdysharks:krill_bucket)"
  "$(CHEST 14 dwurdysharks:greatwhiteshark_spawn_egg Count:2b)"
  "execute if block 3 -53 1 dwurdysharks:shark_plush_block[facing=east]"
  "$PLUSH Items[{Slot:0b,id:\"minecraft:diamond_sword\",tag:{Enchantments:[{id:\"minecraft:sharpness\",lvl:4s}]}}]"
  "$PLUSH Items[{Slot:1b,id:\"dwurdysharks:shark_tooth\",Count:12b}]"
  "execute if block 5 -53 1 dwurdysharks:land_mine"
  "$MOB[type=dwurdysharks:nurse_shark,name=Sharky,nbt={Owner:[I;1,2,3,4],Health:7.0f}]"
  "$MOB[type=dwurdysharks:tiger_shark,name=Stripes,nbt={Health:50.0f}]"
  "$MOB[type=dwurdysharks:land_shark,name=Walker,nbt={Owner:[I;1,2,3,4]}]"
  "$MOB[type=dwurdysharks:thalassoger,name=Captain,nbt={HandItems:[{id:\"dwurdysharks:maelstrom\"}]}]"
  "$MOB[type=dwurdysharks:bull_shark,name=Buller]"
  "$MOB[type=dwurdysharks:greatwhiteshark,name=Bruce,nbt={Health:9.0f}]"
  "$MOB[type=zombie,name=Zed,nbt={HandItems:[{id:\"dwurdysharks:shark_tooth_club\"}]}]"
  "$MOB[type=item,nbt={Item:{id:\"dwurdysharks:megalodon_tooth\",Count:4b}}]"
)
failed=0

start_server() {
  rm -f logs/latest.log
  ./run.sh nogui > console.out 2>&1 &
  SERVER_PID=$!
  for _ in $(seq 1 600); do
    if grep -q 'Done (' logs/latest.log 2>/dev/null; then sleep 5; return 0; fi
    if ! kill -0 "$SERVER_PID" 2>/dev/null; then echo "Server exited during startup" >&2; tail -n 80 console.out; exit 1; fi
    sleep 1
  done
  echo "Server did not finish starting" >&2; exit 1
}

stop_server() {
  $RCON "save-all flush" "stop" > /dev/null || true
  wait "$SERVER_PID" || true
}

check_world() {
  local out i
  out="$($RCON "${CHECKS[@]}" "gamerule dwurdySharksAggressiveSharks" | tee -a legacy-checks.out | grep -av '^$')"
  for i in "${CHECKS[@]}"; do
    # The answer to a command stands on the line after its echo.
    if ! grep -aFxA1 "> $i" <<< "$out" | grep -q 'Test passed'; then
      echo "LOST ($1): $i" >&2; failed=1
    fi
  done
  grep -aq 'dwurdySharksAggressiveSharks is currently set to: true' <<< "$out" || { echo "LOST ($1): game rule" >&2; failed=1; }
}

# A hit with a Serrated club must wound: the weapon still carries the old name of the enchantment.
check_serrated() {
  local club='{id:"dwurdysharks:shark_tooth_club",Count:1b,tag:{Enchantments:[{id:"benssharks:serrated",lvl:1s}]}}'
  $RCON "summon minecraft:husk 8 100 8 {NoAI:1b,NoGravity:1b,Tags:[\"biter\"],HandItems:[$club,{}]}" \
    "summon minecraft:cow 9 100 8 {NoAI:1b,NoGravity:1b,Tags:[\"bitten\"]}" \
    "damage @e[tag=bitten,limit=1] 1 minecraft:mob_attack by @e[tag=biter,limit=1]" \
    "data get entity @e[tag=bitten,limit=1] ActiveEffects" | tee legacy-serrated.out
  grep -aq 'dwurdysharks:bleeding' legacy-serrated.out || { echo "LOST: Serrated does not wound" >&2; failed=1; }
}

rm -rf world crash-reports legacy-checks.out
unzip -q "$ROOT/tools/fixtures/bens-sharks-1.20.1.zip"
start_server
check_world "first start"
check_serrated
stop_server
grep -a 'Remapped .* legacy benssharks ids' logs/latest.log || { echo "No remap was logged" >&2; exit 1; }
start_server
check_world "second start"
stop_server
[ "$failed" -eq 0 ] || exit 1
echo "Legacy migration passed: the world of Ben's Sharks 1.3.0 kept its mobs, blocks, items and game rule."
