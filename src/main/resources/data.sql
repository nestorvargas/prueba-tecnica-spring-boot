-- Pólizas de prueba
INSERT INTO polizas (tipo, estado, periodo_vigencia_meses, canon_mensual, prima, fecha_inicio, fecha_fin)
VALUES ('INDIVIDUAL', 'ACTIVA',  12, 1500000.00, 18000000.00, '2025-01-01', '2025-12-31');

INSERT INTO polizas (tipo, estado, periodo_vigencia_meses, canon_mensual, prima, fecha_inicio, fecha_fin)
VALUES ('INDIVIDUAL', 'CANCELADA', 6, 900000.00, 5400000.00, '2024-06-01', '2024-11-30');

INSERT INTO polizas (tipo, estado, periodo_vigencia_meses, canon_mensual, prima, fecha_inicio, fecha_fin)
VALUES ('COLECTIVA', 'ACTIVA', 12, 2000000.00, 24000000.00, '2025-01-01', '2025-12-31');

-- Riesgo de la póliza individual (id=1)
INSERT INTO riesgos (poliza_id, descripcion, valor_asegurado, estado)
VALUES (1, 'Inmueble apto 101 - Edificio Central', 150000000.00, 'ACTIVO');

-- Riesgos de la póliza colectiva (id=3)
INSERT INTO riesgos (poliza_id, descripcion, valor_asegurado, estado)
VALUES (3, 'Local comercial 201 - Centro Comercial Norte', 200000000.00, 'ACTIVO');

INSERT INTO riesgos (poliza_id, descripcion, valor_asegurado, estado)
VALUES (3, 'Bodega industrial zona franca - Lote 5', 350000000.00, 'ACTIVO');