package cl.duoc.brisamarina.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservaSuite extends Reserva implements ConServicioPremium {
    private boolean jacuzzi;
    private boolean desayuno;

    public ReservaSuite(String codigo, Huesped huesped, LocalDate fechaIngreso,
                        int noches, int cantidadHuespedes, EstadoReserva estado,
                        boolean jacuzzi, boolean desayuno) {
        super(codigo, huesped, fechaIngreso, noches, cantidadHuespedes, estado);
        this.jacuzzi = jacuzzi;
        this.desayuno = desayuno;
    }

    @Override
    public String getTipo() {
        return "Suite";
    }

    @Override
    public double calcularCosto() {
        double valorNoche = 80000;
        if (jacuzzi) {
            valorNoche += 15000;
        }
        if (desayuno) {
            valorNoche += 6000 * getCantidadHuespedes();
        }
        return getNoches() * valorNoche;
    }

    @Override
    public List<String> serviciosIncluidos() {
        List<String> lista = new ArrayList<>();
        lista.add("Habitación Suite");
        if (jacuzzi) lista.add("Jacuzzi privado");
        if (desayuno) lista.add("Desayuno en la habitación");
        return lista;
    }

    public boolean isJacuzzi() { return jacuzzi; }
    public void setJacuzzi(boolean jacuzzi) { this.jacuzzi = jacuzzi; }

    public boolean isDesayuno() { return desayuno; }
    public void setDesayuno(boolean desayuno) { this.desayuno = desayuno; }
}
