# Railway builds this automatically when it's in the repo root.
# Stage 1: build the Spring Boot jar with the Gradle wrapper on JDK 21.
FROM eclipse-temurin:21-jdk-noble AS build
WORKDIR /app
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle ./gradle
RUN chmod +x gradlew && ./gradlew --no-daemon dependencies > /dev/null
COPY src ./src
RUN ./gradlew --no-daemon bootJar -x test && cp build/libs/*.jar app.jar

# Stage 2: run it on a slim JRE.
FROM eclipse-temurin:21-jre-noble
WORKDIR /app
COPY --from=build /app/app.jar app.jar
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75"
EXPOSE 8080
CMD ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
