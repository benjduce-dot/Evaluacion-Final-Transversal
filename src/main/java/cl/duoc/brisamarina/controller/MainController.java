package cl.duoc.brisamarina.controller;

import cl.duoc.brisamarina.dao.PersistenciaException;
import cl.duoc.brisamarina.model.ConServicioPremium;
import cl.duoc.brisamarina.model.Reserva;
import cl.duoc.brisamarina.repository.ReservaRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Reserva> tblReservas;
    @FXML private TableColumn<Reserva, String> colCodigo;
    @FXML private TableColumn<Reserva, String> colTipo;
    @FXML private TableColumn<Reserva, String> colHuesped;
    @FXML private TableColumn<Reserva, String> colEstado;
    @FXML private TableColumn<Reserva, String> colValor;

    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnComprobante;
    @FXML private Label lblMensaje;

    private final ReservaRepository repository = new ReservaRepository();
    private final ObservableList<Reserva> listaObservable = FXCollections.observableArrayList();
    private FilteredList<Reserva> listaFiltrada;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colHuesped.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getHuesped().toString()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().toString()));
        colValor.setCellValueFactory(d -> new SimpleStringProperty(String.format("$%,.0f", d.getValue().calcularCosto())));

        // Variante I2: estilo de fila según estado
        tblReservas.setRowFactory(tv -> new TableRow<Reserva>() {
            @Override
            protected void updateItem(Reserva item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("estado-confirmada", "estado-checkin", "estado-checkout", "estado-facturada");
                if (item != null && !empty) {
                    switch (item.getEstado()) {
                        case CONFIRMADA: getStyleClass().add("estado-confirmada"); break;
                        case CHECK_IN:   getStyleClass().add("estado-checkin"); break;
                        case CHECK_OUT:  getStyleClass().add("estado-checkout"); break;
                        case FACTURADA:  getStyleClass().add("estado-facturada"); break;
                    }
                }
            }
        });

        listaFiltrada = new FilteredList<>(listaObservable, r -> true);
        txtBuscar.textProperty().addListener((obs, anterior, texto) -> {
            String filtro = texto == null ? "" : texto.toLowerCase().trim();
            listaFiltrada.setPredicate(r -> {
                if (filtro.isEmpty()) return true;
                return r.getCodigo().toLowerCase().contains(filtro)
                        || r.getHuesped().getNombreCompleto().toLowerCase().contains(filtro)
                        || r.getHuesped().getDocumento().toLowerCase().contains(filtro);
            });
        });
        tblReservas.setItems(listaFiltrada);

        // Regla R1: deshabilitar Editar y Eliminar si está Facturada
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        btnComprobante.setDisable(true);
        tblReservas.getSelectionModel().selectedItemProperty().addListener((obs, vieja, sel) -> {
            boolean hay = sel != null;
            boolean modificable = hay && sel.getEstado().puedeEditarOEliminar();
            btnEditar.setDisable(!modificable);
            btnEliminar.setDisable(!modificable);
            btnComprobante.setDisable(!hay);
        });

        cargarTabla();
    }

    private void cargarTabla() {
        try {
            listaObservable.setAll(repository.listarReservas());
            lblMensaje.setText("Reservas cargadas: " + listaObservable.size());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    private void onAgregar() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Reserva sel = tblReservas.getSelectionModel().getSelectedItem();
        if (sel != null) {
            abrirFormulario(sel);
        }
    }

    @FXML
    private void onEliminar() {
        Reserva sel = tblReservas.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        Alert conf = new Alert(Alert.AlertType.CONFIRMATION);
        conf.setTitle("Confirmar");
        conf.setHeaderText("¿Eliminar la reserva " + sel.getCodigo() + "?");
        Optional<ButtonType> resp = conf.showAndWait();

        if (resp.isPresent() && resp.get() == ButtonType.OK) {
            try {
                repository.eliminar(sel);
                cargarTabla();
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        }
    }

    @FXML
    private void onVerComprobante() {
        Reserva sel = tblReservas.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        String texto = "Reserva: " + sel.getCodigo() + "\n"
                + "Huésped: " + sel.getHuesped() + "\n"
                + "Total: " + String.format("$%,.0f", sel.calcularCosto()) + "\n";

        if (sel instanceof ConServicioPremium) {
            ConServicioPremium prem = (ConServicioPremium) sel;
            texto += "\nServicios incluidos:\n";
            for (String s : prem.serviciosIncluidos()) {
                texto += "- " + s + "\n";
            }
        }
        mostrarAlerta(Alert.AlertType.INFORMATION, "Comprobante", texto);
    }

    private void abrirFormulario(Reserva reserva) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/brisamarina/view/formulario-view.fxml")
            );
            Parent root = loader.load();

            FormularioController ctrl = loader.getController();
            ctrl.cargarDatos(repository, reserva);

            Stage modal = new Stage();
            modal.setTitle(reserva == null ? "Nueva Reserva" : "Editar Reserva");
            modal.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    getClass().getResource("/cl/duoc/brisamarina/css/estilos.css").toExternalForm()
            );
            modal.setScene(scene);
            modal.showAndWait();

            if (ctrl.isGuardado()) {
                cargarTabla();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
