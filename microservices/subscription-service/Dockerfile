FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY src/main/java ./src
RUN mkdir -p /app/out && find src -name "*.java" > sources.txt && javac -d /app/out @sources.txt

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/out /app/out
EXPOSE 8083
CMD ["java", "-cp", "/app/out", "com.engsoft.subscription.SubscriptionHttpServer"]
