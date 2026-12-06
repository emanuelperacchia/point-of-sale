@echo off
@rem Gradle wrapper script for CI environments
@rem This script delegates to the system gradle installation

setlocal

REM Check if gradle is available
where gradle >nul 2>&1
if %errorlevel% neq 0 (
    echo Gradle is not installed.
    echo Please install Gradle manually and try again.
    exit /b 1
)

REM Execute gradle with all passed arguments
gradle %*
