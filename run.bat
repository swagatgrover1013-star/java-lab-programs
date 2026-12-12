@echo off
REM Usage:  run.bat        -> compile and run ALL experiments (Exp 11 and 13 ask for input)
REM         run.bat 07     -> compile and run only Experiment 07
cd /d "%~dp0"
javac -d out -cp lib\h2.jar src\*.java
if errorlevel 1 exit /b 1
if "%~1"=="" (
    for %%f in (src\Exp*.java) do (
        echo.
        echo ==================== %%~nf ====================
        java -cp "out;lib\h2.jar" %%~nf
    )
) else (
    for %%f in (src\Exp%~1_*.java) do java -cp "out;lib\h2.jar" %%~nf
)
