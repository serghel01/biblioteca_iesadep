# Build frontend
FROM node:18 AS frontend-build
WORKDIR /app/frontend
COPY frontend/ ./
RUN npm install && npm run build

# Build backend
FROM maven:3.9.6-eclipse-temurin-17 AS backend-build
WORKDIR /app
COPY backend/ ./backend
COPY --from=frontend-build /app/frontend/build ./backend/src/main/resources/static
WORKDIR /app/backend
RUN mvn -B -DskipTests clean package

# Runtime
FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY --from=backend-build /app/backend/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
