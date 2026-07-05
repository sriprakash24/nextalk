# ---- Build stage ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---- Run stage ----
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/file-service.jar app.jar

# Persist uploaded files outside the container layer
RUN mkdir -p /app/uploads
VOLUME ["/app/uploads"]

EXPOSE 8085

ENTRYPOINT ["java", "-jar", "app.jar"]
