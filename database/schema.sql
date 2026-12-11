CREATE DATABASE IF NOT EXISTS hostal_brisa_marina
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hostal_brisa_marina;

CREATE TABLE IF NOT EXISTS huesped (
    id_huesped INT AUTO_INCREMENT PRIMARY KEY,
    documento VARCHAR(20) NOT NULL UNIQUE,
    nombre_completo VARCHAR(120) NOT NULL,
    correo VARCHAR(120) NOT NULL
);

CREATE TABLE IF NOT EXISTS reserva (
    codigo VARCHAR(9) PRIMARY KEY,
    id_huesped INT NOT NULL,
    tipo_habitacion VARCHAR(15) NOT NULL,
    fecha_ingreso DATE NOT NULL,
    noches INT NOT NULL,
    cantidad_huespedes INT NOT NULL,
    estado VARCHAR(15) NOT NULL DEFAULT 'CONFIRMADA',
    tipo_cama VARCHAR(20) NULL,
    escritorio BOOLEAN NULL,
    configuracion_camas VARCHAR(30) NULL,
    vista VARCHAR(20) NULL,
    jacuzzi BOOLEAN NULL,
    desayuno BOOLEAN NULL,
    CONSTRAINT fk_reserva_huesped FOREIGN KEY (id_huesped)
        REFERENCES huesped(id_huesped)
);

INSERT INTO huesped (documento, nombre_completo, correo) VALUES
('18452319-4', 'Camila Rojas Muñoz', 'camila.rojas@correo.cl'),
('16983412-K', 'Matías Soto Paredes', 'matias.soto@correo.cl'),
('P-8841209',  'Laura Fernández Díaz', 'laura.fernandez@correo.cl');

INSERT INTO reserva (codigo, id_huesped, tipo_habitacion, fecha_ingreso, noches, cantidad_huespedes, estado, tipo_cama, escritorio, configuracion_camas, vista, jacuzzi, desayuno) VALUES
('RSV000101', 1, 'INDIVIDUAL', '2026-12-10', 3, 1, 'CONFIRMADA', '1,5 plazas', TRUE,  NULL, NULL, NULL, NULL),
('RSV000102', 2, 'DOBLE',      '2026-12-09', 4, 2, 'CHECK_IN',   NULL, NULL, 'matrimonial', 'mar', NULL, NULL),
('RSV000103', 3, 'SUITE',      '2026-12-05', 2, 3, 'CHECK_OUT',  NULL, NULL, NULL, NULL, TRUE, TRUE),
('RSV000104', 1, 'DOBLE',      '2026-12-01', 5, 2, 'FACTURADA',  NULL, NULL, 'dos individuales', 'jardín', NULL, NULL);
