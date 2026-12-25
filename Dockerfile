# Étape 1 : construction du jar (Maven + Java 17)
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
# Les tests (H2 ou MySQL/Testcontainers) sont lancés à part : ils ne sont ni compilés ni exécutés ici
RUN mvn -B package -Dmaven.test.skip=true

# Étape 2 : image d'exécution, sans droits administrateur
FROM eclipse-temurin:17-jre
WORKDIR /app

# Compte système dédié à l'application
RUN groupadd --system spring && useradd --system --gid spring --no-create-home spring

COPY --from=build --chown=spring:spring /app/target/*.jar app.jar

# Fuseau métier identique à celui de l'application (voir GestionStagesApplication)
ENV TZ=Africa/Tunis

USER spring
EXPOSE 8080
ENTRYPOINT ["java", "-Duser.timezone=Africa/Tunis", "-jar", "app.jar"]
