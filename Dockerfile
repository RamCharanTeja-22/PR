# Stage 1: Build the app using Maven + Java 17
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY . .
RUN mvn clean install -DskipTests

# Stage 2: Run Jetty using Maven
FROM maven:3.9.6-eclipse-temurin-17
WORKDIR /app
COPY . .
EXPOSE 8080
CMD ["mvn", "jetty:run", "-Djetty.port=8080"]
