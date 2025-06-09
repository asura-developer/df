#!/bin/bash
export TERM=linux

SECONDS=0
STARTED_AT=$(date +"%Y-%m-%d_%H:%M:%S")

PROJECT_NAME=$(./gradlew -q properties | grep '^name:' | awk '{print $2}')

# Staging
#REMOTE_USER=root
#REMOTE_HOST=157.245.53.96

# Production
REMOTE_USER=ubuntu
REMOTE_HOST=47.130.65.175

RSA_PRIVATE_KEY=/Users/wh1/namhorng_rsa

CONTAINER_NAME="tl1system_fwf_logistics_spring_container"
IMAGE_NAME="tlairexpress/tl1system_fwf_logistics_spring"
EXPOSE_PORT=8484
INTERNAL_PORT=8484
PROFILE_ACTIVE=prod

# Build and Push Image to Docker Hub
./gradlew jib && \

# Execute the script on the remote server
ssh -i "${RSA_PRIVATE_KEY}" ${REMOTE_USER}@${REMOTE_HOST} << EOF
  # Check if Container exist then Stop and Remove Container

  if sudo docker ps -aq -f name="$CONTAINER_NAME" > /dev/null; then
    echo -e "Container '$CONTAINER_NAME' exists. Stopping and removing...\n\n"

    # Stop the container
    sudo docker stop $CONTAINER_NAME

    # Remove the container
    sudo docker rm $CONTAINER_NAME

    echo -e "Container '$CONTAINER_NAME' stopped and removed.\n\n"
  else
    echo -e "Container '$CONTAINER_NAME' does not exist.\n\n"
  fi

  # Check if Image exist then Stop and Remove Image
  if sudo docker images -q "$IMAGE_NAME" > /dev/null; then
    echo -e "Image '$IMAGE_NAME' exists. Removing...\n\n"

    # Remove the image
    sudo docker rmi $IMAGE_NAME

    if [ $? -eq 0 ]; then
        echo -e "Image '$IMAGE_NAME' removed successfully.\n\n"
    else
        echo -e "Error removing image '$IMAGE_NAME'.\n\n"
        exit 1 # Indicate an error
    fi

  else
    echo -e "Image '$IMAGE_NAME' does not exist.\n\n"
  fi

  # Pull Image from Docker Hub
  sudo docker pull ${IMAGE_NAME} && \
  echo -e "Image '$IMAGE_NAME' pull successfully.\n\n"

  # Run Docker
  sudo docker run -d -p "${EXPOSE_PORT}:${INTERNAL_PORT}" --network=host \
  -v /opt/apps/"${PROJECT_NAME}"/"${PROFILE_ACTIVE}"/rsa-keys/access-refresh-token-keys:/app/rsa-keys/access-refresh-token-keys \
  -v /opt/apps/"${PROJECT_NAME}"/"${PROFILE_ACTIVE}"/file_upload:/app/file_upload/ \
  --name "${CONTAINER_NAME}" "${IMAGE_NAME}"
EOF

COMPLETED_AT=$(date +"%Y-%m-%d_%H:%M:%S")
echo -e "\nStarted at\t: $STARTED_AT\nCompleted at\t: $COMPLETED_AT\n\nTotal deployment duration $SECONDS seconds."