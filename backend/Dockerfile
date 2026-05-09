# ── Stage 1: Build Spring Boot JAR with Maven ─────────────────────────────
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

# Copy the Maven wrapper and POM first (layer-cached unless deps change)
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw

# Download dependencies (cached unless pom.xml changes)
RUN ./mvnw dependency:go-offline -B

# Copy source and build, skipping tests (tests need a running DB)
COPY src/ src/
RUN ./mvnw package -DskipTests -B

# ── Stage 2: Run the application ──────────────────────────────────────────
FROM eclipse-temurin:17-jre

WORKDIR /app

# Create a non-root user for security
RUN groupadd -r butterfly && useradd -r -g butterfly butterfly

# Copy the built JAR from the builder stage
COPY --from=builder /app/target/*.jar app.jar

# Create the uploads directory and set ownership
RUN mkdir -p /app/uploads && chown -R butterfly:butterfly /app

USER butterfly

EXPOSE 8080

# Spring Boot will pick up DB_HOST, DB_USER, DB_PASS, JWT_SECRET from env
ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-jar", "app.jar"]
