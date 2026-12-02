@echo off
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java test\*.java > out\fontes-teste.txt
javac -encoding UTF-8 --release 17 -d out @out\fontes-teste.txt
if errorlevel 1 (
  pause
  exit /b 1
)
java -cp out urna.TesteUrna
pause
