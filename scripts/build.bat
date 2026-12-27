@echo off
rem Compiles all sources (src + test) into the "out" folder. Run from the project root.
if not exist out mkdir out
dir /s /b src\*.java test\*.java > sources.txt
javac -cp lib\algs4.jar -d out @sources.txt
if %errorlevel% neq 0 (echo BUILD FAILED) else (echo BUILD OK)
