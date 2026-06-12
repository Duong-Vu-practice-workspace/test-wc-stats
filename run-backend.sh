#!/bin/bash
# Start the Spring Boot backend
cd "$(dirname "$0")/backend"
export M2_HOME=/tmp/apache-maven-3.9.9
export PATH=$M2_HOME/bin:$PATH

echo "Starting WC Stats Backend on port 8080..."
java -jar target/wc-stats-backend-0.0.1-SNAPSHOT.jar
