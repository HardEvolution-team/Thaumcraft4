#!/bin/sh
# Server smoke test: build, start dev server (RCON 25591), wait for Done, run RCON commands, stop.
# Usage: tools/tc4test/smoke.sh ["cmd1" "cmd2" ...]   (cmds go to _tools/rcon.py; "sleep N" allowed)
# Fresh original download test: rm -rf run/server/archaic_originals first.
cd "$(dirname "$0")/../.." || exit 1
rm -f run/server/logs/latest.log
./gradlew runServer > run/server-test.log 2>&1 &
for i in $(seq 1 200); do grep -q 'Done (' run/server/logs/latest.log 2>/dev/null && break; grep -q 'BUILD FAILED' run/server-test.log && { tail -30 run/server-test.log; exit 1; }; sleep 3; done
grep -i "thaumcraft4\|Exception" run/server/logs/latest.log | grep -v "Adding extra mod" | cut -c1-250
python ../_tools/rcon.py 25591 "$@" "stop"
wait
