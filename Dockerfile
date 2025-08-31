FROM openjdk:20-jdk-slim

RUN apt-get update && apt-get install -y \
    libfreetype6 \
    libfreetype6-dev \
    libfontconfig1 \
    libx11-6 \
    libxext6 \
    libxrender1 \
    libxtst6 \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY target/weather-0.0.1-SNAPSHOT.jar weather.jar

ENTRYPOINT ["java", "-Xmx512m", "-jar", "weather.jar"]
