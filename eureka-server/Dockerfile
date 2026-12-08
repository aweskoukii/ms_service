# syntax=docker/dockerfile:1

# ---------------------------------------------------------------------------
# Eureka Server - build multi-etapes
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
    mvn -B -ntp -pl eureka-server -am dependency:go-offline

# 2) Copier les sources du module puis construire le jar
COPY eureka-server/src eureka-server/src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -ntp -pl eureka-server -am clean package -DskipTests

# ---------------------------------------------------------------------------
# Image d'execution : JRE seul, utilisateur non-root
# ---------------------------------------------------------------------------
FROM eclipse-temurin:17-jre-alpine
LABEL org.opencontainers.image.title="eureka-server"
WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build /build/eureka-server/target/*.jar app.jar
USER spring

EXPOSE 8761
HEALTHCHECK --interval=10s --timeout=3s --start-period=40s --retries=12 \
  CMD wget -q -O /dev/null http://localhost:8761/ || exit 1

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
