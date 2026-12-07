# Image de l'application Spring Boot (le jar est produit par "mvn package" dans Jenkins)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
