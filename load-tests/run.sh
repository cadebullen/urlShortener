#!/usr/bin/env bash
# Runs the ScaleShort load tests against the local docker compose stack.
# It adds links to the local database and empties the local Redis cache, so never point it at real data.
#
# Usage: DB_PASSWORD=... MYSQL_DATABASE_NAME=... [JMETER=jmeter] [THREADS=100] [DURATION=30] load-tests/run.sh
set -euo pipefail
cd "$(dirname "$0")"

JMETER=${JMETER:-jmeter}
THREADS=${THREADS:-100}
DURATION=${DURATION:-30}
OUT=results/$THREADS-users
rm -rf "$OUT" && mkdir -p "$OUT"

# load <name> <createPercent> <links file> <recycle links> <seconds>: same as run, without a report
load() {
  "$JMETER" -n -t scaleshort.jmx -l "$OUT/$1.jtl" -j "$OUT/$1.log" \
    -Jthreads="$THREADS" -Jduration="$5" -JcreatePercent="$2" -Jlinks="$PWD/$3" -Jrecycle="$4" "${@:6}" >/dev/null
}

# run <name> <createPercent> <links file> <recycle links> <seconds>
run() {
  load "$@" -e -o "$OUT/$1"
  python3 - "$1" "$OUT/$1/statistics.json" <<'PY'
import json, sys
name, path = sys.argv[1:]
for label, s in sorted(json.load(open(path)).items()):
    if label != "Total" or name == "mixed":
        print(f"{name:18}{label:24}{s['sampleCount']:>8} requests {s['throughput']:>8.0f}/s  "
              f"median {s['medianResTime']:.0f} ms  p95 {s['pct2ResTime']:.0f} ms  "
              f"p99 {s['pct3ResTime']:.0f} ms  errors {s['errorPct']:.2f}%")
PY
}

echo "none,none" > "$OUT/placeholder.csv"
load warmup 100 "$OUT/placeholder.csv" true 10  # let the JVM warm up; not reported
run create 100 "$OUT/placeholder.csv" true "$DURATION"

docker exec -e MYSQL_PWD="$DB_PASSWORD" scale_short_mysql mysql -uroot -N --raw -e \
  "SELECT CONCAT(short_code, ',\"', REPLACE(original_url, '\"', '\"\"'), '\"') FROM urlmapping WHERE short_code IS NOT NULL ORDER BY RAND()" \
  "$MYSQL_DATABASE_NAME" > "$OUT/links.csv"

docker exec scale_short_redis redis-cli FLUSHALL >/dev/null
run redirect-uncached 0 "$OUT/links.csv" false "$DURATION"  # each link once, so every request reaches MySQL

head -n 1000 "$OUT/links.csv" > "$OUT/popular.csv"
load redirect-warmup 0 "$OUT/popular.csv" true 5 # put the popular links in Redis
run redirect-cached 0 "$OUT/popular.csv" true "$DURATION"
run mixed 10 "$OUT/popular.csv" true "$DURATION"            # 10% creates, 90% redirects
