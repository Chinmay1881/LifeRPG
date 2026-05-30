#!/bin/bash
cd "$(dirname "$0")"

JAR="lib/mysql-connector-j-9.7.0.jar"
[ -f "$JAR" ] || JAR="lib/mysql-connector-j.jar"
if [ ! -f "$JAR" ]; then
  echo "Put mysql-connector-j jar in lib/ — see README.md"
  exit 1
fi

if [ ! -f config.properties ]; then
  cp config.properties.example config.properties
  echo "Created config.properties — edit your MySQL password."
fi

mkdir -p build
javac -encoding UTF-8 -d build -cp "$JAR" -sourcepath src \
  src/com/liferpg/Main.java \
  src/com/liferpg/db/*.java \
  src/com/liferpg/model/*.java \
  src/com/liferpg/service/*.java \
  src/com/liferpg/util/*.java \
  src/com/liferpg/ui/*.java

java -cp "build:$JAR" com.liferpg.Main
