package ni.edu.uam.proyectoestadiouam.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ni.edu.uam.proyectoestadiouam.dao.GestionUsuarioDAO;
import ni.edu.uam.proyectoestadiouam.dao.GestionUsuarioDAO.FilaUsuario;
import ni.edu.uam.proyectoestadiouam.seguridad.Sesion;

import java.util.Locale;
import java.util.Objects;

public class UsuarioController {

    @FXML private TableView<FilaUsuario> tablaUsuarios;
    @FXML private TableColumn<FilaUsuario, Long> colId;
    @FXML private TableColumn<FilaUsuario, String> colUsuario;
    @FXML private TableColumn<FilaUsuario, String> colNombre;
    @FXML private TableColumn<FilaUsuario, String> colRol;
    @FXML private TableColumn<FilaUsuario, String> colEstado;

    @FXML private TextField txtBuscar;
    @FXML private TextField txtId;
    @FXML private TextField txtNombre;
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtClave;
    @FXML private ComboBox<String> cmbRol;

    @FXML private Label lblTotal;
    @FXML private Label lblActivos;
    @FXML private Label lblInactivos;
    @FXML private Label lblEstado;
    @FXML private Label lblModo;
    @FXML private Label lblDetalle;
    @FXML private Label lblMensaje;

    @FXML private Button btnCrear;
    @FXML private Button btnEliminar;
    @FXML private Button btnCambiarEstado;

    private final GestionUsuarioDAO dao = new GestionUsuarioDAO();

    private final ObservableList<FilaUsuario> usuarios =
            FXCollections.observableArrayList();

    private final FilteredList<FilaUsuario> usuariosFiltrados =
            new FilteredList<>(usuarios, usuario -> true);

    private boolean listadoDisponible;

