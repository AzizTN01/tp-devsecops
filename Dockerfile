# Étape 1 : compiler
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -q package -DskipTests

# Étape 2 : exécuter (image légère, utilisateur non root)
FROM eclipse-temurin:21-jre-alpine
RUN apk upgrade --no-cache && adduser -D app
USER app
COPY --from=build /app/target/democyber-0.0.1-SNAPSHOT.jar /app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
