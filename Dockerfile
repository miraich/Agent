FROM eclipse-temurin:23-jdk AS build
RUN apt-get update && apt-get install -y maven
COPY . /build
WORKDIR /build
#RUN mvn clean package -Dspring.profiles.active=test
RUN mvn clean package -DskipTests

FROM eclipse-temurin:23-jdk
RUN apt-get update && apt-get install -y iputils-ping mtr
WORKDIR /app
COPY --from=build /build/target/Agent-0.0.1-SNAPSHOT.jar ./target/Agent-0.0.1-SNAPSHOT.jar
EXPOSE 8443
ENTRYPOINT ["java", "-jar", "target/Agent-0.0.1-SNAPSHOT.jar"]