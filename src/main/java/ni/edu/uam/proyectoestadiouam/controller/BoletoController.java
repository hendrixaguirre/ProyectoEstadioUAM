
package ni.edu.uam.proyectoestadiouam.controller;

import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ni.edu.uam.proyectoestadiouam.seguridad.Sesion;
import java.io.IOException;
import javafx.util.StringConverter;
import ni.edu.uam.proyectoestadiouam.dao.BoletoDAO;
import ni.edu.uam.proyectoestadiouam.model.Boleto;
import ni.edu.uam.proyectoestadiouam.model.Partido;
import ni.edu.uam.proyectoestadiouam.model.ResumenPartido;
import ni.edu.uam.proyectoestadiouam.model.Usuario;
import ni.edu.uam.proyectoestadiouam.reportes.PDFService;

import java.time.LocalDateTime;
import java.io.File;
import java.util.List;
import javafx.stage.FileChooser;

public class BoletoController {

    @FXML
    private ComboBox<Partido> cmbPartido;

    @FXML
    private TextField txtCantidad;

    @FXML
    private TableView<Boleto> tblBoletos;

    @FXML
    private TableColumn<Boleto, String> colCodigo;

    @FXML
    private TableColumn<Boleto, String> colPrecio;

    @FXML
    private TableColumn<Boleto, LocalDateTime> colFechaVenta;

    @FXML
    private TableColumn<Boleto, String> colEstado;

    @FXML
    private Button btnCargarPartidos;

    @FXML
    private Button btnConsultarBoletos;

    @FXML
    private Button btnVender;

    @FXML
    private Button btnVolver;

    @FXML
    private Label lblEstado;

    @FXML
    private Label lblVendidos;

    @FXML
    private Label lblDisponibles;

    @FXML
    private Label lblAsistencias;

    @FXML
    private Label lblRecaudacion;

    private final BoletoDAO boletoDAO = new BoletoDAO();
    private final PDFService pdfService = new PDFService();

    private Usuario usuarioActual;

    @FXML
    public void initialize() {

        if (!Sesion.puedeVender()) {
            throw new SecurityException("Acceso no autorizado.");
        }

        btnVolver.setVisible(Sesion.esAdmin());
        btnVolver.setManaged(Sesion.esAdmin());

        colCodigo.setCellValueFactory(
                new PropertyValueFactory<>("codigo"));

        colPrecio.setCellValueFactory(
                new PropertyValueFactory<>("precioTexto"));

        colFechaVenta.setCellValueFactory(
                new PropertyValueFactory<>("fechaVenta"));

        colEstado.setCellValueFactory(
                new PropertyValueFactory<>("estado"));

        cmbPartido.setConverter(new StringConverter<Partido>() {

            @Override
            public String toString(Partido partido) {
                if (partido == null) {
                    return "";
                }
                return partido.getEncuentro();
            }

            @Override
            public Partido fromString(String texto) {
                return null;
            }
        });

        txtCantidad.setText("1");
        lblEstado.setText("Seleccione Cargar partidos");
    }

    public void setUsuarioActual(Usuario usuario) {
        this.usuarioActual = usuario;
    }

    @FXML
    private void volver() {
        if (!Sesion.esAdmin()) {
            mostrarAlerta("No tiene permiso para acceder a administración.");
            return;
        }
        navegar("/ni/edu/uam/proyectoestadiouam/partidos.fxml",
                "Estadio UAM - Administración");
    }

