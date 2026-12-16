FROM gradle:8.13-jdk21 AS build
WORKDIR /home/gradle
COPY --chown=gradle:gradle . greenlight/
RUN gradle -p greenlight --no-daemon bootJar
FROM eclipse-temurin:21-jre
RUN apt-get update && apt-get install -y --no-install-recommends fontconfig fonts-dejavu-core && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /home/gradle/greenlight/build/libs/greenlight-backend-1.0.0.jar app.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
