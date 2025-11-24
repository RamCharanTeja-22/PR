# Stage 1: build
FROM maven:3.8.6-openjdk-17 AS build
WORKDIR /app
COPY . .
RUN mvn clean install -DskipTests

# Stage 2: run
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/target /app/target
EXPOSE 8080
CMD ["java", "-jar", "/app/target/pricing-platform-mvp-1.0-SNAPSHOT.jar"]