    @FXML private void abrirHistorial() { navegar("/ni/edu/uam/proyectoestadiouam/historial.fxml", "Estadio UAM - Historial"); }
    @FXML private void cerrarSesion() { Sesion.cerrarSesion(); navegar("/ni/edu/uam/proyectoestadiouam/login.fxml", "Estadio UAM - Inicio de sesión"); }
    private void navegar(String recurso, String titulo) {
        try {
            Stage stage = (Stage) tblBoletos.getScene().getWindow();
            stage.setScene(new Scene(FXMLLoader.load(getClass().getResource(recurso))));
            stage.setTitle(titulo);
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (IOException error) {
            lblEstado.setText("No se pudo abrir la pantalla solicitada.");
        }
    }

    @FXML
    private void cargarPartidos() {

        if (!Sesion.puedeVender()) {
            mostrarAlerta("No tiene permiso para consultar partidos.");
            return;
        }

        Task<List<Partido>> task = new Task<List<Partido>>() {

            @Override
            protected List<Partido> call() throws Exception {
                return boletoDAO.listarPartidos();
            }
        };

        btnCargarPartidos.setDisable(true);
        lblEstado.setText("Consultando partidos...");

        task.setOnSucceeded(e -> {

            List<Partido> partidos = task.getValue();

            cmbPartido.setItems(
                    FXCollections.observableArrayList(partidos));

            tblBoletos.getItems().clear();
            limpiarResumen();

            lblEstado.setText(
                    "Partidos encontrados: " + partidos.size());

            btnCargarPartidos.setDisable(false);
        });

        task.setOnFailed(e -> {

            lblEstado.setText(
                    "Error: " + task.getException().getMessage());

            btnCargarPartidos.setDisable(false);
        });

        Thread hilo = new Thread(task);
        hilo.setDaemon(true);
        hilo.start();
    }

    @FXML
    private void venderBoletos() {

        if (!Sesion.puedeVender()) {
            mostrarAlerta("No tiene permiso para realizar ventas.");
            return;
        }

        Partido partido = cmbPartido.getValue();

        if (partido == null) {
            mostrarAlerta(
                    "Seleccione un partido");
            return;
        }

        if (usuarioActual == null) {
            mostrarAlerta(
                    "No hay un vendedor con sesión iniciada");
            return;
        }

        if (!java.util.Objects.equals(usuarioActual.getId(),
                Sesion.getUsuarioActual().getId())) {
            mostrarAlerta("El vendedor no corresponde al usuario autenticado.");
            return;
        }

        int cantidad;

        try {
            cantidad = Integer.parseInt(
                    txtCantidad.getText().trim());

        } catch (NumberFormatException e) {
            mostrarAlerta(
                    "Ingrese una cantidad válida");
            return;
        }

        if (cantidad <= 0) {
            mostrarAlerta(
                    "La cantidad debe ser mayor que cero");
            return;
        }

        Task<List<Boleto>> task = new Task<List<Boleto>>() {

            @Override
            protected List<Boleto> call() throws Exception {

                return boletoDAO.vender(
                        partido.getId(),
                        usuarioActual,
                        cantidad
                );
            }
        };

        btnVender.setDisable(true);
        lblEstado.setText("Registrando venta...");

        task.setOnSucceeded(e -> {

            List<Boleto> boletos = task.getValue();

            lblEstado.setText(
                    "Venta realizada: " +
                            boletos.size() + " boletos");

            txtCantidad.setText("1");

            btnVender.setDisable(false);

            consultarBoletos();
        });

        task.setOnFailed(e -> {

            Throwable error = task.getException();

            lblEstado.setText(
                    "Error en la venta: " + error.getMessage());

            mostrarAlerta(error.getMessage());

            btnVender.setDisable(false);
        });

        Thread hilo = new Thread(task);
        hilo.setDaemon(true);
        hilo.start();
    }

    @FXML
    private void consultarBoletos() {

        if (!Sesion.puedeVender()) {
            mostrarAlerta("No tiene permiso para consultar boletos.");
            return;
        }

        Partido partido = cmbPartido.getValue();

        if (partido == null) {
            mostrarAlerta(
                    "Seleccione un partido");
            return;
        }

        Long partidoId = partido.getId();

        Task<List<Boleto>> task = new Task<List<Boleto>>() {

            @Override
            protected List<Boleto> call() throws Exception {
                return boletoDAO.listarPorPartido(partidoId);
            }
        };

        lblEstado.setText("Consultando boletos...");

        task.setOnSucceeded(e -> {

            if (cmbPartido.getValue() == null ||
                    !partidoId.equals(
                            cmbPartido.getValue().getId())) {
                return;
            }

            List<Boleto> boletos = task.getValue();

            tblBoletos.setItems(
                    FXCollections.observableArrayList(boletos));

            lblEstado.setText(
                    "Boletos encontrados: " + boletos.size());

            actualizarResumen(partidoId);
        });

        task.setOnFailed(e -> {

            lblEstado.setText(
                    "Error: " + task.getException().getMessage());
        });

        Thread hilo = new Thread(task);
        hilo.setDaemon(true);
        hilo.start();
    }

    @FXML
    private void exportarBoleto() {
        if (!Sesion.puedeVender()) {
            mostrarAlerta("No tiene permiso para exportar boletos.");
            return;
        }
        Boleto boleto = tblBoletos.getSelectionModel().getSelectedItem();
        if (boleto == null) {
            mostrarAlerta("Seleccione un boleto de la tabla para generar su PDF.");
            return;
        }

        FileChooser selector = new FileChooser();
        selector.setTitle("Guardar boleto PDF");
        selector.setInitialFileName(boleto.getCodigo() + ".pdf");
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivo PDF", "*.pdf"));
        File destino = selector.showSaveDialog(tblBoletos.getScene().getWindow());
        if (destino == null) return;
        if (!destino.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".pdf")) {
            destino = new File(destino.getParentFile(), destino.getName() + ".pdf");
        }

        try {
            pdfService.generarBoleto(boleto, destino);
            lblEstado.setText("Boleto PDF generado: " + destino.getName());
        } catch (Exception error) {
            lblEstado.setText("No se pudo generar el boleto PDF.");
            mostrarAlerta("Error al generar el boleto PDF: " + error.getMessage());
        }
    }

    private void actualizarResumen(Long partidoId) {

        Task<ResumenPartido> task = new Task<ResumenPartido>() {

            @Override
            protected ResumenPartido call() throws Exception {
                return boletoDAO.obtenerResumen(partidoId);
            }
        };

        task.setOnSucceeded(e -> {

            if (cmbPartido.getValue() == null ||
                    !partidoId.equals(
                            cmbPartido.getValue().getId())) {
                return;
            }

            ResumenPartido resumen = task.getValue();

            lblVendidos.setText(
                    "Vendidos: " + resumen.getVendidos());

            lblDisponibles.setText(
                    "Disponibles: " + resumen.getDisponibles());

            lblAsistencias.setText(
                    "Asistencias: " + resumen.getAsistencias());

            lblRecaudacion.setText(
                    "Recaudación: C$ " +
                            resumen.getRecaudacion().toPlainString());
        });

        task.setOnFailed(e -> {
            lblEstado.setText(
                    "Error al consultar el resumen: " +
                            task.getException().getMessage());
        });

        Thread hilo = new Thread(task);
        hilo.setDaemon(true);
        hilo.start();
    }

    private void limpiarResumen() {

        lblVendidos.setText("Vendidos: 0");
        lblDisponibles.setText("Disponibles: 0");
        lblAsistencias.setText("Asistencias: 0");
        lblRecaudacion.setText("Recaudación: C$ 0.00");
    }

    private void mostrarAlerta(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle("Estadio UAM");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}