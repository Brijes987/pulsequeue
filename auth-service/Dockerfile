FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /app
COPY ../common-lib /app/common-lib
COPY pom.xml .
COPY src ./src
RUN apk add --no-cache maven
RUN cd /app/common-lib && mvn clean install -DskipTests
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
