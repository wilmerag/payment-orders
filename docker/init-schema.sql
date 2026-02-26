-- Create database and schema with placeholders replaced by init-postgres.bat
-- Placeholders: __DB_NAME__, __SCHEMA_NAME__, __OWNER__
DO $$
BEGIN
	IF NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = '__DB_NAME__') THEN
		EXECUTE format('CREATE DATABASE %I', '__DB_NAME__');
	END IF;
END $$;

CREATE SCHEMA IF NOT EXISTS "__SCHEMA_NAME__" AUTHORIZATION "__OWNER__";
