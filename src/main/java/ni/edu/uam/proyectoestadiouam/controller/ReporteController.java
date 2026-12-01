package ni.edu.uam.proyectoestadiouam.controller;

import ni.edu.uam.proyectoestadiouam.dao.ReporteDAO;
import ni.edu.uam.proyectoestadiouam.model.ReporteFila;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;

import java.io.File;
import java.io.InputStream;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ni.edu.uam.proyectoestadiouam.seguridad.Sesion;

public class ReporteController {
    @FXML private ComboBox<ReporteDAO.PartidoOpcion> selectorPartido;
    @FXML private DatePicker fechaInicio;
    @FXML private DatePicker fechaFin;
    @FXML private Label mensajeReporte;

    private final ReporteDAO reporteDAO = new ReporteDAO();

    @FXML
    public void initialize() {
        if (!Sesion.puedeVerReportes()) {
            throw new SecurityException("Acceso no autorizado.");
        }

        mostrarMensaje("Selecciona los filtros y el informe que deseas generar.", "mensaje-info");
        try {
            selectorPartido.getItems().setAll(reporteDAO.listarPartidos());
        } catch (Exception error) {
            mostrarMensaje("No se pudieron cargar los partidos: " + error.getMessage(), "mensaje-error");
        }
    }

    @FXML private void visualizarReporteVentas() { generarReporte("reporte_ventas.jrxml", true, false); }
    @FXML private void exportarReporteVentas() { generarReporte("reporte_ventas.jrxml", false, false); }
    @FXML private void visualizarReporteAsistencia() { generarReporte("reporte_asistencia.jrxml", true, true); }
    @FXML private void exportarReporteAsistencia() { generarReporte("reporte_asistencia.jrxml", false, true); }

    private void generarReporte(String archivoPlantilla, boolean vistaPrevia, boolean asistencia) {
        if (!Sesion.puedeVerReportes()) {
            mostrarMensaje("No tiene permiso para generar reportes.", "mensaje-error");
            return;
        }

        try {
            LocalDate inicio = fechaInicio.getValue();
            LocalDate fin = fechaFin.getValue();
            if (inicio != null && fin != null && fin.isBefore(inicio)) {
                mostrarMensaje("La fecha final no puede ser anterior a la inicial.", "mensaje-error");
                return;
            }
            ReporteDAO.PartidoOpcion seleccionado = selectorPartido.getValue();
            Long partidoId = seleccionado == null ? null : seleccionado.id();
            List<ReporteFila> filas = asistencia
                    ? reporteDAO.consultarAsistencia(partidoId, inicio, fin)
                    : reporteDAO.consultarVentas(partidoId, inicio, fin);

            String ruta = "/ni/edu/uam/proyectoestadiouam/reportes/" + archivoPlantilla;
            JasperPrint impresion;
            try (InputStream plantilla = getClass().getResourceAsStream(ruta)) {
                if (plantilla == null) throw new IllegalStateException("No se encontró la plantilla: " + ruta);
                JasperReport reporte = JasperCompileManager.compileReport(plantilla);
                Map<String, Object> parametros = new HashMap<>();
                parametros.put("REPORT_LOCALE", java.util.Locale.forLanguageTag("es-NI"));
                impresion = JasperFillManager.fillReport(reporte, parametros,
                        new JRBeanCollectionDataSource(filas));
            }

            if (vistaPrevia) {
                JasperViewer viewer = new JasperViewer(impresion, false);
                viewer.setTitle(asistencia ? "Reporte de asistencia" : "Reporte de ventas");
                viewer.setVisible(true);
                mostrarMensaje("Vista previa generada correctamente.", "mensaje-exito");
                return;
            }

            FileChooser selector = new FileChooser();
            selector.setTitle("Guardar reporte PDF");
            selector.setInitialFileName(archivoPlantilla.replace(".jrxml", ".pdf"));
            selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivo PDF", "*.pdf"));
            File destino = selector.showSaveDialog(mensajeReporte.getScene().getWindow());
            if (destino == null) return;

            if (!Sesion.puedeVerReportes()) {
                mostrarMensaje("No tiene permiso para exportar reportes.", "mensaje-error");
                return;
            }

            if (!destino.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".pdf")) {
                destino = new File(destino.getParentFile(), destino.getName() + ".pdf");
            }
            JasperExportManager.exportReportToPdfFile(impresion, destino.getAbsolutePath());
            mostrarMensaje("Reporte exportado correctamente: " + destino.getAbsolutePath(), "mensaje-exito");
        } catch (Exception error) {
            String detalle = error instanceof SQLException && error.getMessage() != null
                    ? error.getMessage() : "Error al generar el reporte: " + error.getMessage();
            mostrarMensaje(detalle, "mensaje-error");
        }
    }

    @FXML
    private void limpiarFiltros() {
        if (!Sesion.puedeVerReportes()) {
            mostrarMensaje("No tiene permiso para consultar reportes.", "mensaje-error");
            return;
        }

        selectorPartido.setValue(null);
        fechaInicio.setValue(null);
        fechaFin.setValue(null);
        mostrarMensaje("Filtros restablecidos.", "mensaje-info");
    }

    private void mostrarMensaje(String mensaje, String estilo) {
        mensajeReporte.setText(mensaje);
        mensajeReporte.getStyleClass().removeAll("mensaje-exito", "mensaje-error", "mensaje-info");
        mensajeReporte.getStyleClass().add(estilo);
    }

    @FXML
    private void volverPartidos() {
        if (!Sesion.puedeGestionarPartidos()) {
            mostrarMensaje("No tiene permiso para acceder a administración.", "mensaje-error");
            return;
        }
        navegar("/ni/edu/uam/proyectoestadiouam/partidos.fxml", "Estadio UAM - Administración");
    }

    @FXML private void volver(){
        if(!Sesion.puedeVerEstadisticas()){
            mostrarMensaje("No tiene permiso para consultar estadísticas.","mensaje-error");
            return;
        }
        navegar("/ni/edu/uam/proyectoestadiouam/estadisticas.fxml","Estadio UAM - Estadísticas");
    }

    @FXML private void cerrarSesion(){Sesion.cerrarSesion();navegar("/ni/edu/uam/proyectoestadiouam/login.fxml","Estadio UAM - Inicio de sesión");}
    private void navegar(String recurso,String titulo){try{Stage stage=(Stage)mensajeReporte.getScene().getWindow();stage.setScene(new Scene(FXMLLoader.load(getClass().getResource(recurso))));stage.setTitle(titulo);}catch(Exception error){mostrarMensaje("No se pudo abrir la pantalla solicitada.","mensaje-error");}}
}