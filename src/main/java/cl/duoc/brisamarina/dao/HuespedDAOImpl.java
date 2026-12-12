package cl.duoc.brisamarina.dao;

import cl.duoc.brisamarina.conexion.ConexionBD;
import cl.duoc.brisamarina.model.Huesped;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HuespedDAOImpl implements HuespedDAO {

    @Override
    public List<Huesped> obtenerTodos() throws PersistenciaException {
        List<Huesped> lista = new ArrayList<>();
        String sql = "SELECT id_huesped, documento, nombre_completo, correo FROM huesped ORDER BY nombre_completo";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Huesped(
                        rs.getInt("id_huesped"),
                        rs.getString("documento"),
                        rs.getString("nombre_completo"),
                        rs.getString("correo")
                ));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los huéspedes.", e);
        }
        return lista;
    }

    @Override
    public Huesped buscarPorDocumento(String documento) throws PersistenciaException {
        String sql = "SELECT id_huesped, documento, nombre_completo, correo FROM huesped WHERE documento = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, documento);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Huesped(
                            rs.getInt("id_huesped"),
                            rs.getString("documento"),
                            rs.getString("nombre_completo"),
                            rs.getString("correo")
                    );
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar huésped por documento.", e);
        }
        return null;
    }

    @Override
    public void insertar(Huesped huesped) throws PersistenciaException {
        String sql = "INSERT INTO huesped (documento, nombre_completo, correo) VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, huesped.getDocumento());
            ps.setString(2, huesped.getNombreCompleto());
            ps.setString(3, huesped.getCorreo());
            int filas = ps.executeUpdate();

            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        huesped.setIdHuesped(keys.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el huésped.", e);
        }
    }
}
