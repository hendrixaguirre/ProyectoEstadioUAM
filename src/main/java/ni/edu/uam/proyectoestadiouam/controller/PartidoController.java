package ni.edu.uam.proyectoestadiouam.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ni.edu.uam.proyectoestadiouam.dao.PartidoDAO;
import ni.edu.uam.proyectoestadiouam.model.Partido;
import ni.edu.uam.proyectoestadiouam.seguridad.Sesion;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PartidoController {
    @FXML private TableView<Partido> tabla;
    @FXML private TableColumn<Partido,String> encuentro,fecha,precio,aforo;
    @FXML private TextField local,visitante,precioField,capacidad;
    @FXML private DatePicker fechaPicker;
    @FXML private TextField hora;
    @FXML private Label mensaje;
    private final PartidoDAO dao=new PartidoDAO();
    @FXML private void initialize(){encuentro.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().getEncuentro()));fecha.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().getFechaHora().toString().replace('T',' ')));precio.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty("C$ "+c.getValue().getPrecio()));aforo.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(""+c.getValue().getCapacidad()));tabla.getItems().setAll(dao.listar());tabla.getSelectionModel().selectedItemProperty().addListener((o,a,p)->{if(p!=null){local.setText(p.getEquipoLocal());visitante.setText(p.getEquipoVisitante());fechaPicker.setValue(p.getFechaHora().toLocalDate());hora.setText(p.getFechaHora().toLocalTime().toString());precioField.setText(p.getPrecio().toString());capacidad.setText(""+p.getCapacidad());}});}
    @FXML private void guardar(){try{if(!Sesion.puedeGestionarPartidos())throw new SecurityException("Solo administración puede gestionar partidos.");Partido seleccionado=tabla.getSelectionModel().getSelectedItem();var fechaHora=LocalDateTime.of(fechaPicker.getValue(),java.time.LocalTime.parse(hora.getText().strip()));var p=seleccionado==null?dao.guardar(local.getText(),visitante.getText(),fechaHora,Integer.parseInt(capacidad.getText()),new BigDecimal(precioField.getText())):dao.actualizar(seleccionado.getId(),local.getText(),visitante.getText(),fechaHora,Integer.parseInt(capacidad.getText()),new BigDecimal(precioField.getText()));tabla.getItems().setAll(dao.listar());tabla.getSelectionModel().select(p);mensaje.setText("Partido guardado.");}catch(Exception e){mensaje.setText(e.getMessage());}}
    @FXML private void nuevo(){tabla.getSelectionModel().clearSelection();local.clear();visitante.clear();fechaPicker.setValue(null);hora.clear();precioField.clear();capacidad.clear();mensaje.setText("");}
    @FXML private void actualizar(){tabla.getItems().setAll(dao.listar());mensaje.setText("Calendario actualizado.");}
    @FXML private void abrirEstadisticas(){try{Stage stage=(Stage)tabla.getScene().getWindow();stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/ni/edu/uam/proyectoestadiouam/estadisticas.fxml"))));stage.setTitle("Estadio UAM · Estadísticas");}catch(Exception e){mensaje.setText("No se pudo abrir estadísticas.");}}
}
