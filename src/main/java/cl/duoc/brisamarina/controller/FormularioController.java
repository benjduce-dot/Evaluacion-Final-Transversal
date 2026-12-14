package cl.duoc.brisamarina.controller;

import cl.duoc.brisamarina.dao.PersistenciaException;
import cl.duoc.brisamarina.model.*;
import cl.duoc.brisamarina.repository.ReservaRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;

public class FormularioController {

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private DatePicker dpFecha;
    @FXML private Spinner<Integer> spNoches;
    @FXML private Spinner<Integer> spHuespedes;
    @FXML private ComboBox<EstadoReserva> cmbEstado;

    @FXML private ComboBox<Huesped> cmbHuesped;
    @FXML private CheckBox chkNuevoHuesped;
    @FXML private VBox boxNuevoHuesped;
    @FXML private TextField txtDocumento;
    @FXML private TextField txtNombreHuesped;
    @FXML private TextField txtCorreo;

    @FXML private VBox boxIndividual;
    @FXML private ComboBox<String> cmbTipoCama;
    @FXML private CheckBox chkEscritorio;

    @FXML private VBox boxDoble;
    @FXML private ComboBox<String> cmbConfigCamas;
    @FXML private ComboBox<String> cmbVista;

    @FXML private VBox boxSuite;
    @FXML private CheckBox chkJacuzzi;
    @FXML private CheckBox chkDesayuno;

    @FXML private Label lblError;

    private ReservaRepository repository;
    private Reserva reservaOriginal;
    private boolean guardado = false;

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("Individual", "Doble", "Suite");
        cmbTipoCama.getItems().addAll("1 plaza", "1,5 plazas");
        cmbConfigCamas.getItems().addAll("matrimonial", "dos individuales");
        cmbVista.getItems().addAll("mar", "jardín");

