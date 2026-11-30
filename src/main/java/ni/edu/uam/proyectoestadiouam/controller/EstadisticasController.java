package ni.edu.uam.proyectoestadiouam.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import ni.edu.uam.proyectoestadiouam.dao.PartidoDAO;
import ni.edu.uam.proyectoestadiouam.model.DatosPartido;

public class EstadisticasController {
    @FXML private Label partidos,vendidos,disponibles,asistencia,recaudacion;
    @FXML private TableView<DatosPartido> tabla;
    @FXML private TableColumn<DatosPartido,String> encuentro,fecha,venta,entrada,total;
    private final PartidoDAO dao=new PartidoDAO();
    @FXML private void initialize(){encuentro.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().encuentro()));fecha.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().fecha()));venta.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(""+c.getValue().vendidos()));entrada.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(""+c.getValue().asistencia()));total.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().recaudacion()));actualizar();}
    @FXML private void actualizar(){var r=dao.resumenGeneral();partidos.setText(""+r.partidos());vendidos.setText(""+r.boletosVendidos());disponibles.setText(""+r.espaciosDisponibles());asistencia.setText(""+r.asistencias());recaudacion.setText("C$ "+r.recaudacion());tabla.getItems().setAll(dao.resumenPartidos());}
}
