# ── 1단계: 빌드 ──────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app

# Maven Wrapper 복사 (없으면 Maven 직접 사용)
COPY pom.xml .
COPY src ./src

# Maven 설치 후 빌드 (테스트 스킵)
RUN apk add --no-cache maven && \
    mvn clean package -DskipTests -q

# ── 2단계: 실행 이미지 ────────────────────────────
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# 타임존 설정
RUN apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/Asia/Seoul /etc/localtime && \
    echo "Asia/Seoul" > /etc/timezone && \
    apk del tzdata

# 빌드된 JAR 복사
COPY --from=builder /app/target/*.jar app.jar

# 포트 노출
EXPOSE 8080

# JVM 옵션 + 실행
ENTRYPOINT ["java", \
    "--enable-native-access=ALL-UNNAMED", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", "app.jar"]


