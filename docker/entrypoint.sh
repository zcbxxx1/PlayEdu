#!/bin/sh
set -eu

: "${DB_HOST:=mysql}"
: "${DB_PORT:=3306}"
: "${DB_WAIT_TIMEOUT_SECONDS:=300}"

nginx

echo "Waiting for MySQL at ${DB_HOST}:${DB_PORT}..."
deadline=$(( $(date +%s) + DB_WAIT_TIMEOUT_SECONDS ))
while ! nc -z "$DB_HOST" "$DB_PORT"; do
    if [ "$(date +%s)" -ge "$deadline" ]; then
        echo "MySQL did not become reachable within ${DB_WAIT_TIMEOUT_SECONDS} seconds." >&2
        exit 1
    fi
    sleep 1
done

exec java -jar /app/api/app.jar \
    --spring.profiles.active=prod \
    --spring.datasource.url="jdbc:mysql://${DB_HOST}:${DB_PORT}/${DB_NAME}?useUnicode=true&characterEncoding=UTF-8&autoReconnect=true&useSSL=false&allowPublicKeyRetrieval=true" \
    --spring.datasource.username="${DB_USER}" \
    --spring.datasource.password="${DB_PASS}" \
    --sa-token.is-concurrent="${SA_TOKEN_IS_CONCURRENT:-false}" \
    --sa-token.jwt-secret-key="${SA_TOKEN_JWT_SECRET_KEY}"
