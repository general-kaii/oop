@echo off
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
if %errorlevel% neq 0 pause & exit /b
java -cp out farmtrack.Main
