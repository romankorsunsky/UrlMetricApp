ARG jdk=maven:3.9.16-amazoncorretto-21-al2023
ARG jre=amazoncorretto:21-al2023-headless
#download dependencies
FROM ${jdk} as prebuild
WORKDIR /prebuild
COPY pom.xml .
RUN mvn -B -q -e dependency:go-offline

#package
FROM ${jdk} as build
WORKDIR /build

COPY --from=prebuild /prebuild/* .
COPY ./src ./src
RUN mvn package -B -q -e package -DskipTests

#run
FROM ${jre}
WORKDIR /app

COPY --from=build /build/target/*.jar app.jar
ENTRYPOINT [ "java","-jar","app.jar"]