# Используем официальный образ OpenJDK 17
FROM eclipse-temurin:21-jdk

# Установка необходимых пакетов
RUN apt-get update && apt-get install -y curl unzip && rm -rf /var/lib/apt/lists/*

# Копируем исходные коды в контейнер
COPY target/Weather-0.0.1-SNAPSHOT.jar /app.jar

# Установка переменных окружения
ENV JAVA_OPTS="-Xmx512m -Xms256m"

# Экспортируем порт для доступа к приложению
EXPOSE 8081

# Запуск приложения
CMD ["java", "-jar", "/app.jar"]