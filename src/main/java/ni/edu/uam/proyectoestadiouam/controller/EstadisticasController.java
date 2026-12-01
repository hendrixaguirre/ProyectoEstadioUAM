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
    @FXML private Label programados,cancelados,finalizados;
    @FXML private TableView<DatosPartido> tabla;
    @FXML private TableColumn<DatosPartido,String> encuentro,fecha,venta,entrada,total;
    @FXML private TableColumn<DatosPartido,String> estado;
    private final PartidoDAO dao=new PartidoDAO();

    @FXML private void initialize(){
        if(!Sesion.puedeVerEstadisticas())throw new SecurityException("Acceso no autorizado.");
        encuentro.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().encuentro()));
        fecha.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().fecha()));
        venta.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(""+c.getValue().vendidos()));
        entrada.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(""+c.getValue().asistencia()));
        total.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().recaudacion()));
        estado.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().estado()));

        estado.setCellFactory(columna->new TableCell<>(){
            @Override protected void updateItem(String valor,boolean empty){
                super.updateItem(valor,empty);
                setText(empty?null:valor);
                setStyle("");

                if(!empty && valor!=null){
                    switch(valor){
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

        actualizar();
    }

    @FXML private void actualizar(){
        if(!Sesion.puedeVerEstadisticas())throw new SecurityException("Acceso no autorizado.");

        var r=dao.resumenGeneral();
        var filas=dao.resumenPartidos();

        partidos.setText(""+filas.size());
        vendidos.setText(""+r.boletosVendidos());
        disponibles.setText(""+r.espaciosDisponibles());
        asistencia.setText(""+r.asistencias());
        recaudacion.setText("C$ "+r.recaudacion());

        programados.setText(""+filas.stream().filter(p->"PROGRAMADO".equals(p.estado())).count());
        cancelados.setText(""+filas.stream().filter(p->"CANCELADO".equals(p.estado())).count());
        finalizados.setText(""+filas.stream().filter(p->"FINALIZADO".equals(p.estado())).count());

        tabla.getItems().setAll(filas);
    }

    @FXML private void volver(){navegar("/ni/edu/uam/proyectoestadiouam/partidos.fxml","Estadio UAM · Partidos");}
    @FXML private void abrirReportes(){if(!Sesion.puedeVerReportes())throw new SecurityException("Acceso no autorizado.");navegar("/ni/edu/uam/proyectoestadiouam/reportes.fxml","Estadio UAM · Reportes");}
    @FXML private void cerrarSesion(){Sesion.cerrarSesion();navegar("/ni/edu/uam/proyectoestadiouam/login.fxml","Estadio UAM · Inicio de sesión");}
    private void navegar(String recurso,String titulo){try{Stage stage=(Stage)tabla.getScene().getWindow();stage.setScene(new Scene(FXMLLoader.load(getClass().getResource(recurso))));stage.setTitle(titulo);}catch(Exception error){throw new IllegalStateException("No se pudo abrir la pantalla solicitada.",error);}}
}