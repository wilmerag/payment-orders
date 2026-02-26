@echo off
REM Script para inicializar la base de datos PostgreSQL en Windows

set DB_NAME=postgres
set DB_USER=postgres
set DB_SCHEMA=paymentorder

echo Initializing database: %DB_NAME% with schema: %DB_SCHEMA%

REM Crear archivo temporal con el schema procesado
powershell -Command "(Get-Content docker\init-schema.sql) -replace '__DB_NAME__', '%DB_NAME%' -replace '__SCHEMA_NAME__', '%DB_SCHEMA%' -replace '__OWNER__', '%DB_USER%' | Set-Content docker\temp-init-schema.sql"

REM Crear archivo temporal con las tablas procesadas
powershell -Command "(Get-Content docker\init-tables.sql) -replace '__SCHEMA_NAME__', '%DB_SCHEMA%' | Set-Content docker\temp-init-tables.sql"

echo Database initialization scripts prepared successfully!
