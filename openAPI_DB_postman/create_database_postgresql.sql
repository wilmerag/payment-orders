-- ============================================================
-- Script de Creacion de Base de Datos PostgreSQL
-- Generado desde: openapi.yaml
-- Fecha: 2026-02-25
-- ============================================================

-- IMPORTANTE:
-- Para poder eliminar y crear la base de datos, conectese a otra BD (por ejemplo, postgres).

-- Eliminar base de datos si existe
DROP DATABASE IF EXISTS payment_orders_db;

-- Crear base de datos
CREATE DATABASE payment_orders_db
    ENCODING 'UTF8';

-- Conectarse a la base de datos
\c payment_orders_db

-- ============================================================
-- Tabla: payment_orders
-- Descripcion: Almacena las ordenes de pago del sistema
-- ============================================================

-- Eliminar tabla si existe
DROP TABLE IF EXISTS payment_orders;

-- Crear tabla de ordenes de pago
CREATE TABLE payment_orders (
    -- Identificador unico de la orden de pago (clave primaria)
    payment_order_id VARCHAR(50) NOT NULL PRIMARY KEY,

    -- Identificador externo proporcionado por el cliente
    external_id VARCHAR(100) NOT NULL,

    -- IBAN del deudor (quien realiza el pago)
    debtor_iban VARCHAR(34) NOT NULL,

    -- IBAN del acreedor (quien recibe el pago)
    creditor_iban VARCHAR(34) NOT NULL,

    -- Monto del pago
    amount NUMERIC(15, 2) NOT NULL,

    -- Moneda del pago (ISO 4217)
    currency VARCHAR(3) NOT NULL,

    -- Informacion de remesa / concepto del pago
    remittance_info VARCHAR(500),

    -- Fecha solicitada de ejecucion del pago
    requested_execution_date DATE NOT NULL,

    -- Estado de la orden de pago (PENDING, SETTLED, FAILED, etc.)
    status VARCHAR(50) NOT NULL,

    -- Fecha y hora de la ultima actualizacion
    last_update TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Fecha y hora de creacion del registro
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indices para mejorar busquedas
CREATE INDEX idx_payment_orders_external_id ON payment_orders (external_id);
CREATE INDEX idx_payment_orders_status ON payment_orders (status);
CREATE INDEX idx_payment_orders_requested_execution_date ON payment_orders (requested_execution_date);
CREATE INDEX idx_payment_orders_created_at ON payment_orders (created_at);

-- ============================================================
-- Tabla: idempotency_records
-- Descripcion: Almacena registros de idempotencia para prevenir duplicados
-- ============================================================

-- Eliminar tabla si existe
DROP TABLE IF EXISTS idempotency_records;

-- Crear tabla de registros de idempotencia
CREATE TABLE idempotency_records (
    -- Clave de idempotencia proporcionada por el cliente (clave primaria)
    idempotency_key VARCHAR(255) NOT NULL PRIMARY KEY,

    -- ID de la orden de pago asociada
    payment_order_id VARCHAR(50) NOT NULL,

    -- Hash del cuerpo de la solicitud para detectar conflictos
    request_hash VARCHAR(500) NOT NULL,

    -- Fecha y hora de creacion del registro
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Fecha y hora de expiracion del registro
    expires_at TIMESTAMP NOT NULL
);

-- Indices para mejorar busquedas y limpieza de registros expirados
CREATE INDEX idx_idempotency_records_expires_at ON idempotency_records (expires_at);
CREATE INDEX idx_idempotency_records_payment_order_id ON idempotency_records (payment_order_id);

-- ============================================================
-- Fin del Script
-- ============================================================
