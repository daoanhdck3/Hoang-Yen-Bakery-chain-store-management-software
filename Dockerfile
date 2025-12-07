# ============================
# 1) Build stage (Maven + Java 21)
# ============================
FROM maven:3.9.6-eclipse-temurin-21 AS build

WORKDIR /app

# Copy pom.xml trước để cache dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy toàn bộ source
COPY src ./src

# Build project
RUN mvn clean package -DskipTests


# ============================
# 2) Runtime stage (Java 21)
# ============================
FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

# Copy file jar từ stage build
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

# Chạy Spring Boot
ENTRYPOINT ["java", "-jar", "app.jar"]
