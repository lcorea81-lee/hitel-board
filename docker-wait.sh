#!/bin/sh
DB_HOST="${DB_HOST:-hitel-mariadb}"
DB_PORT="${DB_PORT:-3306}"
MAX_WAIT=120
COUNT=0

echo "=== DB 준비 대기: $DB_HOST:$DB_PORT ==="
while ! nc -z "$DB_HOST" "$DB_PORT" 2>/dev/null; do
    COUNT=$((COUNT + 1))
    if [ $COUNT -ge $MAX_WAIT ]; then
        echo "DB 연결 타임아웃 - 강제 시작"
        break
    fi
    echo "DB 대기 중... ($COUNT/$MAX_WAIT)"
    sleep 1
done

echo "=== DB 연결 확인 완료 - Spring Boot 시작 ==="
exec java \
    --enable-native-access=ALL-UNNAMED \
    -Djava.security.egd=file:/dev/./urandom \
    -jar /app/app.jar
