# Load tests

An [Apache JMeter](https://jmeter.apache.org/) test plan (`scaleshort.jmx`) and a script that runs it against the local Docker Compose stack. Every response is checked: creates must return a short code, and redirects must return a 302 to the original URL.

## Run

You need JMeter 5.6, Python 3 and Docker. The script adds links to the local database and empties the local Redis cache, so don't use it on data you care about.

```bash
docker compose up -d --build    # with MYSQL_DATABASE_NAME, MYSQL_ROOT_PASSWORD and DB_PASSWORD set
THREADS=100 DURATION=30 load-tests/run.sh
```

If your database was created before short codes became case-sensitive, change the column once before running the tests. Hibernate does not update existing columns, and creates would fail with a 500.

```bash
docker exec -e MYSQL_PWD="$DB_PASSWORD" scale_short_mysql mysql -uroot "$MYSQL_DATABASE_NAME" -e \
  "ALTER TABLE urlmapping MODIFY short_code VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin"
```

If the app exits because MySQL is still starting, run `docker compose up -d` again. JMeter's HTML reports are written to `load-tests/results/`.

## Results, 2026-12-27

100 simulated users with no pause between requests, up to 30 seconds per scenario, two runs. Zero failed requests.

| Scenario | Requests per second | Median | 95th percentile |
| --- | --- | --- | --- |
| Redirect, link in Redis | 6,883 and 6,952 | 6 and 4 ms | 50 and 50 ms |
| Redirect, link only in MySQL | 2,687 and 3,110 | 29 and 27 ms | 72 and 68 ms |
| Create a link | 1,130 and 1,067 | 82 and 80 ms | 165 and 169 ms |
| Mixed: 90% redirects, 10% creates | 3,961 and 4,208 | 7 and 6 ms | 112 and 100 ms |

Setup: one 4-core Intel Xeon 2.1 GHz cloud machine with 15 GB of memory, running the app (Java 11), MySQL 8.0, Redis 8.12 and JMeter 5.6.3 together. JMeter shares the CPU with the app, so these numbers are for comparing changes on one machine. They are not a production capacity figure.

In the cached scenario, 1,000 links were loaded into Redis first. In the uncached one, Redis was emptied and each link was requested once. The app's log confirmed that exactly those requests went to MySQL.

A later run the same day, on a restarted machine and with stricter redirect checks, was slower but also had zero failed requests: 5,047 cached redirects per second, 1,599 uncached, 717 creates and 2,966 mixed. Running the earlier and the stricter test plans in turn gave the same speed (3,900 to 4,600 cached redirects per second for both), so the difference comes from the machine and not from the checks.
