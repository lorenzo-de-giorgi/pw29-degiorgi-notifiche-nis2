# syntax=docker/dockerfile:1
# Build in tre fasi: Angular compila il frontend, Maven crea il jar che lo
# contiene, l'ultima fase esegue solo il jar.

# --- Fase 1: frontend Angular ---
FROM node:24-alpine AS frontend
WORKDIR /app/frontend
COPY frontend/package.json frontend/package-lock.json ./
# npm install invece di npm ci: il lock file è generato su macOS e npm ci su Linux
# rifiuta alcune dipendenze opzionali specifiche della piattaforma. Le versioni
# restano comunque quelle fissate in package-lock.json.
RUN --mount=type=cache,target=/root/.npm npm install --no-audit --no-fund
COPY frontend/ ./
# L'output finisce in /app/src/main/resources/static (vedi angular.json).
RUN npm run build

# --- Fase 2: backend ---
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY src src
COPY --from=frontend /app/src/main/resources/static src/main/resources/static

# Le dipendenze scaricate restano nella cache di Docker (/root/.m2) anche se la build
# si interrompe: al tentativo successivo Maven riprende da dove era arrivato.
# I test si eseguono con ./mvnw clean verify, non nella build dell'immagine.
RUN --mount=type=cache,target=/root/.m2 \
    chmod +x mvnw && \
    ./mvnw -B -q -DskipTests \
      -Daether.connector.http.retryHandler.count=5 \
      -Daether.connector.requestTimeout=120000 \
      package

# --- Fase 3: esecuzione ---
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
