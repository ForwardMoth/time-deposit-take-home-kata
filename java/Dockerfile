FROM maven:3.10.2-eclipse-temurin-17 AS build

WORKDIR /build
COPY . .
RUN mvn -B -pl src -am -Dmaven.test.skip=true package
RUN java -Djarmode=tools -jar src/target/time-deposit-server-1.0-SNAPSHOT.jar \
    extract --layers --destination extracted

FROM eclipse-temurin:17-jre-noble

WORKDIR /app
COPY --from=build /build/extracted/dependencies/ ./
COPY --from=build /build/extracted/spring-boot-loader/ ./
COPY --from=build /build/extracted/snapshot-dependencies/ ./
COPY --from=build /build/extracted/application/ ./

ENV JAVA_TOOL_OPTIONS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

USER 10001:10001
EXPOSE 8080 8081

ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
