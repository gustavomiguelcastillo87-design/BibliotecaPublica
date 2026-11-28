@echo off
setlocal
chcp 65001 >nul
cd /d "%~dp0"

set "JAVAC=javac"
set "JAVA=java"
if exist "%ProgramFiles%\Java\jdk-23\bin\javac.exe" (
    set "JAVAC=%ProgramFiles%\Java\jdk-23\bin\javac.exe"
    set "JAVA=%ProgramFiles%\Java\jdk-23\bin\java.exe"
)
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" (
    set "JAVAC=%JAVA_HOME%\bin\javac.exe"
    set "JAVA=%JAVA_HOME%\bin\java.exe"
)

if not exist "out" mkdir "out"
"%JAVAC%" -encoding UTF-8 --release 23 -d "out" -sourcepath "src" "src\biblioteca\Main.java"
if errorlevel 1 (
    echo Revisa que el JDK 23 o posterior este disponible para compilar.
    pause
    exit /b 1
)
"%JAVA%" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "out" biblioteca.Main
if errorlevel 1 (
    pause
    exit /b 1
)
