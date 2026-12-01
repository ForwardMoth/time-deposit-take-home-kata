FROM maven:3.10.2-eclipse-temurin-17 AS build

WORKDIR /workspace
COPY . .
RUN mvn -B -pl src -am -DskipTests package

FROM eclipse-temurin:17-jre-noble

WORKDIR /app
RUN mkdir -p /app && chown 10001:10001 /app
COPY --from=build --chown=10001:10001 \
    /workspace/src/target/time-deposit-server-1.0-SNAPSHOT.jar /app/application.jar

ENV JAVA_TOOL_OPTIONS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"
USER 10001:10001

EXPOSE 8080 8081
HEALTHCHECK --interval=30s --timeout=3s --start-period=30s --retries=3 \
    CMD curl -fsS http://localhost:8081/actuator/health/readiness || exit 1

ENTRYPOINT ["java", "-jar", "/app/application.jar"]
