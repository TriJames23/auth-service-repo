# syntax=docker/dockerfile:1.7

FROM maven:3.9.11-eclipse-temurin-25 AS build
WORKDIR /workspace

ARG GITHUB_ACTOR=""
ARG GITHUB_TOKEN=""

COPY . .

RUN if [ -n "$GITHUB_ACTOR" ] && [ -n "$GITHUB_TOKEN" ]; then \
      mkdir -p /root/.m2 && \
      printf '%s\n' \
      '<?xml version="1.0" encoding="UTF-8"?>' \
      '<settings xmlns="http://maven.apache.org/SETTINGS/1.2.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.2.0 https://maven.apache.org/xsd/settings-1.2.0.xsd">' \
      '  <servers>' \
      '    <server><id>github</id><username>'"$GITHUB_ACTOR"'</username><password>'"$GITHUB_TOKEN"'</password></server>' \
      '    <server><id>shared-kernel-github</id><username>'"$GITHUB_ACTOR"'</username><password>'"$GITHUB_TOKEN"'</password></server>' \
      '    <server><id>shared-services-github</id><username>'"$GITHUB_ACTOR"'</username><password>'"$GITHUB_TOKEN"'</password></server>' \
      '    <server><id>identity-service-github</id><username>'"$GITHUB_ACTOR"'</username><password>'"$GITHUB_TOKEN"'</password></server>' \
      '  </servers>' \
      '</settings>' > /root/.m2/settings.xml; \
    fi

RUN mvn -q -U -DskipTests -pl auth-infrastructure -am package

FROM eclipse-temurin:25
WORKDIR /app

ENV JAVA_OPTS=""

COPY --from=build /workspace/auth-infrastructure/target/auth-infrastructure-*.jar /app/app.jar

EXPOSE 8081 9094

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
