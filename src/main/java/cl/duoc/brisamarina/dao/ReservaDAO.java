package cl.duoc.brisamarina.dao;

import cl.duoc.brisamarina.model.Reserva;
import java.util.List;

public interface ReservaDAO {
    List<Reserva> obtenerTodos() throws PersistenciaException;
    boolean existeCodigo(String codigo) throws PersistenciaException;
    void insertar(Reserva reserva) throws PersistenciaException;
    void actualizar(Reserva reserva) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
