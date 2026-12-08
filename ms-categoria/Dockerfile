# ---------- Etapa 1: compilación ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
# Se copia primero el pom para aprovechar la caché de capas de Docker
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q -DskipTests package

# ---------- Etapa 2: pruebas unitarias dentro del contenedor ----------
# Se usa en CI con: docker build --target test ...
FROM build AS test
ARG DB_URL
ARG JWT_SECRET
RUN mvn -B -DtrimStackTrace=false test || (echo "=== REPORTE DE PRUEBAS FALLIDAS ===" && cat target/surefire-reports/*.txt && exit 1)

# ---------- Etapa 3: imagen final (solo JRE, usuario no root) ----------
FROM eclipse-temurin:17-jre-alpine AS runtime
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
RUN mkdir -p /app/logs && chown -R app:app /app
COPY --from=build /app/target/*.jar app.jar
USER app
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
