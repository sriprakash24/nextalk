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
COPY --from=build /app/target/ai-service.jar app.jar

EXPOSE 8083

# GROQ_API_KEY must be passed in at runtime, e.g.:
# docker run -e GROQ_API_KEY=xxxx -p 8083:8083 nextalk/ai-service
ENTRYPOINT ["java", "-jar", "app.jar"]
