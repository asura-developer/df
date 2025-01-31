#!/bin/bash

SECONDS=0
STARTED_AT=$(date +"%Y-%m-%d_%H:%M:%S")

REMOTE_USER="root"
REMOTE_HOST="44.210.178.56"
REMOTE_SCRIPT_PATH="/home/ubuntu/deployment/springboot/logistics"
REMOTE_FILE_PATH="/home/ubuntu/deployment/springboot/logistics/tl1system_fwf_logistics_spring.jar"

LOCAL_FILE_PATH="D:\TL1_SYSTEM_LOGISTICS\BACKEND\tl1system_fwf_logistics_spring\build\libs\tl1system_fwf_logistics_spring-0.0.1-SNAPSHOT.jar"
KEY_PATH="D:\PKI\AWS_UBUNTU_STAGING_KEY\aws_ubuntu_staging_key.pem"

# Function to build, transfer files, and execute remote script
run_deployment() {

  # Build the Spring Boot application (assuming Gradle)
  if ! ./gradlew clean build; then
      echo "Error: Failed to build Spring Boot application."
      exit 1
  fi

  # Transfer the JAR file to the remote server
  scp -i "$KEY_PATH" "$LOCAL_FILE_PATH" "$REMOTE_USER@$REMOTE_HOST:$REMOTE_FILE_PATH" && \

  # Execute the script on the remote server (consider setting TERM)
  ssh -i "$KEY_PATH" "$REMOTE_USER@$REMOTE_HOST" "cd $REMOTE_SCRIPT_PATH && sh deploy_logistics_springboot.sh && exit" && \

  COMPLETED_AT=$(date +"%Y-%m-%d_%H:%M:%S")
  echo -e "\nStarted at\t: $STARTED_AT\nCompleted at\t: $COMPLETED_AT\n\nTotal deployment duration $SECONDS seconds."
}

# Run the deployment function
run_deployment