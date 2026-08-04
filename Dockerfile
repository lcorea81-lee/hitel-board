# ── 1단계: 빌드 ──────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN apk add --no-cache maven && \
    mvn clean package -DskipTests -q

# ── 2단계: 실행 ───────────────────────────────────
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN apk add --no-cache tzdata netcat-openbsd && \
    cp /usr/share/zoneinfo/Asia/Seoul /etc/localtime && \
    echo "Asia/Seoul" > /etc/timezone && \
    apk del tzdata

COPY --from=builder /app/target/*.jar app.jar
COPY docker-wait.sh /wait.sh
RUN chmod +x /wait.sh

EXPOSE 8081

ENTRYPOINT ["/wait.sh"]
