# Modelo Entidad-Relación (MER) - Hostal Brisa Marina

## Tablas (3FN)
1. **HUESPED**: `id_huesped` (PK), `documento` (UNIQUE), `nombre_completo`, `correo`.
2. **RESERVA**: `codigo` (PK), `id_huesped` (FK -> HUESPED), `tipo_habitacion`, `fecha_ingreso`, `noches`, `cantidad_huespedes`, `estado`, y atributos propios por tipo (`tipo_cama`, `escritorio`, `configuracion_camas`, `vista`, `jacuzzi`, `desayuno`).

## Relación
- Un **HUESPED** puede tener **muchas RESERVAS** (1 a N).
- Una **RESERVA** pertenece a **un HUESPED**.
