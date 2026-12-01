package ni.edu.uam.proyectoestadiouam.controller;

import ni.edu.uam.proyectoestadiouam.dao.AccesoDAO;
import ni.edu.uam.proyectoestadiouam.dao.PartidoDAO;
import ni.edu.uam.proyectoestadiouam.model.Boleto;
import ni.edu.uam.proyectoestadiouam.model.Partido;
import ni.edu.uam.proyectoestadiouam.model.ResumenPartido;
import ni.edu.uam.proyectoestadiouam.model.ResultadoAcceso;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import ni.edu.uam.proyectoestadiouam.seguridad.Sesion;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AccesoController {
    @FXML private ComboBox<Partido> selectorPartido;
    @FXML private Label vendidosLabel;
    @FXML private Label disponiblesLabel;
    @FXML private Label asistenciaLabel;
    @FXML private Label recaudacionLabel;
    @FXML private TextField codigoField;
    @FXML private Label accesoMensaje;
    @FXML private TableView<Boleto> tablaIngresos;
    @FXML private TableColumn<Boleto, String> ingresoCodigoCol;
    @FXML private TableColumn<Boleto, LocalDateTime> ingresoHoraCol;
    @FXML private Button btnVolver;

    private final PartidoDAO partidoDAO = new PartidoDAO();
    private final AccesoDAO accesoDAO = new AccesoDAO();
    private final ObservableList<Boleto> listaIngresos = FXCollections.observableArrayList();
    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @FXML
    public void initialize() {
        if (!Sesion.puedeValidarAcceso()) {
            throw new SecurityException("Acceso no autorizado.");
        }
        btnVolver.setVisible(Sesion.esAdmin());
        btnVolver.setManaged(Sesion.esAdmin());

        selectorPartido.setConverter(new StringConverter<Partido>() {
            @Override
            public String toString(Partido partido) {
                return partido == null ? "" : partido.getEncuentro();
            }

            @Override
            public Partido fromString(String texto) {
                return null;
            }
        });

        ingresoCodigoCol.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        ingresoHoraCol.setCellValueFactory(new PropertyValueFactory<>("fechaIngreso"));
        ingresoHoraCol.setCellFactory(column -> new TableCell<>() {
            @Override protected void updateItem(LocalDateTime fecha, boolean empty) {
                super.updateItem(fecha, empty);
                setText(empty || fecha == null ? null : fecha.format(formatoFecha));
            }
        });
        tablaIngresos.setItems(listaIngresos);
        selectorPartido.setOnAction(event -> {
            actualizarResumen();
            cargarIngresos();
        });
        mostrarMensaje("Selecciona un partido para validar boletos.", "mensaje-info");
        cargarPartidos();
    }

    private void cargarPartidos() {
        try {
            List<Partido> partidos = partidoDAO.listarProgramados();
            selectorPartido.setItems(FXCollections.observableArrayList(partidos));
            if (partidos.isEmpty()) {
                limpiarMetricas();
                listaIngresos.clear();
                mostrarMensaje("No hay partidos programados.", "mensaje-info");
            }
        } catch (RuntimeException error) {
            mostrarMensaje("Error al cargar los partidos: " + error.getMessage(), "mensaje-error");
        }
    }

    @FXML
    private void validarAcceso() {
        if (!Sesion.puedeValidarAcceso()) {
            mostrarMensaje("No tiene permiso para validar boletos.", "mensaje-error");
            return;
        }
        Partido partido = selectorPartido.getValue();
        String codigo = codigoField.getText();
        if (partido == null) {
            mostrarMensaje("Primero debes seleccionar un partido.", "mensaje-error");
            return;
        }
        if (codigo == null || codigo.isBlank()) {
            mostrarMensaje("Escribe el código del boleto.", "mensaje-error");
            codigoField.requestFocus();
            return;
        }

        try {
            ResultadoAcceso resultado = accesoDAO.validar(partido.getId(), codigo);
            switch (resultado) {
                case AUTORIZADO -> {
                    mostrarMensaje("ACCESO PERMITIDO. Boleto validado correctamente.", "mensaje-exito");
                    codigoField.clear();
                    actualizarResumen();
                    cargarIngresos();
                    codigoField.requestFocus();
                }
                case YA_UTILIZADO -> mostrarMensaje("ACCESO RECHAZADO. Este boleto ya fue utilizado.", "mensaje-error");
                case OTRO_PARTIDO -> mostrarMensaje("ACCESO RECHAZADO. El boleto pertenece a otro partido.", "mensaje-error");
                case NO_ENCONTRADO -> mostrarMensaje("ACCESO RECHAZADO. No se encontró el boleto.", "mensaje-error");
            }
        } catch (IllegalArgumentException error) {
            mostrarMensaje(error.getMessage(), "mensaje-error");
        } catch (RuntimeException error) {
            mostrarMensaje("Error al validar el boleto: " + error.getMessage(), "mensaje-error");
        }
    }

    private void actualizarResumen() {
        Partido partido = selectorPartido.getValue();
        if (partido == null) {
            limpiarMetricas();
            return;
        }
        try {
            ResumenPartido resumen = accesoDAO.consultarResumen(partido.getId());
            vendidosLabel.setText(String.valueOf(resumen.getVendidos()));
            disponiblesLabel.setText(String.valueOf(resumen.getDisponibles()));
            asistenciaLabel.setText(String.valueOf(resumen.getAsistencias()));
            recaudacionLabel.setText("C$ " + resumen.getRecaudacion().toPlainString());
        } catch (RuntimeException error) {
            mostrarMensaje("Error al consultar el resumen: " + error.getMessage(), "mensaje-error");
        }
    }

    private void cargarIngresos() {
        Partido partido = selectorPartido.getValue();
        if (partido == null) {
            listaIngresos.clear();
            return;
        }
        try {
            listaIngresos.setAll(accesoDAO.listarIngresos(partido.getId()));
        } catch (RuntimeException error) {
            mostrarMensaje("Error al consultar los ingresos: " + error.getMessage(), "mensaje-error");
        }
    }

    private void limpiarMetricas() {
        vendidosLabel.setText("0");
        disponiblesLabel.setText("0");
        asistenciaLabel.setText("0");
        recaudacionLabel.setText("C$ 0.00");
    }

    private void mostrarMensaje(String mensaje, String estilo) {
        accesoMensaje.setText(mensaje);
        accesoMensaje.getStyleClass().removeAll("mensaje-exito", "mensaje-error", "mensaje-info");
        accesoMensaje.getStyleClass().add(estilo);
    }

    @FXML
    private void volver() {
        if (!Sesion.esAdmin()) {
            mostrarMensaje("No tiene permiso para acceder a administración.", "mensaje-error");
            return;
        }
        try {
            Stage stage = (Stage) tablaIngresos.getScene().getWindow();
            stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/ni/edu/uam/proyectoestadiouam/partidos.fxml"))));
            stage.setTitle("Estadio UAM - Administración");
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (Exception error) {
            mostrarMensaje("No se pudo volver a administración.", "mensaje-error");
        }
    }

    @FXML private void cerrarSesion() {
        Sesion.cerrarSesion();
        try {
            Stage stage=(Stage)tablaIngresos.getScene().getWindow();
            stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/ni/edu/uam/proyectoestadiouam/login.fxml"))));
            stage.setTitle("Estadio UAM - Inicio de sesión");
        } catch (Exception error) {
            mostrarMensaje("No se pudo volver al inicio de sesión.","mensaje-error");
        }
    }
}