# Build Stage
FROM eclipse-temurin:17-jdk-focal AS builder
# Sets the working directory inside the container to /app.
WORKDIR /app

# Copy only essential Gradle files first to leverage Docker cache
COPY gradlew gradlew
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .

# Grant execution permission to Gradle wrapper
RUN chmod +x gradlew

# Download dependencies without building the entire project (for caching)
RUN ./gradlew dependencies --no-daemon

# Now copy the rest of the application
COPY . .

# Build the Spring Boot application (Skipping tests for faster build)
RUN ./gradlew clean build --no-daemon -x test

# Runtime Stage
FROM eclipse-temurin:17-jre-focal AS runtime
WORKDIR /app

# Copy the built JAR from the builder stage
COPY --from=builder /app/build/libs/*1.0.0.jar app.jar

#ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=stag", "app.jar"]
ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=prod", "app.jar"]


# Optionally: Tag and push the image to Docker Hub or a registry
# docker build -t <your-dockerhub-username>/<repository-name>:<tag> .
# Example: docker build -t tlairexpressdev2/tl1system_fwf_logistics_spring .

# Build for a specific platform (e.g., amd64)
# docker buildx build --platform linux/amd64 -t <your-dockerhub-username>/<repository-name>:<tag> .
# Example: docker buildx build --platform linux/amd64 -t tlairexpressdev2/tl1system_fwf_logistics_spring --push .

# Pull from docker hub
# docker pull tlairexpressdev2/tl1system_fwf_logistics_spring

# To run the container and map ports
# docker run -d -p <host-port>:<container-port> --name <container-name> <your-dockerhub-username>/<repository-name>:<tag>


# Staging
# Example: docker run -d -p 8484:8484 --network=host -v /root/apps/rsa-keys/tl1system_fwf_logistics_spring/staging/access-refresh-token-keys:/app/rsa-keys/access-refresh-token-keys --name tl1system_fwf_logistics_spring_container tlairexpressdev2/tl1system_fwf_logistics_spring

# Production
# Example: docker run -d -p 8484:8484 --network=host -v /root/apps/rsa-keys/tl1system_fwf_logistics_spring/production/access-refresh-token-keys:/app/rsa-keys/access-refresh-token-keys --name tl1system_fwf_logistics_spring_container tlairexpressdev2/tl1system_fwf_logistics_spring
