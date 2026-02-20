# =============================================================
# STAGE 1: BUILD
# Uses full Maven + JDK image to compile and package the app
# =============================================================
FROM maven:3.9.6-eclipse-temurin-17 AS build

WORKDIR /app

# Copy pom.xml first and download dependencies (layer caching)
# This way, if only source code changes, Maven doesn't re-download everything
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Now copy source and build (skip tests — tests run in CI pipeline)
COPY src ./src
RUN mvn clean package -DskipTests -B

# =============================================================
# STAGE 2: RUN
# Uses a slim JRE-only image — much smaller final container
# =============================================================
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Security best practice: run as non-root user
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Copy the built JAR from Stage 1
COPY --from=build /app/target/*.jar app.jar

# Switch to non-root user
USER appuser

# Expose the port our Spring Boot app runs on
EXPOSE 8080

# Run the app with container-aware JVM settings
ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
