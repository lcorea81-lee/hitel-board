# ── 1단계: 빌드 ──────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app
COPY pom.xml .
COPY src ./src

# Maven Wrapper 없이 직접 mvn 사용
RUN apk add --no-cache maven && \
    mvn clean package -DskipTests -q

# ── 2단계: 실행 이미지 (경량) ────────────────────
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# 타임존 설정
RUN apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/Asia/Seoul /etc/localtime && \
    echo "Asia/Seoul" > /etc/timezone && \
    apk del tzdata

# 빌드 결과물 복사
COPY --from=builder /app/target/*.jar app.jar

# 비루트 사용자로 실행 (보안)
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

EXPOSE 8080

ENTRYPOINT ["java", \
  "--enable-native-access=ALL-UNNAMED", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
