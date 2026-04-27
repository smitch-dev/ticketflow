# Étape 1 : Build (Maven)
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Mise en cache des dépendances (Efficace pour la data mobile)
COPY pom.xml .
RUN mvn dependency:go-offline

# Compilation du JAR
COPY src ./src
RUN mvn clean package -DskipTests

# Étape 2 : Exécution (JRE légère + Curl pour Healthcheck)
FROM eclipse-temurin:17-jre
WORKDIR /app

# Installation de curl (Indispensable pour le Healthcheck Docker Compose)
RUN apt-get update && \
    apt-get install -y curl && \
    rm -rf /var/lib/apt/lists/*

# Récupération du JAR généré
COPY --from=build /app/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
