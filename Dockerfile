# syntax=docker/dockerfile:1
# Build in due fasi: la prima compila con Maven, la seconda esegue solo il jar.

# --- Fase 1: build ---
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY src src

# Le dipendenze scaricate restano nella cache di Docker (/root/.m2) anche se la build
# si interrompe: al tentativo successivo Maven riprende da dove era arrivato.
# I test si eseguono con ./mvnw clean verify, non nella build dell'immagine.
RUN --mount=type=cache,target=/root/.m2 \
    chmod +x mvnw && \
    ./mvnw -B -q -DskipTests \
      -Daether.connector.http.retryHandler.count=5 \
      -Daether.connector.requestTimeout=120000 \
      package

# --- Fase 2: esecuzione ---
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
