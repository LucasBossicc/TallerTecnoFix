#!/bin/sh
# Compila y ejecuta TecnoFix sin NetBeans. Requiere JDK 17 o superior.
cd "$(dirname "$0")"
mkdir -p build/classes
javac -encoding UTF-8 -d build/classes $(find src -name "*.java") || exit 1
java -cp build/classes principal.TecnoFixMVC
