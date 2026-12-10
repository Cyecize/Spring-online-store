# Stage 1: Build with Maven + Java 25
FROM maven:3.9.12-eclipse-temurin-25-alpine AS builder

WORKDIR /build

# Copy POM first for better layer caching
COPY pom.xml ./
RUN mvn -B -q dependency:go-offline || true

# Copy source and build fat JAR
COPY src ./src
RUN mvn -B -q -DskipTests clean package

# Stage 2: Minimal JRE 25 runtime image
FROM eclipse-temurin:25-jre-alpine

WORKDIR /app

RUN addgroup -S app && adduser -S app -G app
COPY --from=builder /build/target/*.jar /app/app.jar
RUN chown -R app:app /app

USER app

EXPOSE 8000

ENTRYPOINT ["sh", "-c", "exec java --add-opens java.base/java.time=ALL-UNNAMED --add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.util=ALL-UNNAMED --add-opens java.base/java.math=ALL-UNNAMED --add-opens java.base/java.text=ALL-UNNAMED $JAVA_OPTS -jar /app/app.jar"]

