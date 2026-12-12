package cl.duoc.brisamarina.dao;

import cl.duoc.brisamarina.conexion.ConexionBD;
import cl.duoc.brisamarina.model.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAOImpl implements ReservaDAO {

    @Override
    public List<Reserva> obtenerTodos() throws PersistenciaException {
        List<Reserva> lista = new ArrayList<>();
        String sql = "SELECT r.*, h.documento, h.nombre_completo, h.correo "
                + "FROM reserva r INNER JOIN huesped h ON r.id_huesped = h.id_huesped "
                + "ORDER BY r.codigo ASC";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(crearReservaDesdeFila(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las reservas.", e);
        }
        return lista;
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT codigo FROM reserva WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar el código.", e);
        }
    }

    @Override
    public void insertar(Reserva r) throws PersistenciaException {
        String sql = "INSERT INTO reserva (codigo, id_huesped, tipo_habitacion, fecha_ingreso, "
                + "noches, cantidad_huespedes, estado, tipo_cama, escritorio, configuracion_camas, vista, jacuzzi, desayuno) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, r.getCodigo());
            cargarDatos(ps, r, 2);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se insertó la reserva.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar la reserva.", e);
        }
    }

    @Override
    public void actualizar(Reserva r) throws PersistenciaException {
        String sql = "UPDATE reserva SET id_huesped = ?, tipo_habitacion = ?, fecha_ingreso = ?, "
                + "noches = ?, cantidad_huespedes = ?, estado = ?, tipo_cama = ?, escritorio = ?, "
                + "configuracion_camas = ?, vista = ?, jacuzzi = ?, desayuno = ? WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            cargarDatos(ps, r, 1);
            ps.setString(13, r.getCodigo());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró la reserva para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la reserva.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM reserva WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró la reserva para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la reserva.", e);
        }
    }

    private void cargarDatos(PreparedStatement ps, Reserva r, int pos) throws SQLException {
        ps.setInt(pos, r.getHuesped().getIdHuesped());
        ps.setString(pos + 1, r.getTipo().toUpperCase());
        ps.setDate(pos + 2, Date.valueOf(r.getFechaIngreso()));
        ps.setInt(pos + 3, r.getNoches());
        ps.setInt(pos + 4, r.getCantidadHuespedes());
        ps.setString(pos + 5, r.getEstado().name());

        if (r instanceof ReservaIndividual) {
            ReservaIndividual ind = (ReservaIndividual) r;
            ps.setString(pos + 6, ind.getTipoCama());
            ps.setBoolean(pos + 7, ind.isEscritorio());
            ps.setNull(pos + 8, Types.VARCHAR);
            ps.setNull(pos + 9, Types.VARCHAR);
            ps.setNull(pos + 10, Types.BOOLEAN);
            ps.setNull(pos + 11, Types.BOOLEAN);
        } else if (r instanceof ReservaDoble) {
            ReservaDoble dob = (ReservaDoble) r;
            ps.setNull(pos + 6, Types.VARCHAR);
            ps.setNull(pos + 7, Types.BOOLEAN);
            ps.setString(pos + 8, dob.getConfiguracionCamas());
            ps.setString(pos + 9, dob.getVista());
            ps.setNull(pos + 10, Types.BOOLEAN);
            ps.setNull(pos + 11, Types.BOOLEAN);
        } else {
            ReservaSuite sui = (ReservaSuite) r;
            ps.setNull(pos + 6, Types.VARCHAR);
            ps.setNull(pos + 7, Types.BOOLEAN);
            ps.setNull(pos + 8, Types.VARCHAR);
            ps.setNull(pos + 9, Types.VARCHAR);
            ps.setBoolean(pos + 10, sui.isJacuzzi());
            ps.setBoolean(pos + 11, sui.isDesayuno());
        }
    }

    private Reserva crearReservaDesdeFila(ResultSet rs) throws SQLException {
        Huesped h = new Huesped(
                rs.getInt("id_huesped"),
                rs.getString("documento"),
                rs.getString("nombre_completo"),
                rs.getString("correo")
        );
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo_habitacion");
        LocalDate fecha = rs.getDate("fecha_ingreso").toLocalDate();
        int noches = rs.getInt("noches");
        int personas = rs.getInt("cantidad_huespedes");
        EstadoReserva estado = EstadoReserva.valueOf(rs.getString("estado"));

        if ("INDIVIDUAL".equals(tipo)) {
            return new ReservaIndividual(codigo, h, fecha, noches, personas, estado,
                    rs.getString("tipo_cama"), rs.getBoolean("escritorio"));
        } else if ("DOBLE".equals(tipo)) {
            return new ReservaDoble(codigo, h, fecha, noches, personas, estado,
                    rs.getString("configuracion_camas"), rs.getString("vista"));
        } else {
            return new ReservaSuite(codigo, h, fecha, noches, personas, estado,
                    rs.getBoolean("jacuzzi"), rs.getBoolean("desayuno"));
        }
    }
}
