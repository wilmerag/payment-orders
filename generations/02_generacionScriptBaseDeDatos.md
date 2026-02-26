# Payment Orders Database - MySQL Schema

## 📋 Descripción

Este prompt contiene el script de creación de base de datos MySQL para el sistema de órdenes de pago (Payment Orders), generado a partir de la especificación OpenAPI 3.0.3 del servicio **Payment Order API**.

El script proporciona una estructura de base de datos completa y optimizada para almacenar y gestionar órdenes de pago, incluyendo información de deudores, acreedores, montos, estados y fechas de ejecución.

## 🗄️ Esquema de Base de Datos

### Base de Datos: `payment_orders_db`

**Configuración:**
- Character Set: `utf8mb4`
- Collation: `utf8mb4_unicode_ci`

### Tabla: `payment_orders`

Almacena las órdenes de pago del sistema con la siguiente estructura:

| Campo | Tipo | Restricción | Descripción |
|-------|------|-------------|-------------|
| `payment_order_id` | VARCHAR(50) | PRIMARY KEY | Identificador único de la orden de pago |
| `external_id` | VARCHAR(100) | NOT NULL | Identificador externo proporcionado por el cliente |
| `debtor_iban` | VARCHAR(34) | NOT NULL | IBAN del deudor (quien realiza el pago) |
| `creditor_iban` | VARCHAR(34) | NOT NULL | IBAN del acreedor (quien recibe el pago) |
| `amount` | DECIMAL(15,2) | NOT NULL | Monto del pago |
| `currency` | VARCHAR(3) | NOT NULL | Moneda del pago (ISO 4217) |
| `remittance_info` | VARCHAR(500) | NULL | Información de remesa / concepto del pago |
| `requested_execution_date` | DATE | NOT NULL | Fecha solicitada de ejecución del pago |
| `status` | VARCHAR(50) | NOT NULL | Estado de la orden (PENDING, SETTLED, FAILED, etc.) |
| `last_update` | DATETIME | NOT NULL | Fecha y hora de la última actualización |
| `created_at` | DATETIME | NOT NULL | Fecha y hora de creación del registro |

### Índices

El esquema incluye los siguientes índices para optimizar las consultas:

- `idx_external_id`: Búsqueda por identificador externo
- `idx_status`: Filtrado por estado de la orden
- `idx_requested_execution_date`: Búsqueda por fecha de ejecución
- `idx_created_at`: Ordenamiento y filtrado por fecha de creación


## 📊 Casos de Uso

### Mapeo de OpenAPI a Base de Datos

| Endpoint OpenAPI | Operación Base de Datos |
|------------------|-------------------------|
| `POST /payment-orders` | `INSERT INTO payment_orders` |
| `GET /payment-orders/{id}` | `SELECT * FROM payment_orders WHERE payment_order_id = ?` |
| `GET /payment-orders/{id}/status` | `SELECT payment_order_id, status, last_update FROM payment_orders WHERE payment_order_id = ?` |

