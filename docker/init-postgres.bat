@echo off
setlocal enabledelayedexpansion

REM Script: init-postgres.bat
REM Usage: init-postgres.bat <db_name> <username> <password> <schema_name> [container_name] [image_name]

if "%~1"=="" goto :usage
if "%~2"=="" goto :usage
if "%~3"=="" goto :usage
if "%~4"=="" goto :usage

set "DB_NAME=%~1"
set "PG_USER=%~2"
set "PG_PASSWORD=%~3"
set "SCHEMA_NAME=%~4"
set "CONTAINER_NAME=%~5"
set "IMAGE_NAME=%~6"

if "%CONTAINER_NAME%"=="" set "CONTAINER_NAME=postgres-payment-orders"
if "%IMAGE_NAME%"=="" set "IMAGE_NAME=postgres:latest"

REM Validate identifier-like parameters (letters, numbers, underscore only)
call :validate_identifier "%DB_NAME%" "Database name" || exit /b 1
call :validate_identifier "%PG_USER%" "Username" || exit /b 1
call :validate_identifier "%SCHEMA_NAME%" "Schema name" || exit /b 1

set "SCRIPT_DIR=%~dp0"
set "SCHEMA_PATH=%SCRIPT_DIR%init-schema.sql"
set "TABLES_PATH=%SCRIPT_DIR%init-tables.sql"

echo ==========================================
echo PostgreSQL Docker Setup
echo ==========================================
echo Database Name: %DB_NAME%
echo Username: %PG_USER%
echo Schema Name: %SCHEMA_NAME%
echo Container Name: %CONTAINER_NAME%
echo Image: %IMAGE_NAME%
echo ==========================================

echo.
echo [1/5] Preparing init scripts...
set "TMP_DIR=%TEMP%\pg-init-%RANDOM%"
if not exist "%TMP_DIR%" mkdir "%TMP_DIR%"
set "GEN_SCHEMA_PATH=%TMP_DIR%\init-schema.sql"
set "GEN_TABLES_PATH=%TMP_DIR%\init-tables.sql"

powershell -NoProfile -Command "(Get-Content -Raw '%SCHEMA_PATH%') -replace '__DB_NAME__','%DB_NAME%' -replace '__SCHEMA_NAME__','%SCHEMA_NAME%' -replace '__OWNER__','%PG_USER%' | Set-Content -Encoding ASCII '%GEN_SCHEMA_PATH%'"
if errorlevel 1 (
    echo Error: Failed to prepare init-schema.sql
    exit /b 1
)

powershell -NoProfile -Command "(Get-Content -Raw '%TABLES_PATH%') -replace '__SCHEMA_NAME__','%SCHEMA_NAME%' | Set-Content -Encoding ASCII '%GEN_TABLES_PATH%'"
if errorlevel 1 (
    echo Error: Failed to prepare init-tables.sql
    exit /b 1
)

echo.
echo [2/5] Pulling PostgreSQL image...
docker pull %IMAGE_NAME%
if errorlevel 1 (
    echo Error: Failed to pull Docker image
    exit /b 1
)

echo.
echo [3/5] Cleaning up existing container...
docker stop %CONTAINER_NAME% >nul 2>&1
docker rm %CONTAINER_NAME% >nul 2>&1

echo.
echo [4/5] Starting PostgreSQL container...
docker run -d --name %CONTAINER_NAME% ^
    -e POSTGRES_DB=%DB_NAME% ^
    -e POSTGRES_USER=%PG_USER% ^
    -e POSTGRES_PASSWORD=%PG_PASSWORD% ^
    -p 5432:5432 ^
    -v "%GEN_SCHEMA_PATH%:/docker-entrypoint-initdb.d/01-init-schema.sql" ^
    -v "%GEN_TABLES_PATH%:/docker-entrypoint-initdb.d/02-init-tables.sql" ^
    %IMAGE_NAME%

if errorlevel 1 (
    echo Error: Failed to start Docker container
    exit /b 1
)

echo.
echo [5/5] Waiting for PostgreSQL to be ready...
set /a RETRIES=0
set /a MAX_RETRIES=30

:wait_loop
if %RETRIES% GEQ %MAX_RETRIES% goto :timeout

docker exec %CONTAINER_NAME% pg_isready -U %PG_USER% >nul 2>&1
if %ERRORLEVEL%==0 goto :ready

echo   Waiting... (attempt %RETRIES%/%MAX_RETRIES%)
set /a RETRIES+=1

powershell -NoProfile -Command "Start-Sleep -Seconds 2" >nul

goto :wait_loop

:timeout
echo Error: PostgreSQL failed to start within timeout
docker logs %CONTAINER_NAME%
exit /b 1

:ready
echo PostgreSQL is ready!

echo.
echo Initialization scripts executed during container setup.

echo.
echo ==========================================
echo PostgreSQL setup completed successfully!
echo ==========================================
echo.
echo Connection details:
echo   Host: localhost
echo   Port: 5432
echo   Database: %DB_NAME%
echo   Username: %PG_USER%
echo   Password: (as provided)
echo   Schema: %SCHEMA_NAME%
echo.
echo To access the container:
echo   docker exec -it %CONTAINER_NAME% psql -U %PG_USER% -d %DB_NAME%
echo.
echo To stop the container:
echo   docker stop %CONTAINER_NAME%
echo.
echo To remove the container:
echo   docker rm %CONTAINER_NAME%
echo ==========================================

exit /b 0

:validate_identifier
set "_VALUE=%~1"
set "_LABEL=%~2"
echo %_VALUE%| findstr /r "^[A-Za-z0-9_][A-Za-z0-9_]*$" >nul
if errorlevel 1 (
    echo Error: %_LABEL% contains invalid characters. Use only letters, numbers, and underscore.
    exit /b 1
)
exit /b 0

:usage
echo Usage: init-postgres.bat ^<db_name^> ^<username^> ^<password^> ^<schema_name^> [container_name] [image_name]
echo Example: init-postgres.bat payment_orders_db admin mypassword miEsquema
exit /b 1
