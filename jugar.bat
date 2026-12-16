@echo off
rem Compila y abre GimberPang Deluxe. En Windows basta con hacer doble clic.
cd /d "%~dp0"

javac -d out -sourcepath src src\gimberpang\Main.java
if errorlevel 1 (
    echo.
    echo No se ha podido compilar. Hace falta el JDK 21 ^(javac^).
    pause
    exit /b 1
)

java -cp out gimberpang.Main
