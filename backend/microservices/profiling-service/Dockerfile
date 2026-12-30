# ==================== Étape 1 : compilation ====================
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Télécharge les dépendances d'abord (mis en cache tant que pom.xml ne change pas)
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Compile le code et produit le jar
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ==================== Étape 2 : exécution ====================
FROM eclipse-temurin:17-jre
WORKDIR /app

# Utilisateur non-root (bonne pratique de sécurité)
RUN addgroup --system spring && adduser --system --ingroup spring spring
USER spring:spring

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]