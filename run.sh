#!/bin/bash

# ========= CONFIG ========= #
MAIN_CLASS="com.supriya.topten.top_ten_occurrences.cli.WordCountCommandLineRunner"
FILE_NAME=${1:-tempest.txt}
LINES_PER_CHUNK=${2:-500}
THREADS=${3:-4}
# ========================== #

# Build project first
./mvnw clean package -q

# Build classpath
CP="target/classes:$(./mvnw dependency:build-classpath -Dmdep.outputFile=/dev/stdout)"

# Run CLI
java -cp "$CP" "$MAIN_CLASS" "$FILE_NAME" "$LINES_PER_CHUNK" "$THREADS"
