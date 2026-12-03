package ni.edu.uam.proyectoestadiouam.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ni.edu.uam.proyectoestadiouam.dao.PartidoDAO;
import ni.edu.uam.proyectoestadiouam.model.Partido;
import ni.edu.uam.proyectoestadiouam.seguridad.Sesion;
import ni.edu.uam.proyectoestadiouam.clima.ClimaManagua;
import ni.edu.uam.proyectoestadiouam.clima.PronosticoClima;
import javafx.concurrent.Task;
import javafx.scene.control.Alert;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import java.time.format.DateTimeFormatter;
import javafx.stage.Modality;

public class PartidoController {

    @FXML private TableView<Partido> tabla;
    @FXML private TableColumn<Partido,String> encuentro,fecha,precio,aforo;
    @FXML private TableColumn<Partido,String> estado;
    @FXML private TextField local,visitante,precioField,capacidad;
    @FXML private DatePicker fechaPicker;
    @FXML private ComboBox<String> hora;
    @FXML private Label mensaje;
    @FXML private Label estadoInfo;
    @FXML private ComboBox<String> filtroEstado;
    @FXML private Button btnGuardar,btnCancelar,btnFinalizar;

    private final PartidoDAO dao=new PartidoDAO();
    private final ClimaManagua clima=new ClimaManagua();
    private Timeline relojEstados;

    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm", java.util.Locale.ROOT);

