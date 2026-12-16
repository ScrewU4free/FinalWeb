FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q package -DskipTests

FROM eclipse-temurin:17-jdk
RUN apt-get update && apt-get install -y unzip curl && rm -rf /var/lib/apt/lists/*
RUN curl -fsSL -o /tmp/glassfish.zip https://repo1.maven.org/maven2/org/glassfish/main/distributions/glassfish/7.1.1/glassfish-7.1.1.zip \
    && unzip -q /tmp/glassfish.zip -d /opt && rm /tmp/glassfish.zip
COPY --from=build /app/target/proyectoUII.war /opt/glassfish7/glassfish/domains/domain1/autodeploy/
EXPOSE 8080
CMD ["/opt/glassfish7/bin/asadmin", "start-domain", "--verbose"]
