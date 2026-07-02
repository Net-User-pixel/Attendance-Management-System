@echo off
echo Compiling Group 7 Attendance Management System...
if not exist bin mkdir bin
javac -d bin src\com\group7\attendance\model\*.java src\com\group7\attendance\repository\*.java src\com\group7\attendance\ui\*.java src\com\group7\attendance\*.java
if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed!
    pause
    exit /b %ERRORLEVEL%
)

echo Starting Application...
java -cp bin com.group7.attendance.Main
