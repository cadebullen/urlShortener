Spring Boot URL Shortener

A high-performance URL shortener service built with Spring Boot, using Redis for caching and MySQL for persistent storage.

> Features

- Shorten URLs: Convert long URLs into short, base62-encoded strings.
- Fast Redirections: Uses Redis caching to serve popular links instantly.
- Persistent Storage: All mappings are safely stored in MySQL.
- Dockerized: Fully containerized setup for easy deployment.

> Tech Stack

- Java 
- Spring Boot 
- Redis(Cache)
- MySQL(Database)
- Docker & Docker Compose

> API

- `POST /api/shorten` with `{"originalUrl": "https://..."}`: makes a short link.
- `GET /api/{code}`: redirects to the original address.
- `GET /api/links/{code}`: looks a link up and says whether Redis or MySQL answered, and how fast.
- `DELETE /api/links/{code}/cache`: drops a link from Redis only, so the next lookup asks MySQL.

> Running it in public

Set `DEMO_ENABLED=true` before letting strangers in. In this mode:

- Links stop working after 24 hours and are then deleted.
- A short link opens a page that shows the destination, instead of redirecting. This keeps the demo from being useful for phishing.
- Only `http` and `https` addresses with a normal domain name are accepted.
- Each visitor can create 10 links and make 60 other requests a minute. All visitors together can create 500 links a day.

The numbers are in `DemoSettings.java`. A small host needs one service from this repo's Dockerfile, one from `mysql:8.0` with a volume at `/var/lib/mysql`, and one from `redis:alpine`. Keep MySQL and Redis private.

App variables:

| Variable | Value |
| --- | --- |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://<mysql host>:3306/scaleshort?allowPublicKeyRetrieval=true&useSSL=false` |
| `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` | the database login |
| `SPRING_REDIS_HOST`, `SPRING_REDIS_PASSWORD` | the Redis host and its password |
| `APP_BASE_URL` | the app's public address, without a slash at the end |
| `DEMO_ENABLED` | `true` |
| `DEMO_ALLOWEDORIGINS` | the pages that may call the API, separated by commas |
| `DEMO_CLIENTIPHEADER` | the header the host's proxy sets to the visitor's address, such as `X-Real-IP`. Only use one that visitors can't set themselves |
| `SPRING_JPA_SHOW_SQL` | `false` |
| `SPRING_DATASOURCE_HIKARI_MINIMUMIDLE`, `SPRING_DATASOURCE_HIKARI_MAXIMUMPOOLSIZE`, `SPRING_DATASOURCE_HIKARI_IDLETIMEOUT` | `0`, `5`, `60000`, so idle connections close |
| `JAVA_TOOL_OPTIONS` | `-XX:MaxRAMPercentage=40 -XX:+UseSerialGC -XX:TieredStopAtLevel=1` |

MySQL start command: `docker-entrypoint.sh mysqld --performance-schema=OFF --innodb-buffer-pool-size=64M --skip-log-bin --max-connections=20`

Redis start command: `redis-server --requirepass <password> --save "" --maxmemory 32mb --maxmemory-policy volatile-lru`

With these settings, and 512 MB for each, the app used about 170 MB, MySQL 160 MB and Redis 6 MB after a few requests.
