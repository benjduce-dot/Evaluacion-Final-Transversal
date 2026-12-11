package cl.duoc.brisamarina.model;

import java.time.LocalDate;

public abstract class Reserva {
    private String codigo;
    private Huesped huesped;
    private LocalDate fechaIngreso;
    private int noches;
    private int cantidadHuespedes;
    private EstadoReserva estado;

    public Reserva(String codigo, Huesped huesped, LocalDate fechaIngreso,
                   int noches, int cantidadHuespedes, EstadoReserva estado) {
        this.codigo = codigo;
        this.huesped = huesped;
        this.fechaIngreso = fechaIngreso;
        this.noches = noches;
        this.cantidadHuespedes = cantidadHuespedes;
        this.estado = estado;
    }

    public abstract String getTipo();

    public abstract double calcularCosto();

    public double calcularCosto(double descuentoPorcentaje) {
        double total = calcularCosto();
        if (descuentoPorcentaje > 0 && descuentoPorcentaje < 100) {
            return total - (total * descuentoPorcentaje / 100.0);
        }
        return total;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public Huesped getHuesped() { return huesped; }
    public void setHuesped(Huesped huesped) { this.huesped = huesped; }

    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }

    public int getNoches() { return noches; }
    public void setNoches(int noches) { this.noches = noches; }

    public int getCantidadHuespedes() { return cantidadHuespedes; }
    public void setCantidadHuespedes(int cantidadHuespedes) { this.cantidadHuespedes = cantidadHuespedes; }

    public EstadoReserva getEstado() { return estado; }
    public void setEstado(EstadoReserva estado) { this.estado = estado; }
}
