FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /workspace

COPY pom.xml .

RUN mvn -B \
    -DskipTests \
    -Ddependency-check.skip=true \
    dependency:go-offline

COPY src ./src

RUN mvn -B \
    -DskipTests \
    -Ddependency-check.skip=true \
    package


FROM eclipse-temurin:21-jre-noble

RUN apt-get update \
    && apt-get install --yes --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system gastraap-identidad \
    && useradd --system --gid gastraap-identidad gastraap-identidad

WORKDIR /app

COPY --from=build /workspace/target/*.jar app.jar

RUN chown gastraap-identidad:gastraap-identidad /app/app.jar

USER gastraap-identidad

EXPOSE 8080

HEALTHCHECK \
    --interval=15s \
    --timeout=5s \
    --start-period=60s \
    --retries=5 \
    CMD curl --fail --silent http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]