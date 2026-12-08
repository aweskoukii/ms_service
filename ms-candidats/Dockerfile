# syntax=docker/dockerfile:1

# ---------------------------------------------------------------------------
# ms-candidats (service "student") - build multi-etapes
# La meme image sert aux instances 8081 et 8082 : le port est fourni par
# la variable d'environnement SERVER_PORT dans docker-compose.yml.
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
    mvn -B -ntp -pl ms-candidats -am dependency:go-offline

# 2) Copier les sources du module puis construire le jar
COPY ms-candidats/src ms-candidats/src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -ntp -pl ms-candidats -am clean package -DskipTests

# ---------------------------------------------------------------------------
# Image d'execution
# ---------------------------------------------------------------------------
FROM eclipse-temurin:17-jre-alpine
LABEL org.opencontainers.image.title="ms-candidats"
WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build /build/ms-candidats/target/*.jar app.jar
USER spring

# 8081 = instance 1, 8082 = instance 2 (SERVER_PORT)
EXPOSE 8081 8082

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
