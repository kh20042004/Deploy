# Stage 1: Build
FROM maven:3.9.6-eclipse-temurin-11 AS builder
WORKDIR /app
COPY 2280601446_NguyenDinhKhanh/pom.xml .
RUN mvn dependency:go-offline
COPY 2280601446_NguyenDinhKhanh/src/ ./src/
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:11-jre-jammy
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
