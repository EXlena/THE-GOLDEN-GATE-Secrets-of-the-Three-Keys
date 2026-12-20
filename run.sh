#!/bin/sh
cd "$(dirname "$0")"
JAR=$(ls target/the-golden-gate-*.jar 2>/dev/null | grep -v original | head -1)
[ -z "$JAR" ] && JAR=the-golden-gate.jar
exec java -jar "$JAR"
