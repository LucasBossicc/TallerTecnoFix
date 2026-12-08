@echo off
REM Compila y ejecuta TecnoFix sin NetBeans. Requiere JDK 17 o superior (javac en el PATH).
cd /d "%~dp0"
if not exist build\classes mkdir build\classes
dir /s /b src\*.java > fuentes.txt
javac -encoding UTF-8 -d build\classes @fuentes.txt
if errorlevel 1 (
  echo Error de compilacion. Revisa que tengas el JDK instalado.
  del fuentes.txt
  pause
  exit /b 1
)
del fuentes.txt
java -cp build\classes principal.TecnoFixMVC
