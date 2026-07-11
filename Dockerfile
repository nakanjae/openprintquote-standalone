FROM maven:3.9.0-eclipse-temurin-17 AS builder
WORKDIR /workspace
COPY . /workspace
RUN mvn -pl quote-standalone -am -DskipTests package

FROM eclipse-temurin:17-jre
RUN apt-get update && apt-get install -y --no-install-recommends wget \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=builder /workspace/quote-standalone/target/quote-standalone-0.1.0-jar-with-dependencies.jar /app/
ENTRYPOINT ["java", "-jar", "/app/quote-standalone-0.1.0-jar-with-dependencies.jar"]
