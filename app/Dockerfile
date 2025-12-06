# build image
FROM gradle:9.2.1-jdk21 AS builder

WORKDIR /workspace

COPY build.gradle.kts /workspace/build.gradle.kts
RUN gradle --no-daemon dependencies

COPY src /workspace/src
RUN gradle bootJar --no-daemon


# runtime image
FROM azul/zulu-openjdk:21-latest

WORKDIR /app

ADD https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/download/v2.22.0/opentelemetry-javaagent.jar .

COPY --from=builder /workspace/build/libs/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-javaagent:/app/opentelemetry-javaagent.jar", "-jar", "app.jar"]
