#!/usr/bin/env bash
# Opens worlds saved by the 1.21.1 and 1.20.1 versions of the mod and by Ben's Sharks (tools/fixtures)
# on the server prepared by tools/ci-production-boot.sh, and checks that items, mobs and game rules
# are intact.
#
# Usage: tools/ci-world-upgrade.sh <server dir from ci-production-boot.sh>
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "${1:?server dir}"
. "$ROOT/tools/server-lib.sh"

CHEST="execute if items block 1 -53 1"
PLUSH="execute if items block 3 -53 1"
MOB="execute if entity @e"
CHECKS=(
  "$CHEST container.0 dwurdysharks:shark_tooth[count=37]"
  "$CHEST container.1 dwurdysharks:bonnethead_shark_bucket[custom_name=\"Shovel\",custom_data~{SharkData:{Health:2.0f}}]"
  "$CHEST container.2 dwurdysharks:cookiecutter_shark_bucket[custom_data~{health:3.0d}]"
  "$CHEST container.3 dwurdysharks:jagged_helmet[damage=17,custom_name=\"Finhead\",enchantments~[{enchantments:\"minecraft:respiration\",levels:3}]]"
  "$CHEST container.4 dwurdysharks:jagged_chestplate[trim~{material:\"minecraft:gold\"}]"
  "$CHEST container.5 dwurdysharks:shark_tooth_club[damage=5,enchantments~[{enchantments:\"dwurdysharks:serrated\"}]]"
  "$CHEST container.6 dwurdysharks:maelstrom_bow[damage=9]"
  "$CHEST container.7 dwurdysharks:spetum"
  "$CHEST container.8 dwurdysharks:shark_plush_block[count=3]"
  "$CHEST container.9 enchanted_book[stored_enchantments~[{enchantments:\"dwurdysharks:serrated\"}]]"
  "$CHEST container.10 potion[potion_contents~\"dwurdysharks:frenzy_potion\"]"
  "$CHEST container.11 dwurdysharks:nurse_shark_spawn_egg[count=2]"
  "$CHEST container.12 dwurdysharks:soup_sharkfin"
  "$CHEST container.13 dwurdysharks:krill_bucket"
  "execute if block 3 -53 1 dwurdysharks:shark_plush_block[facing=east]"
  "$PLUSH container.0 diamond_sword[custom_name=\"Hidden\",enchantments~[{enchantments:\"minecraft:sharpness\",levels:4}]]"
  "$PLUSH container.1 dwurdysharks:shark_tooth[count=12]"
  "execute if block 5 -53 1 dwurdysharks:land_mine"
  "$MOB[type=dwurdysharks:nurse_shark,name=Sharky,nbt={Owner:[I;1,2,3,4],Health:7.0f}]"
  "$MOB[type=dwurdysharks:tiger_shark,name=Stripes,nbt={Health:50.0f,attributes:[{id:\"minecraft:max_health\",base:55.0d}]}]"
  "$MOB[type=dwurdysharks:land_shark,name=Walker,nbt={Owner:[I;1,2,3,4]}]"
  "$MOB[type=dwurdysharks:thalassoger,name=Captain,nbt={equipment:{mainhand:{id:\"dwurdysharks:maelstrom\"},head:{id:\"dwurdysharks:jagged_helmet\"}}}]"
  "$MOB[type=dwurdysharks:bull_shark,name=Buller]"
  "$MOB[type=zombie,name=Zed,nbt={equipment:{mainhand:{id:\"dwurdysharks:shark_tooth_club\"},chest:{id:\"dwurdysharks:jagged_chestplate\"}}}]"
  "$MOB[type=item,nbt={Item:{id:\"dwurdysharks:megalodon_tooth\",count:4}}]"
)
OUR_RULES=(aggressive_sharks=true large_shark_local_cap=10 ambient_fish_local_cap=20 spawn_cap_radius=50
  enforce_cap_for_manual_spawns=false large_shark_global_cap=100 ambient_fish_global_cap=200)
# Ben's Sharks 1.3.0 calls the great white differently, has the one game rule, and has a goblin shark
# that we do not: only that shark may be missing.
BENS_CHECKS=(
  "$MOB[type=dwurdysharks:greatwhiteshark,name=Bruce,nbt={Health:9.0f}]"
  "$CHEST container.14 dwurdysharks:greatwhiteshark_spawn_egg[count=2]"
)
failed=0

check_world() {
  local out rule query=() i
  out="$(rcon "${checks[@]}" | grep -v '^$')"
  for i in "${checks[@]}"; do
    # The answer to a command stands on the line after its echo.
    if ! grep -FxA1 "> $i" <<< "$out" | grep -q 'Test passed'; then
      echo "LOST ($1): $i" >&2; failed=1
    fi
  done
  for rule in "${rules[@]}"; do query+=("gamerule dwurdysharks:${rule%=*}"); done
  out="$(rcon "${query[@]}")"
  for rule in "${rules[@]}"; do
    if ! grep -q "dwurdysharks:${rule%=*} is currently set to: ${rule#*=}\$" <<< "$out"; then
      echo "LOST ($1): game rule $rule" >&2; failed=1
    fi
  done
}

for name in world-1.21.1 world-1.20.1 bens-sharks-1.21.1 bens-sharks-1.20.1; do
  checks=("${CHECKS[@]}") rules=("${OUR_RULES[@]}") noise='game_rules'
  case "$name" in
    bens-sharks-1.21.1) rules=(aggressive_sharks=false) noise='' ;;
    bens-sharks-1.20.1) checks+=("${BENS_CHECKS[@]}") rules=(aggressive_sharks=true) ;;
  esac
  rm -rf world crash-reports
  unzip -q "$ROOT/tools/fixtures/$name.zip"
  start_server
  check_world "$name"
  stop_server
  # The game reports the old rule names once; LegacyGameRules copies their values.
  check_log $noise
  cp logs/latest.log "upgrade-$name.log"
  # A second start must not bring old values back or lose the new ones.
  start_server
  check_world "$name, second start"
  stop_server
  check_log
done
[ "$failed" -eq 0 ] || exit 1
echo "World upgrade passed: items, mobs and game rules of older worlds, Ben's Sharks included, are intact."
