# Build the jar
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY . .
RUN sh mvnw -B -DskipTests package

# Run it on a smaller image
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
USER 1000
# The host tells the app which port to use through PORT
CMD ["sh", "-c", "java -XX:MaxRAMPercentage=70 -Dserver.port=${PORT:-8080} -jar app.jar"]
