FROM gradle:jdk17 AS build

LABEL authors="abdulaxad"

WORKDIR /app

USER root
RUN apt-get update && apt-get install -y ca-certificates && update-ca-certificates

COPY gradlew .
COPY gradle/wrapper/gradle-wrapper.jar gradle/wrapper/

COPY build.gradle .
COPY settings.gradle .

COPY src ./src

RUN gradle bootJar

# Stage 2:
FROM openjdk:17-jdk-slim-bullseye AS run

LABEL authors="abdulaxad"

WORKDIR /app

COPY --from=build /app/build/libs/epam-gym-app-main-service-1.0-0.jar epam-gym-app-main-service-1.0-0.jar

COPY src/main/resources/database_initializer/data.sql data.sql

EXPOSE 9090

CMD ["java", "-jar", "epam-gym-app-main-service-1.0-0.jar"]
