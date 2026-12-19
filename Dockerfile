FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/order-service.jar app.jar
# OpenShift may run the container with an arbitrary UID.
RUN chmod -R g=u /app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
