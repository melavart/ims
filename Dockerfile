# Use the OpenJDK 23 base image
FROM openjdk:23-jdk-slim

LABEL authors="Design Project Group 12"

WORKDIR /app

COPY target/*.jar /app/InventorySystem.jar

ENTRYPOINT ["java", "-jar", "InventorySystem.jar"]