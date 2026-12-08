# syntax=docker/dockerfile:1

# ---------------------------------------------------------------------------
# API Gateway - build multi-etapes
# Contexte de build = racine du projet Maven multi-modules
# ---------------------------------------------------------------------------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# 1) Copier uniquement les POM pour profiter du cache Docker
COPY pom.xml .
COPY eureka-server/pom.xml eureka-server/pom.xml
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY ms-candidats/pom.xml ms-candidats/pom.xml
COPY ms-reservation/pom.xml ms-reservation/pom.xml
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -ntp -pl api-gateway -am dependency:go-offline

# 2) Copier les sources du module puis construire le jar
COPY api-gateway/src api-gateway/src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -ntp -pl api-gateway -am clean package -DskipTests

# ---------------------------------------------------------------------------
# Image d'execution
# ---------------------------------------------------------------------------
FROM eclipse-temurin:17-jre-alpine
LABEL org.opencontainers.image.title="api-gateway"
WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build /build/api-gateway/target/*.jar app.jar
USER spring

EXPOSE 9000

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
