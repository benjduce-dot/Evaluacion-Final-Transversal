package cl.duoc.brisamarina.dao;

import cl.duoc.brisamarina.model.Huesped;
import java.util.List;

public interface HuespedDAO {
    List<Huesped> obtenerTodos() throws PersistenciaException;
    Huesped buscarPorDocumento(String documento) throws PersistenciaException;
    void insertar(Huesped huesped) throws PersistenciaException;
}
