# Modelo Entidad-Relación (MER) - Hostal Brisa Marina

## Tablas (3FN)
1. Huesped: `id_huesped` (PK), `documento` (UNIQUE), `nombre_completo`, `correo`.
2. Reserva: `codigo` (PK), `id_huesped` (FK -> HUESPED), `tipo_habitacion`, `fecha_ingreso`, `noches`, `cantidad_huespedes`, `estado`, y atributos propios por tipo (`tipo_cama`, `escritorio`, `configuracion_camas`, `vista`, `jacuzzi`, `desayuno`).

## Relación
- Un huesped puede tener muchas reservas (1 a N).
- Una reserva pertenece a un huesped.