    @FXML
    private void initialize() {

        if (!Sesion.puedeGestionarUsuarios()) {
            throw new SecurityException(
                    "Solo administración puede gestionar usuarios."
            );
        }

        cmbRol.getItems().setAll("ADMIN", "VENTA", "ACCESO");

        txtId.setEditable(false);

        configurarTabla();
        configurarBusqueda();

        tablaUsuarios.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, actual) ->
                        mostrarUsuario(actual));

        mostrarUsuario(null);
        actualizar();
    }

    private void configurarTabla() {

        colId.setCellValueFactory(fila ->
                new ReadOnlyObjectWrapper<>(fila.getValue().id()));

        colUsuario.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().usuario()));

        colNombre.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().nombre()));

        colRol.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().rol()));

        colEstado.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(
                        fila.getValue().activo() ? "ACTIVO" : "INACTIVO"
                ));

        colEstado.setCellFactory(columna -> new TableCell<>() {

            @Override
            protected void updateItem(String estado, boolean empty) {

                super.updateItem(estado, empty);

                setText(empty ? null : estado);
                setStyle("");

                if (!empty && estado != null) {

                    if ("ACTIVO".equals(estado)) {
                        setStyle("-fx-text-fill: #24684d; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #973b32; -fx-font-weight: bold;");
                    }
                }
            }
        });

        SortedList<FilaUsuario> usuariosOrdenados =
                new SortedList<>(usuariosFiltrados);

        usuariosOrdenados.comparatorProperty()
                .bind(tablaUsuarios.comparatorProperty());

        tablaUsuarios.setItems(usuariosOrdenados);

        tablaUsuarios.setPlaceholder(
                new Label("No se encontraron usuarios.")
        );
    }

    private void configurarBusqueda() {

        txtBuscar.textProperty().addListener(
                (observable, anterior, actual) -> {

                    String filtro = actual == null
                            ? ""
                            : actual.strip().toLowerCase(Locale.ROOT);

                    usuariosFiltrados.setPredicate(usuario -> {

                        if (filtro.isEmpty()) {
                            return true;
                        }

                        return String.valueOf(usuario.id()).equals(filtro)
                                || usuario.nombre().toLowerCase(Locale.ROOT)
                                .contains(filtro)
                                || usuario.usuario().toLowerCase(Locale.ROOT)
                                .contains(filtro);
                    });
                });
    }

    @FXML
    private void actualizar() {

        if (cargarUsuarios(null)) {
            mostrarMensaje(
                    "Lista de usuarios actualizada.",
                    "mensaje-exito"
            );
        }
    }

    private boolean cargarUsuarios(Long idSeleccionado) {

        try {

            var resultados = dao.listar();

            listadoDisponible = true;

            tablaUsuarios.getSelectionModel().clearSelection();
            usuarios.setAll(resultados);

            actualizarIndicadores();

            if (idSeleccionado != null) {

                usuariosFiltrados.stream()
                        .filter(u -> idSeleccionado.equals(u.id()))
                        .findFirst()
                        .ifPresent(u -> {
                            tablaUsuarios.getSelectionModel().select(u);
                            tablaUsuarios.scrollTo(u);
                        });
            }

            mostrarUsuario(
                    tablaUsuarios.getSelectionModel().getSelectedItem()
            );

            return true;

        } catch (RuntimeException e) {

            listadoDisponible = false;

            tablaUsuarios.getSelectionModel().clearSelection();
            usuarios.clear();

            lblTotal.setText("—");
            lblActivos.setText("—");
            lblInactivos.setText("—");

            mostrarUsuario(null);
            mostrarError(e);

            return false;
        }
    }

    private void actualizarIndicadores() {

        long activos = usuarios.stream()
                .filter(FilaUsuario::activo)
                .count();

        lblTotal.setText(String.valueOf(usuarios.size()));
        lblActivos.setText(String.valueOf(activos));

        lblInactivos.setText(
                String.valueOf(usuarios.size() - activos)
        );
    }

    private void mostrarUsuario(FilaUsuario usuario) {

        boolean seleccionado = usuario != null;

        txtClave.clear();

        txtNombre.setEditable(!seleccionado);
        txtUsuario.setEditable(!seleccionado);

        cmbRol.setDisable(seleccionado);
        txtClave.setDisable(seleccionado);

        if (seleccionado) {

            txtId.setText(String.valueOf(usuario.id()));
            txtNombre.setText(usuario.nombre());
            txtUsuario.setText(usuario.usuario());

            cmbRol.setValue(usuario.rol());

            lblEstado.setText(
                    usuario.activo() ? "ACTIVO" : "INACTIVO"
            );

            lblModo.setText("Datos del usuario seleccionado");

            lblEstado.setStyle(usuario.activo()
                    ? "-fx-text-fill: #24684d; -fx-font-weight: bold;"
                    : "-fx-text-fill: #973b32; -fx-font-weight: bold;");

            txtClave.setPromptText("Contraseña protegida");

        } else {

            txtId.clear();
            txtNombre.clear();
            txtUsuario.clear();

            cmbRol.getSelectionModel().clearSelection();

            lblEstado.setText("ACTIVO");
            lblEstado.setStyle(
                    "-fx-text-fill: #24684d; -fx-font-weight: bold;"
            );

            lblModo.setText("Registrar nuevo usuario");
            txtClave.setPromptText("Mínimo 10 caracteres");
        }

        actualizarBotones(usuario);
    }

    private void actualizarBotones(FilaUsuario usuario) {

        boolean seleccionado = usuario != null;

        var sesion = Sesion.getUsuarioActual();

        boolean administrador = sesion != null
                && sesion.isActivo()
                && "ADMIN".equals(sesion.getRol());

        boolean cuentaPropia = seleccionado
                && sesion != null
                && Objects.equals(usuario.id(), sesion.getId());

        boolean tieneHistorial = seleccionado
                && usuario.tieneHistorial();

        btnCrear.setDisable(
                !administrador || !listadoDisponible || seleccionado
        );

        btnEliminar.setDisable(
                !administrador || !listadoDisponible
                        || !seleccionado || cuentaPropia || tieneHistorial
        );

        btnCambiarEstado.setDisable(
                !administrador || !listadoDisponible
                        || !seleccionado || cuentaPropia
        );

        btnCambiarEstado.setText(
                seleccionado && !usuario.activo()
                        ? "Activar usuario"
                        : "Desactivar usuario"
        );

        if (cuentaPropia) {

            lblDetalle.setText(
                    "No puede eliminar ni desactivar su propia cuenta."
            );

        } else if (tieneHistorial) {

            lblDetalle.setText(
                    "Este usuario tiene operaciones asociadas. " +
                            "Puede cambiar su estado, pero no eliminarlo."
            );

        } else if (seleccionado) {

            lblDetalle.setText(
                    "Puede cambiar el estado o eliminar este usuario."
            );

        } else {

            lblDetalle.setText(
                    "Complete los campos para registrar un usuario."
            );
        }
    }

    @FXML
    private void nuevo() {

        tablaUsuarios.getSelectionModel().clearSelection();

        mostrarUsuario(null);

        lblMensaje.setText("");

        txtNombre.requestFocus();
    }

    @FXML
    private void crear() {

        if (tablaUsuarios.getSelectionModel().getSelectedItem() != null) {
            mostrarMensaje(
                    "Presione Nuevo usuario para registrar otra cuenta.",
                    "mensaje-error"
            );
            return;
        }

        Long id;

        try {

            id = dao.crear(
                    txtNombre.getText(),
                    txtUsuario.getText(),
                    txtClave.getText(),
                    cmbRol.getValue()
            );

        } catch (RuntimeException e) {

            mostrarError(e);
            return;
        }

        txtClave.clear();
        txtBuscar.clear();

        if (cargarUsuarios(id)) {

            mostrarMensaje(
                    "Usuario creado correctamente.",
                    "mensaje-exito"
            );

        } else {

            mostrarMensaje(
                    "Usuario creado. No se pudo actualizar la lista.",
                    "mensaje-error"
            );
        }
    }

    @FXML
    private void cambiarEstado() {

        FilaUsuario usuario =
                tablaUsuarios.getSelectionModel().getSelectedItem();

        if (usuario == null) {
            mostrarMensaje(
                    "Seleccione un usuario.",
                    "mensaje-error"
            );
            return;
        }

        boolean nuevoEstado = !usuario.activo();

        String accion = nuevoEstado ? "Activar" : "Desactivar";

        String detalle = nuevoEstado
                ? "El usuario podrá acceder nuevamente al sistema."
                : "El usuario no podrá iniciar sesión ni realizar nuevas " +
                "operaciones protegidas. Su historial se conservará.";

        if (!confirmar(
                accion + " usuario",
                "¿Desea " + accion.toLowerCase(Locale.ROOT)
                        + " a " + usuario.usuario() + "?",
                detalle)) {

            return;
        }

        try {

            dao.cambiarEstado(usuario.id(), nuevoEstado);

        } catch (RuntimeException e) {

            mostrarError(e);
            return;
        }

        if (cargarUsuarios(usuario.id())) {

            mostrarMensaje(
                    nuevoEstado
                            ? "Usuario activado correctamente."
                            : "Usuario desactivado correctamente.",
                    "mensaje-exito"
            );

        } else {

            mostrarMensaje(
                    "Estado actualizado. No se pudo recargar la lista.",
                    "mensaje-error"
            );
        }
    }

    @FXML
    private void eliminar() {

        FilaUsuario usuario =
                tablaUsuarios.getSelectionModel().getSelectedItem();

        if (usuario == null) {
            mostrarMensaje(
                    "Seleccione un usuario.",
                    "mensaje-error"
            );
            return;
        }

        if (!confirmar(
                "Eliminar usuario",
                "¿Desea eliminar a " + usuario.usuario() + "?",
                "La cuenta será eliminada permanentemente. " +
                        "Esta acción no se puede deshacer.")) {

            return;
        }

        try {

            dao.eliminar(usuario.id());

        } catch (RuntimeException e) {

            mostrarError(e);
            return;
        }

        if (cargarUsuarios(null)) {

            mostrarMensaje(
                    "Usuario eliminado correctamente.",
                    "mensaje-exito"
            );

        } else {

            mostrarMensaje(
                    "Usuario eliminado. No se pudo actualizar la lista.",
                    "mensaje-error"
            );
        }
    }

    private boolean confirmar(
            String titulo, String encabezado, String contenido) {

        ButtonType aceptar = new ButtonType(
                "Confirmar", ButtonBar.ButtonData.OK_DONE
        );

        ButtonType cancelar = new ButtonType(
                "Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE
        );

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);

        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        alerta.setContentText(contenido);

        alerta.getButtonTypes().setAll(aceptar, cancelar);

        alerta.initOwner(tablaUsuarios.getScene().getWindow());

        return alerta.showAndWait().orElse(cancelar) == aceptar;
    }

    private void mostrarMensaje(String mensaje, String estilo) {

        lblMensaje.getStyleClass().removeAll(
                "mensaje-exito",
                "mensaje-error",
                "mensaje-info"
        );

        lblMensaje.getStyleClass().add(estilo);

        lblMensaje.setText(mensaje);
    }

    private void mostrarError(RuntimeException e) {

        if (e instanceof IllegalArgumentException
                || e instanceof IllegalStateException
                || e instanceof SecurityException) {

            mostrarMensaje(
                    e.getMessage() == null
                            ? "No se pudo realizar la operación."
                            : e.getMessage(),
                    "mensaje-error"
            );

        } else {

            mostrarMensaje(
                    "No se pudo completar la operación. Revise la consola.",
                    "mensaje-error"
            );

            e.printStackTrace();
        }
    }

    @FXML
    private void volver() {

        txtClave.clear();

        Stage stage =
                (Stage) tablaUsuarios.getScene().getWindow();

        stage.close();
    }
}