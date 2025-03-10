# Módulo 3 – Optimización de Base de Datos

## Consulta problemática

```sql
SELECT o.order_id, o.order_date, c.customer_name, o.total_amount
FROM orders o
JOIN customers c ON o.customer_id = c.customer_id
WHERE c.country = 'México';
```

**Contexto:** `orders` tiene 10 millones de registros, `customers` tiene 500,000 registros. La consulta es lenta porque probablemente está haciendo full table scan en ambas tablas.

---

## Estrategia 1: Índices Compuestos

La optimización más directa es agregar índices sobre las columnas usadas en el `WHERE` y el `JOIN`:

```sql
-- Índice en customers para filtrar por país
CREATE INDEX idx_customers_country ON customers (country);

-- Índice en orders para el JOIN
CREATE INDEX idx_orders_customer_id ON orders (customer_id);

-- Índice compuesto en customers si se necesitan las columnas de SELECT
CREATE INDEX idx_customers_country_name ON customers (country, customer_name, customer_id);
```

**Por qué funciona:** Sin el índice en `customers.country`, el motor hace full scan de 500K filas para encontrar los de México. Con el índice, localiza directamente ese subconjunto (~5-10% del total según distribución). El índice en `orders.customer_id` optimiza el JOIN evitando full scan de 10M registros.

**Impacto esperado:** Reducción del tiempo de ejecución de minutos a milisegundos para el filtro inicial.

---

## Estrategia 2: Particionado de Tablas (Table Partitioning)

```sql
-- Particionar orders por rango de fechas (si los filtros temporales son frecuentes)
CREATE TABLE orders (
    order_id BIGINT,
    order_date DATE,
    customer_id BIGINT,
    total_amount DECIMAL(15,2)
) PARTITION BY RANGE (order_date);

CREATE TABLE orders_2024 PARTITION OF orders
    FOR VALUES FROM ('2024-01-01') TO ('2025-01-01');

CREATE TABLE orders_2025 PARTITION OF orders
    FOR VALUES FROM ('2025-01-01') TO ('2026-01-01');

-- Alternativamente, particionar customers por country si el filtro es muy frecuente
CREATE TABLE customers PARTITION BY LIST (country);
CREATE TABLE customers_mexico PARTITION OF customers FOR VALUES IN ('México');
```

**Por qué funciona:** Con partition pruning, el motor descarta automáticamente las particiones que no aplican al filtro, reduciendo los datos escaneados de 10M a solo las filas del periodo relevante. Para `customers`, tener una partición por país hace que la búsqueda de clientes mexicanos sea sobre ~25K registros en lugar de 500K.

---

## Estrategia 3: Materializar Resultados con Vista Materializada

```sql
-- Vista materializada con los datos precalculados
CREATE MATERIALIZED VIEW mv_orders_mexico AS
SELECT
    o.order_id,
    o.order_date,
    c.customer_name,
    o.total_amount
FROM orders o
JOIN customers c ON o.customer_id = c.customer_id
WHERE c.country = 'México'
WITH DATA;

-- Índice sobre la vista materializada
CREATE INDEX idx_mv_orders_mexico_date ON mv_orders_mexico (order_date);

-- Refrescar periódicamente (ej: cada hora o mediante trigger)
REFRESH MATERIALIZED VIEW CONCURRENTLY mv_orders_mexico;
```

**Por qué funciona:** Si la consulta se ejecuta con mucha frecuencia (reporting, dashboards), pre-calcular y almacenar el resultado evita repetir el JOIN costoso en cada ejecución. El `REFRESH CONCURRENTLY` permite actualizar la vista sin bloquear las lecturas. Ideal cuando la consistencia eventual es aceptable (datos de reporte con ligero retraso).

**Cuándo usar:** Cuando los datos no necesitan ser en tiempo real, como reportes diarios o dashboards que toleren datos con 5-60 minutos de retraso.

---

## Resumen comparativo

| Estrategia | Complejidad | Impacto | Cuándo aplicar |
|-----------|-------------|---------|----------------|
| Índices | Baja | Alto | Siempre como primer paso |
| Particionado | Media | Muy alto | Tablas > 1M rows con filtros de rango |
| Vista materializada | Media | Alto | Consultas frecuentes de lectura, tolerancia eventual |
