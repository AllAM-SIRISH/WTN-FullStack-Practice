FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/certificate-service-1.0.0.jar app.jar
EXPOSE 8087
ENTRYPOINT ["java", "-Xmx384m", "-jar", "app.jar"]
