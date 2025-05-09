# -------- BUILD STAGE --------
FROM gradle:8.13.0-jdk17 AS build-stage
WORKDIR /workspace
COPY . .

RUN ./gradlew clean build -x test --no-daemon

# -------- EXTRACT STAGE --------
FROM ghcr.io/graalvm/jdk-community:17 AS extract-stage
WORKDIR /extracted
COPY --from=build-stage /workspace/build/libs/*.jar app.jar

RUN java -Djarmode=layertools -jar app.jar extract

# -------- RUNTIME STAGE --------
FROM ghcr.io/graalvm/jdk-community:17 AS runtime-stage
WORKDIR /app

COPY --from=extract-stage /extracted/dependencies/ ./
COPY --from=extract-stage /extracted/spring-boot-loader/ ./
COPY --from=extract-stage /extracted/snapshot-dependencies/ ./
COPY --from=extract-stage /extracted/application/ ./

ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]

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
