# Étape 1 : construire le jar avec Maven et Java 21
FROM maven:3.9-eclipse-temurin-21 AS construction
WORKDIR /projet
# les dépendances sont téléchargées à part, pour profiter du cache Docker
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
# les tests sont lancés avant, avec « mvn test »
RUN mvn -B -q package -DskipTests

# Étape 2 : image finale, avec Java 21 et le jar seulement
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=construction /projet/target/gestion-stages-0.0.1-SNAPSHOT.jar app.jar
# l'application ne tourne pas en root
USER 1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