        spNoches.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 30, 1));
        spHuespedes.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 4, 1));
        dpFecha.setValue(LocalDate.now());

        cmbTipo.valueProperty().addListener((obs, o, tipo) -> habilitarCamposPorTipo(tipo));
        chkNuevoHuesped.selectedProperty().addListener((obs, o, esNuevo) -> {
            boxNuevoHuesped.setDisable(!esNuevo);
            cmbHuesped.setDisable(esNuevo);
        });

        boxNuevoHuesped.setDisable(true);
        habilitarCamposPorTipo(null);
    }

    public void cargarDatos(ReservaRepository repository, Reserva reserva) {
        this.repository = repository;
        this.reservaOriginal = reserva;

        try {
            cmbHuesped.getItems().setAll(repository.listarHuespedes());
        } catch (PersistenciaException e) {
            lblError.setText(e.getMessage());
        }

        if (reserva == null) {
            cmbEstado.getItems().setAll(EstadoReserva.CONFIRMADA);
            cmbEstado.setValue(EstadoReserva.CONFIRMADA);
            cmbEstado.setDisable(true);
        } else {
            txtCodigo.setText(reserva.getCodigo());
            txtCodigo.setDisable(true);
            dpFecha.setValue(reserva.getFechaIngreso());
            spNoches.getValueFactory().setValue(reserva.getNoches());
            spHuespedes.getValueFactory().setValue(reserva.getCantidadHuespedes());

            for (Huesped h : cmbHuesped.getItems()) {
                if (h.getIdHuesped() == reserva.getHuesped().getIdHuesped()) {
                    cmbHuesped.setValue(h);
                    break;
                }
            }

            cmbEstado.getItems().clear();
            cmbEstado.getItems().add(reserva.getEstado());
            if (reserva.getEstado().siguiente() != null) {
                cmbEstado.getItems().add(reserva.getEstado().siguiente());
            }
            cmbEstado.setValue(reserva.getEstado());

            if (reserva instanceof ReservaIndividual) {
                ReservaIndividual ind = (ReservaIndividual) reserva;
                cmbTipo.setValue("Individual");
                cmbTipoCama.setValue(ind.getTipoCama());
                chkEscritorio.setSelected(ind.isEscritorio());
            } else if (reserva instanceof ReservaDoble) {
                ReservaDoble dob = (ReservaDoble) reserva;
                cmbTipo.setValue("Doble");
                cmbConfigCamas.setValue(dob.getConfiguracionCamas());
                cmbVista.setValue(dob.getVista());
            } else if (reserva instanceof ReservaSuite) {
                ReservaSuite sui = (ReservaSuite) reserva;
                cmbTipo.setValue("Suite");
                chkJacuzzi.setSelected(sui.isJacuzzi());
                chkDesayuno.setSelected(sui.isDesayuno());
            }
        }
    }

    private void habilitarCamposPorTipo(String tipo) {
        boxIndividual.setDisable(!"Individual".equals(tipo));
        boxDoble.setDisable(!"Doble".equals(tipo));
        boxSuite.setDisable(!"Suite".equals(tipo));
    }

    @FXML
    private void onGuardar() {
        String error = validar();
        if (!error.isEmpty()) {
            lblError.setText(error);
            return;
        }

        try {
            Huesped huesped;
            if (chkNuevoHuesped.isSelected()) {
                Huesped nuevo = new Huesped(
                        txtDocumento.getText().trim(),
                        txtNombreHuesped.getText().trim(),
                        txtCorreo.getText().trim()
                );
                huesped = repository.guardarOSacarHuesped(nuevo);
            } else {
                huesped = cmbHuesped.getValue();
            }

            Reserva r = construirReserva(huesped);
            if (reservaOriginal == null) {
                repository.guardarNueva(r);
            } else {
                repository.actualizar(r, reservaOriginal.getEstado());
            }
            guardado = true;
            cerrar();
        } catch (PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    private String validar() {
        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim().toUpperCase();
        txtCodigo.setText(codigo);

        if (!codigo.matches("^RSV\\d{6}$")) {
            return "El código debe tener formato RSV seguido de 6 números (ej: RSV000123).";
        }
        if (cmbTipo.getValue() == null) {
            return "Seleccione un tipo de habitación.";
        }
        if (dpFecha.getValue() == null) {
            return "Seleccione una fecha de ingreso.";
        }
        if (chkNuevoHuesped.isSelected()) {
            if (txtDocumento.getText().isBlank() || txtNombreHuesped.getText().isBlank() || !txtCorreo.getText().contains("@")) {
                return "Complete documento, nombre y correo válido del nuevo huésped.";
            }
        } else if (cmbHuesped.getValue() == null) {
            return "Seleccione un huésped o marque 'Registrar nuevo'.";
        }
        if ("Individual".equals(cmbTipo.getValue()) && cmbTipoCama.getValue() == null) {
            return "Seleccione el tipo de cama para habitación Individual.";
        }
        if ("Doble".equals(cmbTipo.getValue()) && (cmbConfigCamas.getValue() == null || cmbVista.getValue() == null)) {
            return "Seleccione configuración de camas y vista para habitación Doble.";
        }
        return "";
    }

    private Reserva construirReserva(Huesped huesped) {
        String codigo = txtCodigo.getText().trim();
        LocalDate fecha = dpFecha.getValue();
        int noches = spNoches.getValue();
        int personas = spHuespedes.getValue();
        EstadoReserva estado = cmbEstado.getValue();
        String tipo = cmbTipo.getValue();

        if ("Individual".equals(tipo)) {
            return new ReservaIndividual(codigo, huesped, fecha, noches, personas, estado,
                    cmbTipoCama.getValue(), chkEscritorio.isSelected());
        } else if ("Doble".equals(tipo)) {
            return new ReservaDoble(codigo, huesped, fecha, noches, personas, estado,
                    cmbConfigCamas.getValue(), cmbVista.getValue());
        } else {
            return new ReservaSuite(codigo, huesped, fecha, noches, personas, estado,
                    chkJacuzzi.isSelected(), chkDesayuno.isSelected());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void cerrar() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }
}
