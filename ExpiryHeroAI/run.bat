@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac --release 17 -encoding UTF-8 -d out -sourcepath src src\expiryhero\main\Main.java
if errorlevel 1 (
  echo Compile failed. Install JDK 17 or newer.
  pause
  exit /b 1
)
xcopy src\expiryhero\lang out\expiryhero\lang /E /I /Y >nul
copy /Y src\expiryheroai\food_donation_centres.txt out\expiryheroai\ >nul
java -cp out expiryhero.main.Main
