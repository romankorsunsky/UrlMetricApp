ARG JDK_IMAGE=amazoncorretto:21-alpine-jdk
ARG JRE_IMAGE=eclipse-temurin:21-jre-alpine

#Stage 1:

FROM ${JDK_IMAGE} AS build
RUN apk add --no-cache maven
WORKDIR /build
COPY pom.xml .
RUN mvn -B -q -e dependency:go-offline
COPY src ./src
RUN mvn -B -q -e package -DskipTests

#Stage 2:

FROM ${JRE_IMAGE}
WORKDIR /app
VOLUME [ "/data", "/logs" ]
COPY --from=build /build/target/qrservice-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT [ "java","-jar","app.jar" ]
