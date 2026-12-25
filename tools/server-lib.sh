# Shared by the CI scripts that run a real dedicated server. Source it, do not run it.
SERVER_PID=""

# NeoForge's run.sh starts java as a child, so stop the child too or a failed run keeps the ports busy.
kill_server() {
  [ -n "$SERVER_PID" ] || return 0
  pkill -P "$SERVER_PID" 2>/dev/null || true
  kill "$SERVER_PID" 2>/dev/null || true
}
trap kill_server EXIT

# Starts the server in the current directory and waits until it is ready.
start_server() {
  rm -f logs/latest.log
  ./run.sh nogui > console.out 2>&1 &
  SERVER_PID=$!
  for _ in $(seq 1 300); do
    if grep -q 'Done (' logs/latest.log 2>/dev/null; then return 0; fi
    if ! kill -0 "$SERVER_PID" 2>/dev/null; then echo "Server exited during startup" >&2; tail -n 80 console.out >&2; exit 1; fi
    sleep 2
  done
  echo "Server did not finish starting in 10 minutes" >&2
  tail -n 80 logs/latest.log >&2
  exit 1
}

stop_server() {
  rcon stop > /dev/null || true
  wait "$SERVER_PID" || true
  SERVER_PID=""
  grep -q 'Stopping server' logs/latest.log || { echo "Server did not stop cleanly" >&2; exit 1; }
}

rcon() {
  python3 "$ROOT/tools/rcon.py" "$@" | tr -d '\0'
}

# Fails on crash reports, error lines and stack traces. Extra argument: pattern of error lines to accept.
check_log() {
  local ignore="yggdrasil|authlib|minecraftservices|No key layers in MapLike${1:+|$1}"
  if ls crash-reports/*.txt > /dev/null 2>&1; then
    echo "Crash report written:" >&2; cat crash-reports/*.txt >&2; exit 1
  fi
  if grep -nE '/(ERROR|FATAL)\]' logs/latest.log | grep -vE "$ignore"; then
    echo "Error lines in the server log (see above)" >&2; exit 1
  fi
  if grep -nE '^[a-zA-Z.]+(Exception|Error)|at .*net\.mcreator\.sharks' logs/latest.log | grep -vE "$ignore|UnknownHost"; then
    echo "Stack traces in the server log (see above)" >&2; exit 1
  fi
}
