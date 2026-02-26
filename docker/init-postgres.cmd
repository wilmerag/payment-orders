@echo off
REM Script para ejecutar init-postgres.sh desde Windows
REM Este script detecta si está disponible bash/WSL y ejecuta el script de inicialización

setlocal enabledelayedexpansion

if "%~1"=="" (
    echo.
    echo Uso: init-postgres.cmd [opciones]
    echo.
    echo Opciones:
    echo   db_name          Nombre de la base de datos (default: postgres^)
    echo   db_user          Usuario de PostgreSQL (default: postgres^)
    echo   db_password      Contraseña (default: postgres^)
    echo   db_schema        Nombre del esquema (default: paymentorder^)
    echo   container_name   Nombre del contenedor (default: postgres-payment-orders^)
    echo   image_name       Imagen de Docker (default: postgres:latest^)
    echo.
    echo Ejemplo:
    echo   init-postgres.cmd postgres postgres postgres paymentorder
    echo.
    exit /b 1
)

REM Buscar bash en WSL o Git Bash
set "BASH_CMD="

REM Intentar WSL
where bash.exe >nul 2>&1
if !errorlevel! equ 0 (
    set "BASH_CMD=bash.exe"
    goto :found_bash
)

REM Intentar Git Bash
if exist "C:\Program Files\Git\bin\bash.exe" (
    set "BASH_CMD=C:\Program Files\Git\bin\bash.exe"
    goto :found_bash
)

if exist "C:\Program Files (x86)\Git\bin\bash.exe" (
    set "BASH_CMD=C:\Program Files (x86)\Git\bin\bash.exe"
    goto :found_bash
)

echo Error: No se encontro bash (WSL o Git Bash)
echo Instala WSL o Git Bash para usar este script
exit /b 1

:found_bash
REM Convertir la ruta de Windows a formato WSL/Unix
for /f "delims=" %%i in ('cd') do set "CURRENT_DIR=%%i"
set "CURRENT_DIR=%CURRENT_DIR:\=/%"
set "CURRENT_DIR=/mnt/%CURRENT_DIR:~0,1%%CURRENT_DIR:~2%"

REM Ejecutar el script bash
%BASH_CMD% -c "cd '%CURRENT_DIR%' && bash docker/init-postgres.sh %*"

exit /b %errorlevel%
