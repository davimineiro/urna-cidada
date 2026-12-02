@echo off
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java > out\fontes.txt
javac -encoding UTF-8 --release 17 -d out @out\fontes.txt
if errorlevel 1 (
  echo.
  echo Erro de compilacao. Confira se o JDK 17 ou mais novo esta instalado.
  pause
  exit /b 1
)
java -cp out urna.Main
