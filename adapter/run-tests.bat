@echo off
echo Running tests...
call mvnw clean test
if %errorlevel% neq 0 (
    echo Test execution failed
    exit /b %errorlevel%
)
echo Tests completed successfully