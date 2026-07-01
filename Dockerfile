# syntax=docker/dockerfile:1

# ---- Etapa de build: compila y empaqueta con Maven (JDK 17) ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copiamos primero el pom y descargamos dependencias: si el pom no cambia,
# esta capa se cachea y las builds siguientes son mucho más rápidas.
COPY pom.xml .
RUN mvn -q -B dependency:go-offline

# Ahora el código fuente. La imagen solo empaqueta el artefacto: las pruebas
# (Testcontainers, requieren daemon Docker) y los quality gates (Checkstyle/SpotBugs)
# corren en el pipeline de CI (mvn verify), no aquí.
COPY src ./src
RUN mvn -q -B clean package -DskipTests -Dcheckstyle.skip=true -Dspotbugs.skip=true

# ---- Etapa de runtime: imagen mínima con solo la JRE ----
FROM eclipse-temurin:17-jre-jammy AS runtime
WORKDIR /app

# curl para el HEALTHCHECK del contenedor.
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

# Usuario no-root: no ejecutar como root reduce la superficie de ataque.
RUN groupadd --system spring && useradd --system --gid spring spring

COPY --from=build /app/target/*.jar app.jar
RUN chown spring:spring app.jar
USER spring

EXPOSE 8080

# El contenedor se reporta sano si Actuator responde UP; lo usan Docker y Kubernetes.
HEALTHCHECK --interval=15s --timeout=3s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
