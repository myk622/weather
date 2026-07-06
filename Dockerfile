# Прод-образ: только JRE, готовый jar собирается снаружи (mvn package)
FROM eclipse-temurin:21-jre-alpine

RUN addgroup -S app && adduser -S -G app app

COPY target/Weather-0.0.1-SNAPSHOT.jar /app.jar
RUN chown app:app /app.jar
USER app

ENV JAVA_OPTS="-Xmx512m -Xms256m"

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app.jar"]