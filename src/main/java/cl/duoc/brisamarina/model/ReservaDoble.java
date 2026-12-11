package cl.duoc.brisamarina.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservaDoble extends Reserva implements ConServicioPremium {
    private String configuracionCamas;
    private String vista;

    public ReservaDoble(String codigo, Huesped huesped, LocalDate fechaIngreso,
                        int noches, int cantidadHuespedes, EstadoReserva estado,
                        String configuracionCamas, String vista) {
        super(codigo, huesped, fechaIngreso, noches, cantidadHuespedes, estado);
        this.configuracionCamas = configuracionCamas;
        this.vista = vista;
    }

    @Override
    public String getTipo() {
        return "Doble";
    }

    @Override
    public double calcularCosto() {
        double valorNoche = 45000;
        if ("mar".equalsIgnoreCase(vista)) {
            valorNoche += 8000;
        }
        return getNoches() * valorNoche;
    }

    @Override
    public List<String> serviciosIncluidos() {
        List<String> lista = new ArrayList<>();
        lista.add("Camas: " + configuracionCamas);
        lista.add("Vista al " + vista);
        return lista;
    }

    public String getConfiguracionCamas() { return configuracionCamas; }
    public void setConfiguracionCamas(String configuracionCamas) { this.configuracionCamas = configuracionCamas; }

    public String getVista() { return vista; }
    public void setVista(String vista) { this.vista = vista; }
}
