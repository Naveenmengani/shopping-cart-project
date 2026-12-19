FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /project
COPY pom.xml .
COPY src src
RUN mvn -B --no-transfer-progress verify
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /project/target/*.jar app.jar
ENV BIND_ADDRESS=0.0.0.0
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