    @FXML private void initialize(){

        if(!Sesion.puedeGestionarPartidos()){
            throw new SecurityException("Acceso no autorizado.");
        }

        configurarHoras();

        encuentro.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().getEncuentro()));
        fecha.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().getFechaHora().toString().replace('T',' ')));
        precio.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty("C$ "+c.getValue().getPrecio()));
        aforo.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(""+c.getValue().getCapacidad()));
        estado.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().getEstado()));

        filtroEstado.getItems().setAll("TODOS","PROGRAMADO","CANCELADO","FINALIZADO");
        filtroEstado.setValue("TODOS");
        filtroEstado.valueProperty().addListener((o,a,b)->filtrar());

        tabla.getItems().setAll(dao.listar());

        tabla.getSelectionModel().selectedItemProperty().addListener((o,a,p)->{

            if(p!=null){

                local.setText(p.getEquipoLocal());
                visitante.setText(p.getEquipoVisitante());
                fechaPicker.setValue(p.getFechaHora().toLocalDate());
                hora.setValue(p.getFechaHora().toLocalTime().format(FORMATO_HORA));
                precioField.setText(p.getPrecio().toString());
                capacidad.setText(""+p.getCapacidad());

            }

            actualizarAcciones();
        });

        actualizarAcciones();
        iniciarRelojEstados();
    }

    private void configurarHoras(){

        hora.getItems().clear();

        for(int h=0; h<24; h++){

            for(int m=0; m<1; m++){

                hora.getItems().add(
                        LocalTime.of(h,m).format(FORMATO_HORA)
                );
            }
        }

        hora.setEditable(false);
        hora.setVisibleRowCount(12);
        hora.setValue(null);
        hora.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText("Seleccione la hora");
                    setStyle("-fx-text-fill: #999999;");
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: #283d34;");
                }
            }
        });
    }

    @FXML private void guardar(){

        try{

            if(!Sesion.puedeGestionarPartidos()){
                throw new SecurityException(
                        "Solo administración puede gestionar partidos."
                );
            }

            Partido seleccionado=tabla.getSelectionModel().getSelectedItem();

            if(seleccionado!=null && !seleccionado.estaProgramado()){
                throw new IllegalStateException(
                        "No se puede modificar un partido cerrado."
                );
            }

            if(fechaPicker.getValue()==null){
                throw new IllegalArgumentException(
                        "Seleccione la fecha del partido."
                );
            }

            if(hora.getValue()==null){
                throw new IllegalArgumentException(
                        "Seleccione la hora del partido."
                );
            }

            LocalTime horaSeleccionada=LocalTime.parse(
                    hora.getValue(),FORMATO_HORA
            );

            if(seleccionado!=null){

                LocalTime horaOriginal=
                        seleccionado.getFechaHora().toLocalTime();

                if(horaOriginal.format(FORMATO_HORA).equals(hora.getValue())){
                    horaSeleccionada=horaOriginal;
                }
            }

            LocalDateTime fechaHora=LocalDateTime.of(
                    fechaPicker.getValue(),
                    horaSeleccionada
            );

            String equipoLocal=local.getText().strip();
            String equipoVisitante=visitante.getText().strip();

            if(equipoLocal.isEmpty() || equipoVisitante.isEmpty()){
                throw new IllegalArgumentException(
                        "Ingrese ambos equipos."
                );
            }

            if(capacidad.getText().isBlank()){
                throw new IllegalArgumentException(
                        "Ingrese el aforo general."
                );
            }

            if(precioField.getText().isBlank()){
                throw new IllegalArgumentException(
                        "Ingrese el precio del boleto."
                );
            }

            int aforoPartido;
            BigDecimal precioPartido;

            try{

                aforoPartido=Integer.parseInt(
                        capacidad.getText().strip()
                );

            }catch(NumberFormatException e){

                throw new IllegalArgumentException(
                        "El aforo debe ser un número entero válido."
                );
            }

            try{

                precioPartido=new BigDecimal(
                        precioField.getText().strip()
                );

            }catch(NumberFormatException e){

                throw new IllegalArgumentException(
                        "Ingrese un precio válido."
                );
            }

            // Validar los datos utilizando las reglas
            // existentes de la entidad Partido.
            // Este objeto todavía no se guarda en PostgreSQL.

            Partido datosValidados=new Partido(
                    equipoLocal,
                    equipoVisitante,
                    fechaHora,
                    aforoPartido,
                    precioPartido
            );

            // Consultar y mostrar el pronóstico antes de guardar.

            boolean confirmado=PronosticoClima.mostrar(
                    tabla.getScene().getWindow(),
                    clima,
                    datosValidados.getEncuentro(),
                    fechaHora,
                    seleccionado!=null
            );

            // Si el administrador cancela, no se modifica
            // ningún registro de la base de datos.

            if(!confirmado){

                mensaje.setText(
                        seleccionado==null
                                ?"Registro cancelado. No se guardó el partido."
                                :"Edición cancelada. No se guardaron los cambios."
                );

                return;
            }

            // Comprobar nuevamente los permisos.

            if(!Sesion.puedeGestionarPartidos()){

                throw new SecurityException(
                        "No tiene permiso para guardar el partido."
                );
            }

            // Registrar o actualizar únicamente después
            // de la confirmación del administrador.

            var p=seleccionado==null
                    ?dao.guardar(
                    equipoLocal,
                    equipoVisitante,
                    fechaHora,
                    aforoPartido,
                    precioPartido
            )
                    :dao.actualizar(
                    seleccionado.getId(),
                    equipoLocal,
                    equipoVisitante,
                    fechaHora,
                    aforoPartido,
                    precioPartido
            );

            mostrarResultado(p);

            mensaje.setText("Partido guardado.");

        }catch(Exception e){

            mensaje.setText(
                    e.getMessage()==null
                            ?"No se pudo guardar el partido."
                            :e.getMessage()
            );
        }
    }

    @FXML private void nuevo(){

        tabla.getSelectionModel().clearSelection();

        local.clear();
        visitante.clear();
        fechaPicker.setValue(null);

        hora.getSelectionModel().clearSelection();
        hora.setValue(null);

        precioField.clear();
        capacidad.clear();
        mensaje.setText("");

        actualizarAcciones();
    }

    @FXML private void actualizar(){

        if(!Sesion.puedeGestionarPartidos()){
            mensaje.setText("No tiene permiso para actualizar el calendario.");
            return;
        }

        Partido p=tabla.getSelectionModel().getSelectedItem();

        recargarLista(p==null?null:p.getId());

        mensaje.setText("Calendario actualizado.");
    }

    @FXML private void abrirEstadisticas(){

        if(!Sesion.puedeVerEstadisticas()){
            mensaje.setText("No tiene permiso para consultar estadísticas.");
            return;
        }

        abrirVista(
                "/ni/edu/uam/proyectoestadiouam/estadisticas.fxml",
                "Estadio UAM · Estadísticas"
        );
    }

    @FXML private void cerrarSesion(){

        try{

            Sesion.cerrarSesion();

            Stage stage=(Stage)tabla.getScene().getWindow();

            stage.setScene(new Scene(FXMLLoader.load(
                    getClass().getResource(
                            "/ni/edu/uam/proyectoestadiouam/login.fxml"
                    )
            )));

            stage.setTitle("Estadio UAM · Inicio de sesión");
            stage.sizeToScene();
            stage.centerOnScreen();

        }catch(Exception e){

            mensaje.setText(
                    "No se pudo volver al inicio de sesión."
            );
        }
    }

    @FXML private void abrirReportes(){

        if(!Sesion.puedeVerReportes()){
            mensaje.setText("No tiene permiso para consultar reportes.");
            return;
        }

        abrirVista(
                "/ni/edu/uam/proyectoestadiouam/reportes.fxml",
                "Estadio UAM · Reportes"
        );
    }

    @FXML
    private void abrirUsuarios() {

        if (!Sesion.puedeGestionarUsuarios()) {

            mensaje.setText(
                    "No tiene permiso para gestionar usuarios."
            );

            return;
        }

        try {

            FXMLLoader cargador = new FXMLLoader(
                    getClass().getResource(
                            "/ni/edu/uam/proyectoestadiouam/usuarios.fxml"
                    )
            );

            Parent root = cargador.load();

            Stage ventana = new Stage();

            ventana.initOwner(tabla.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);

            ventana.setTitle("Estadio UAM · Gestión de usuarios");
            ventana.setScene(new Scene(root));

            ventana.setMinWidth(1020);
            ventana.setMinHeight(680);

            ventana.sizeToScene();
            ventana.centerOnScreen();
            ventana.showAndWait();

        } catch (Exception e) {

            mensaje.setText(
                    "No se pudo abrir la gestión de usuarios."
            );

            e.printStackTrace();
        }
    }

    @FXML private void abrirVentas(){

        if(!Sesion.puedeVender()){
            mensaje.setText("No tiene permiso para realizar ventas.");
            return;
        }

        abrirVista(
                "/ni/edu/uam/proyectoestadiouam/boletos.fxml",
                "Estadio UAM · Ventas"
        );
    }

    @FXML private void abrirHistorial(){

        if(!Sesion.puedeConsultarHistorial()){
            mensaje.setText("No tiene permiso para consultar el historial.");
            return;
        }

        abrirVista(
                "/ni/edu/uam/proyectoestadiouam/historial.fxml",
                "Estadio UAM · Historial de ventas"
        );
    }

    @FXML private void abrirAcceso(){

        if(!Sesion.puedeValidarAcceso()){
            mensaje.setText("No tiene permiso para validar accesos.");
            return;
        }

        abrirVista(
                "/ni/edu/uam/proyectoestadiouam/acceso.fxml",
                "Estadio UAM · Control de acceso"
        );
    }

    @FXML private void consultarClima(){

        if(!Sesion.puedeGestionarPartidos()){
            mensaje.setText("No tiene permiso para consultar el clima.");
            return;
        }

        Task<ClimaManagua.Condiciones> tarea=new Task<>(){

            @Override
            protected ClimaManagua.Condiciones call() throws Exception{

                return clima.consultar();
            }
        };

        tarea.setOnSucceeded(evento->{

            var c=tarea.getValue();

            Alert alerta=new Alert(
                    Alert.AlertType.INFORMATION,
                    String.format(
                            java.util.Locale.forLanguageTag("es-NI"),
                            "Temperatura: %.1f °C%nPrecipitación: %.1f mm%nFuente: Open-Meteo",
                            c.getTemperatura(),
                            c.getPrecipitacion()
                    )
            );

            alerta.setTitle("Clima actual");
            alerta.setHeaderText("Condiciones actuales en Managua");
            alerta.initOwner(tabla.getScene().getWindow());
            alerta.showAndWait();
        });

        tarea.setOnFailed(evento->{

            Alert alerta=new Alert(
                    Alert.AlertType.WARNING,
                    "Comprueba la conexión a internet e inténtalo de nuevo."
            );

            alerta.setTitle("Clima actual");
            alerta.setHeaderText("No se pudo consultar Open-Meteo");
            alerta.initOwner(tabla.getScene().getWindow());
            alerta.showAndWait();
        });

        Thread hilo=new Thread(tarea,"consulta-clima");

        hilo.setDaemon(true);
        hilo.start();
    }

    @FXML private void cancelarPartido(){

        if(!Sesion.puedeGestionarPartidos()){
            mensaje.setText("No tiene permiso para cancelar partidos.");
            return;
        }

        Partido p=tabla.getSelectionModel().getSelectedItem();

        if(p==null || !p.estaProgramado()){
            mensaje.setText("Seleccione un partido programado.");
            return;
        }

        TextInputDialog dialogo=new TextInputDialog();

        dialogo.setTitle("Cancelar partido");
        dialogo.setHeaderText(p.getEncuentro());
        dialogo.setContentText("Motivo de cancelación:");
        dialogo.initOwner(tabla.getScene().getWindow());

        var resultado=dialogo.showAndWait();

        if(resultado.isEmpty())return;

        String motivo=resultado.get().strip();

        if(motivo.isBlank()){
            mensaje.setText("Debe indicar el motivo de cancelación.");
            return;
        }

        if(motivo.length()>250){
            mensaje.setText("El motivo no puede superar los 250 caracteres.");
            return;
        }

        if(!confirmar(
                "Cancelar partido",
                "¿Está seguro de cancelar definitivamente " + p.getEncuentro() + "?",
                "Motivo: " + motivo +
                        "\n\nSe bloquearán las ventas, los ingresos y las modificaciones." +
                        "\nLos registros históricos se conservarán." +
                        "\nNo se realizarán reembolsos automáticamente." +
                        "\n\nEsta acción es irreversible.")){

            return;
        }

        try{

            Partido cancelado=dao.cancelar(p.getId(), motivo);

            mostrarResultado(cancelado);

            mensaje.setText("Partido cancelado correctamente.");

        }catch(Exception e){

            mensaje.setText(e.getMessage());
        }
    }

    @FXML private void finalizarPartido(){

        if(!Sesion.puedeGestionarPartidos()){
            mensaje.setText("No tiene permiso para finalizar partidos.");
            return;
        }

        Partido p=tabla.getSelectionModel().getSelectedItem();

        if(p==null || !p.estaProgramado()){
            mensaje.setText("Seleccione un partido programado.");
            return;
        }

        if(!p.puedeFinalizar()){

            mensaje.setText(
                    "No se puede finalizar antes del día del partido."
            );

            actualizarAcciones();

            return;
        }

        if(!confirmar(
                "Finalizar partido",
                "¿Está seguro de que ha finalizado " + p.getEncuentro() + "?",
                "Se bloquearán las ventas, los ingresos y las modificaciones." +
                        "\nSe conservarán los boletos vendidos, la recaudación y la asistencia." +
                        "\n\nEsta acción es irreversible.")){

            return;
        }

        try{

            Partido finalizado=dao.finalizar(p.getId());

            mostrarResultado(finalizado);

            mensaje.setText("Partido finalizado correctamente.");

        }catch(Exception e){

            mensaje.setText(e.getMessage());
        }
    }

    private boolean confirmar(
            String titulo,
            String encabezado,
            String contenido){

        ButtonType aceptar=new ButtonType(
                "Confirmar",ButtonBar.ButtonData.OK_DONE
        );

        ButtonType regresar=new ButtonType(
                "Regresar",ButtonBar.ButtonData.CANCEL_CLOSE
        );

        Alert alerta=new Alert(Alert.AlertType.CONFIRMATION);

        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        alerta.setContentText(contenido);
        alerta.getButtonTypes().setAll(aceptar,regresar);
        alerta.initOwner(tabla.getScene().getWindow());

        return alerta.showAndWait().orElse(regresar)==aceptar;
    }

    private void filtrar(){

        Partido p=tabla.getSelectionModel().getSelectedItem();

        recargarLista(p==null?null:p.getId());
    }

    private void recargarLista(Long idSeleccionado){

        String filtro=filtroEstado.getValue();

        var partidos=dao.listar().stream()
                .filter(p->filtro==null || "TODOS".equals(filtro)
                        || filtro.equals(p.getEstado()))
                .toList();

        tabla.getSelectionModel().clearSelection();
        tabla.getItems().setAll(partidos);

        if(idSeleccionado!=null){

            partidos.stream()
                    .filter(p->idSeleccionado.equals(p.getId()))
                    .findFirst()
                    .ifPresent(p->tabla.getSelectionModel().select(p));

            if(tabla.getSelectionModel().getSelectedItem()==null){

                nuevo();
            }
        }

        actualizarAcciones();
    }

    private void mostrarResultado(Partido p){

        if(!"TODOS".equals(filtroEstado.getValue())
                && !p.getEstado().equals(filtroEstado.getValue())){

            filtroEstado.setValue("TODOS");
        }

        recargarLista(p.getId());
    }

    private void actualizarAcciones(){

        Partido p=tabla.getSelectionModel().getSelectedItem();

        boolean administrador=Sesion.puedeGestionarPartidos();
        boolean cerrado=p!=null && !p.estaProgramado();
        boolean programado=p!=null && p.estaProgramado();

        local.setDisable(cerrado);
        visitante.setDisable(cerrado);
        fechaPicker.setDisable(cerrado);
        hora.setDisable(cerrado);
        precioField.setDisable(cerrado);
        capacidad.setDisable(cerrado);

        btnGuardar.setDisable(!administrador || cerrado);
        btnCancelar.setDisable(!administrador || !programado);
        btnFinalizar.setDisable(!administrador || !programado || !p.puedeFinalizar());

        if(p==null){

            estadoInfo.setText(
                    "Seleccione un partido para consultar su estado."
            );

        }else if(cerrado){

            String detalle="Partido " + p.getEstado().toLowerCase(java.util.Locale.ROOT)
                    + ". Solo disponible para consulta.";

            if(p.getFechaCierre()!=null){

                detalle+="\nCierre: "+p.getFechaCierre()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            }

            if(p.getMotivoCancelacion()!=null){

                detalle+="\nMotivo: "+p.getMotivoCancelacion();
            }

            estadoInfo.setText(detalle);

        }else if(!p.puedeFinalizar()){

            estadoInfo.setText(
                    "Finalización disponible desde el "
                            +p.getFechaHora().toLocalDate()
                            .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))+"."
            );

        }else{

            estadoInfo.setText("El partido puede finalizarse.");
        }
    }

    private void iniciarRelojEstados(){

        relojEstados=new Timeline(
                new KeyFrame(Duration.seconds(15),evento->{

                    if(tabla.getScene()==null
                            || tabla.getScene().getWindow()==null
                            || !tabla.getScene().getWindow().isShowing()){

                        relojEstados.stop();

                        return;
                    }

                    actualizarAcciones();
                })
        );

        relojEstados.setCycleCount(Timeline.INDEFINITE);
        relojEstados.play();
    }

    private void abrirVista(String recurso,String titulo){

        try{

            Stage stage=(Stage)tabla.getScene().getWindow();

            FXMLLoader cargador=new FXMLLoader(
                    getClass().getResource(recurso)
            );

            Parent root=cargador.load();

            if(cargador.getController() instanceof BoletoController controlador){

                controlador.setUsuarioActual(
                        Sesion.getUsuarioActual()
                );
            }

            stage.setScene(new Scene(root));
            stage.setTitle(titulo);
            stage.sizeToScene();
            stage.centerOnScreen();

        }catch(Exception e){

            mensaje.setText("No se pudo abrir la pantalla solicitada.");
            e.printStackTrace();
        }
    }
}