package cl.duoc.brisamarina.repository;

import cl.duoc.brisamarina.dao.*;
import cl.duoc.brisamarina.model.*;
import java.util.ArrayList;
import java.util.List;

public class ReservaRepository {

    private final ReservaDAO reservaDAO;
    private final HuespedDAO huespedDAO;
    private final List<Reserva> reservasEnMemoria;

    public ReservaRepository() {
        this.reservaDAO = new ReservaDAOImpl();
        this.huespedDAO = new HuespedDAOImpl();
        this.reservasEnMemoria = new ArrayList<>();
    }

    public List<Reserva> listarReservas() throws PersistenciaException {
        reservasEnMemoria.clear();
        reservasEnMemoria.addAll(reservaDAO.obtenerTodos());
        return reservasEnMemoria;
    }

    public List<Huesped> listarHuespedes() throws PersistenciaException {
        return huespedDAO.obtenerTodos();
    }

    public Huesped guardarOSacarHuesped(Huesped huesped) throws PersistenciaException {
        Huesped existente = huespedDAO.buscarPorDocumento(huesped.getDocumento());
        if (existente != null) {
            return existente;
        }
        huespedDAO.insertar(huesped);
        return huesped;
    }

    public void guardarNueva(Reserva reserva) throws PersistenciaException {
        if (reservaDAO.existeCodigo(reserva.getCodigo())) {
            throw new PersistenciaException("El código " + reserva.getCodigo() + " ya existe.");
        }
        reserva.setEstado(EstadoReserva.CONFIRMADA);
        reservaDAO.insertar(reserva);
        reservasEnMemoria.add(reserva);
    }

    public void actualizar(Reserva reserva, EstadoReserva estadoOriginal) throws PersistenciaException {
        if (!estadoOriginal.puedeEditarOEliminar()) {
            throw new PersistenciaException("Una reserva Facturada no se puede editar.");
        }
        if (reserva.getEstado() != estadoOriginal && reserva.getEstado() != estadoOriginal.siguiente()) {
            throw new PersistenciaException("Solo puede avanzar al estado siguiente: " + estadoOriginal.siguiente());
        }
        reservaDAO.actualizar(reserva);
    }

    public void eliminar(Reserva reserva) throws PersistenciaException {
        if (!reserva.getEstado().puedeEditarOEliminar()) {
            throw new PersistenciaException("Una reserva Facturada no se puede eliminar.");
        }
        reservaDAO.eliminar(reserva.getCodigo());
        reservasEnMemoria.remove(reserva);
    }
}
