package ni.edu.uam.proyectoestadiouam.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ni.edu.uam.proyectoestadiouam.dao.VentaDAO;
import ni.edu.uam.proyectoestadiouam.dao.VentaDAO.FilaVenta;
import ni.edu.uam.proyectoestadiouam.dao.VentaDAO.FiltroPartido;
import ni.edu.uam.proyectoestadiouam.seguridad.Sesion;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.io.IOException;

public class HistorialController {
    @FXML private TableView<FilaVenta> tblVentas;
    @FXML private TableColumn<FilaVenta, Long> colId;
    @FXML private TableColumn<FilaVenta, String> colFecha, colPartido, colVendedor, colTotal;
    @FXML private TableColumn<FilaVenta, String> colEstado;
    @FXML private TableColumn<FilaVenta, Integer> colCantidad;
    @FXML private DatePicker dpDesde, dpHasta;
    @FXML private ComboBox<FiltroPartido> cmbPartido;
    @FXML private Label lblUsuario, lblTotalVentas, lblTotalBoletos, lblRecaudacion, lblMensaje;

    private final VentaDAO ventaDAO = new VentaDAO();
    private final DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final FiltroPartido todosLosPartidos = new FiltroPartido(null, "Todos los partidos");

    @FXML
    public void initialize() {
        if (!Sesion.puedeConsultarHistorial()) {
            throw new SecurityException("Acceso no autorizado");
        }
        lblUsuario.setText(Sesion.getUsuarioActual().getNombre() + " | " + Sesion.getUsuarioActual().getRol());
        configurarTableView();
        try {
            cmbPartido.setItems(FXCollections.observableArrayList(todosLosPartidos));
            cmbPartido.getItems().addAll(ventaDAO.listarPartidos());
            cmbPartido.getSelectionModel().selectFirst();
            cargarVentas();
        } catch (RuntimeException e) {
            mostrarError(e);
        }
    }

    private void configurarTableView() {
        colId.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().id()));
        colFecha.setCellValueFactory(f -> new ReadOnlyStringWrapper(f.getValue().fecha().format(formato)));
        colPartido.setCellValueFactory(f -> new ReadOnlyStringWrapper(f.getValue().partido()));
        colVendedor.setCellValueFactory(f -> new ReadOnlyStringWrapper(f.getValue().vendedor()));
        colCantidad.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().cantidad()));
        colTotal.setCellValueFactory(f -> new ReadOnlyStringWrapper(moneda(f.getValue().total())));
        colEstado.setCellValueFactory(f -> new ReadOnlyStringWrapper(f.getValue().estadoPartido()));

        colEstado.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(String estado, boolean empty) {
                super.updateItem(estado, empty);
                setText(empty ? null : estado);
                setStyle("");

                if (!empty && estado != null) {
                    switch (estado) {
                        case "PROGRAMADO" ->
                                setStyle("-fx-text-fill: #24684d; -fx-font-weight: bold;");
                        case "CANCELADO" ->
                                setStyle("-fx-text-fill: #973b32; -fx-font-weight: bold;");
                        case "FINALIZADO" ->
                                setStyle("-fx-text-fill: #52645a; -fx-font-weight: bold;");
                    }
                }
            }
        });

        colTotal.setComparator((a, b) ->
                new BigDecimal(a.substring(3).replace(",", ""))
                        .compareTo(new BigDecimal(b.substring(3).replace(",", ""))));
        tblVentas.setPlaceholder(new Label("No hay ventas registradas para estos filtros."));
    }

    @FXML
    private void buscarVentas() {
        try {
            cargarVentas();
        } catch (IllegalArgumentException e) {
            lblMensaje.setStyle("-fx-text-fill: #923b35;");
            lblMensaje.setText(e.getMessage() + " Se muestran los resultados de la última consulta válida.");
        } catch (RuntimeException e) {
            mostrarError(e);
        }
    }

    private void cargarVentas() {
        FiltroPartido partido = cmbPartido.getValue();
        List<FilaVenta> ventas = ventaDAO.buscarPorFiltros(dpDesde.getValue(), dpHasta.getValue(), partido == null ? null : partido.id());
        tblVentas.setItems(FXCollections.observableArrayList(ventas));
        actualizarTotales(ventas);
        lblMensaje.setStyle("-fx-text-fill: #333333;");
        lblMensaje.setText(ventas.isEmpty() ? "Sin resultados." : "Consulta completada.");
    }

    @FXML
    private void limpiarFiltros() {
        dpDesde.setValue(null);
        dpHasta.setValue(null);
        cmbPartido.getSelectionModel().selectFirst();
        buscarVentas();
    }

    private void actualizarTotales(List<FilaVenta> ventas) {
        long boletos = 0;
        BigDecimal total = BigDecimal.ZERO;
        for (FilaVenta venta : ventas) {
            boletos += venta.cantidad();
            total = total.add(venta.total());
        }
        lblTotalVentas.setText(String.valueOf(ventas.size()));
        lblTotalBoletos.setText(String.valueOf(boletos));
        lblRecaudacion.setText(moneda(total));
    }

    private String moneda(BigDecimal total) {
        return String.format(Locale.US, "C$ %,.2f", total);
    }

    private void mostrarError(RuntimeException e) {
        tblVentas.getItems().clear();
        actualizarTotales(List.of());
        lblMensaje.setStyle("-fx-text-fill: #923b35;");
        lblMensaje.setText("No se pudo consultar el historial. Revise la consola.");
        e.printStackTrace();
    }

    @FXML
    private void volver() {
        try {
            String ubicacionFXML;
            String titulo;

            if (Sesion.esAdmin()) {
                ubicacionFXML = "/ni/edu/uam/proyectoestadiouam/partidos.fxml";
                titulo = "Estadio UAM - Administración";
            } else if (Sesion.esVenta()) {
                ubicacionFXML = "/ni/edu/uam/proyectoestadiouam/boletos.fxml";
                titulo = "Estadio UAM - Ventas";
            } else {
                throw new SecurityException("Acceso no autorizado.");
            }

            Stage stage = (Stage) tblVentas.getScene().getWindow();
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(ubicacionFXML));
            Parent root = cargador.load();

            if (cargador.getController() instanceof BoletoController controlador) {
                controlador.setUsuarioActual(Sesion.getUsuarioActual());
            }

            stage.setScene(new Scene(root));
            stage.setTitle(titulo);
            stage.sizeToScene();
            stage.centerOnScreen();

        } catch (Exception e) {
            lblMensaje.setStyle("-fx-text-fill: #923b35;");
            lblMensaje.setText("No se pudo regresar a la pantalla principal.");
            e.printStackTrace();
        }
    }

    @FXML
    private void cerrarSesion() {
        try {
            Stage stage = (Stage) tblVentas.getScene().getWindow();
            Scene scene = new Scene(FXMLLoader.load(getClass().getResource("/ni/edu/uam/proyectoestadiouam/login.fxml")));
            Sesion.cerrarSesion();
            stage.setScene(scene);
            stage.setTitle("Estadio UAM - Inicio de sesión");
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (IOException e) {
            Sesion.cerrarSesion();
            ((Stage) tblVentas.getScene().getWindow()).close();
        }
    }
}