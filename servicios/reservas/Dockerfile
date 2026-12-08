# Etapa 1: Compilacion del microservicio
FROM maven:3.9.12-eclipse-temurin-17 AS build

WORKDIR /build

COPY pom.xml .
COPY src ./src

RUN mvn -B clean package -DskipTests

# Etapa 2: Ejecucion del microservicio
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY --from=build /build/target/servicio-reservas-1.0.0.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "/app/app.jar"]