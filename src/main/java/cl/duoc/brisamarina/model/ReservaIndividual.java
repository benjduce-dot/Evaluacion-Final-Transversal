package cl.duoc.brisamarina.model;

import java.time.LocalDate;

public class ReservaIndividual extends Reserva {
    private String tipoCama;
    private boolean escritorio;

    public ReservaIndividual(String codigo, Huesped huesped, LocalDate fechaIngreso,
                             int noches, int cantidadHuespedes, EstadoReserva estado,
                             String tipoCama, boolean escritorio) {
        super(codigo, huesped, fechaIngreso, noches, cantidadHuespedes, estado);
        this.tipoCama = tipoCama;
        this.escritorio = escritorio;
    }

    @Override
    public String getTipo() {
        return "Individual";
    }

    @Override
    public double calcularCosto() {
        double valorNoche = 28000;
        if ("1,5 plazas".equalsIgnoreCase(tipoCama)) {
            valorNoche += 3000;
        }
        return getNoches() * valorNoche;
    }

    public String getTipoCama() { return tipoCama; }
    public void setTipoCama(String tipoCama) { this.tipoCama = tipoCama; }

    public boolean isEscritorio() { return escritorio; }
    public void setEscritorio(boolean escritorio) { this.escritorio = escritorio; }
}
