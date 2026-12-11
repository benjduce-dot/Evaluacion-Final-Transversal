package cl.duoc.brisamarina.model;

public class Huesped {
    private int idHuesped;
    private String documento;
    private String nombreCompleto;
    private String correo;

    public Huesped(int idHuesped, String documento, String nombreCompleto, String correo) {
        this.idHuesped = idHuesped;
        this.documento = documento;
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
    }

    public Huesped(String documento, String nombreCompleto, String correo) {
        this(0, documento, nombreCompleto, correo);
    }

    public int getIdHuesped() { return idHuesped; }
    public void setIdHuesped(int idHuesped) { this.idHuesped = idHuesped; }

    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    @Override
    public String toString() {
        return nombreCompleto + " (" + documento + ")";
    }
}
