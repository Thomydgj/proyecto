#!/usr/bin/env bash
set -e

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
LIB_DIR="$PROJECT_DIR/lib"
OUT_DIR="$PROJECT_DIR/out"
SERIAL_JAR="$LIB_DIR/jSerialComm-2.10.4.jar"
SERIAL_URL="https://repo1.maven.org/maven2/com/fazecast/jSerialComm/2.10.4/jSerialComm-2.10.4.jar"

mkdir -p "$LIB_DIR"
mkdir -p "$OUT_DIR"

if [ ! -f "$SERIAL_JAR" ]; then
  echo "Descargando jSerialComm..."
  curl -L "$SERIAL_URL" -o "$SERIAL_JAR"
fi

echo "Compilando..."
find "$PROJECT_DIR/src/main/java" -name "*.java" > "$PROJECT_DIR/.sources.tmp"
javac -encoding UTF-8 -cp "$SERIAL_JAR" -d "$OUT_DIR" @"$PROJECT_DIR/.sources.tmp"
rm "$PROJECT_DIR/.sources.tmp"

echo "Ejecutando app..."
java -cp "$OUT_DIR:$PROJECT_DIR/src/main/resources:$SERIAL_JAR" com.proyecto.Main "$@"
