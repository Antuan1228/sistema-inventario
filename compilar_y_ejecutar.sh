#!/bin/bash
# Compila y ejecuta el programa y las pruebas. Requiere JDK 11 o superior.
set -e
rm -rf out && mkdir -p out
javac -encoding UTF-8 -d out $(find src test -name "*.java")
echo "===== PROGRAMA PRINCIPAL ====="
java -cp out com.inventario.Main
echo
echo "===== PRUEBAS ====="
java -cp out PruebasInventario
