# Render / Railway / Koyeb gibi platformlar için üretim Dockerfile dosyası
FROM maven:3.9.6-eclipse-temurin-17 AS derleme
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=derleme /app/target/*.jar uygulama.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "uygulama.jar"]
