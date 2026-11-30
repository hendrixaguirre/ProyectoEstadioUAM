package ni.edu.uam.proyectoestadiouam.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import ni.edu.uam.proyectoestadiouam.dao.PartidoDAO;
import ni.edu.uam.proyectoestadiouam.model.DatosPartido;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ni.edu.uam.proyectoestadiouam.seguridad.Sesion;

public class EstadisticasController {
    @FXML private Label partidos,vendidos,disponibles,asistencia,recaudacion;
    @FXML private TableView<DatosPartido> tabla;
    @FXML private TableColumn<DatosPartido,String> encuentro,fecha,venta,entrada,total;
    private final PartidoDAO dao=new PartidoDAO();
    @FXML private void initialize(){encuentro.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().encuentro()));fecha.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().fecha()));venta.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(""+c.getValue().vendidos()));entrada.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(""+c.getValue().asistencia()));total.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().recaudacion()));actualizar();}
    @FXML private void actualizar(){var r=dao.resumenGeneral();partidos.setText(""+r.partidos());vendidos.setText(""+r.boletosVendidos());disponibles.setText(""+r.espaciosDisponibles());asistencia.setText(""+r.asistencias());recaudacion.setText("C$ "+r.recaudacion());tabla.getItems().setAll(dao.resumenPartidos());}
    @FXML private void volver(){navegar("/ni/edu/uam/proyectoestadiouam/partidos.fxml","Estadio UAM · Partidos");}
    @FXML private void abrirReportes(){navegar("/ni/edu/uam/proyectoestadiouam/reportes.fxml","Estadio UAM · Reportes");}
    @FXML private void cerrarSesion(){Sesion.cerrarSesion();navegar("/ni/edu/uam/proyectoestadiouam/login.fxml","Estadio UAM · Inicio de sesión");}
    private void navegar(String recurso,String titulo){try{Stage stage=(Stage)tabla.getScene().getWindow();stage.setScene(new Scene(FXMLLoader.load(getClass().getResource(recurso))));stage.setTitle(titulo);}catch(Exception error){throw new IllegalStateException("No se pudo abrir la pantalla solicitada.",error);}}
}
