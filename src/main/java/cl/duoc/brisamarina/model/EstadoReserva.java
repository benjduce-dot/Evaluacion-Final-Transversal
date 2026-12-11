package cl.duoc.brisamarina.model;

public enum EstadoReserva {
    CONFIRMADA("Confirmada"),
    CHECK_IN("Check-in"),
    CHECK_OUT("Check-out"),
    FACTURADA("Facturada");

    private final String texto;

    EstadoReserva(String texto) {
        this.texto = texto;
    }

    public EstadoReserva siguiente() {
        if (this == CONFIRMADA) return CHECK_IN;
        if (this == CHECK_IN) return CHECK_OUT;
        if (this == CHECK_OUT) return FACTURADA;
        return null;
    }

    public boolean puedeEditarOEliminar() {
        return this != FACTURADA;
    }

    @Override
    public String toString() {
        return texto;
    }
}
