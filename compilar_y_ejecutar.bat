@echo off
REM Compila y ejecuta el programa y las pruebas (Windows). Requiere JDK 11 o superior.
chcp 65001 >nul
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java test\*.java > fuentes.txt
javac -encoding UTF-8 -d out @fuentes.txt
del fuentes.txt
echo ===== PROGRAMA PRINCIPAL =====
java -Dfile.encoding=UTF-8 -cp out com.inventario.Main
echo.
echo ===== PRUEBAS =====
java -Dfile.encoding=UTF-8 -cp out PruebasInventario
