# Construire le jar avant l'image : mvn package
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/stock-service.jar app.jar
ENTRYPOINT ["java", "-Xmx256m", "-jar", "app.jar"]
