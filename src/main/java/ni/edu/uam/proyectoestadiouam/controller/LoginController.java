package ni.edu.uam.proyectoestadiouam.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ni.edu.uam.proyectoestadiouam.dao.UsuarioDAO;
import ni.edu.uam.proyectoestadiouam.model.Usuario;
import ni.edu.uam.proyectoestadiouam.controller.BoletoController;
import ni.edu.uam.proyectoestadiouam.seguridad.Sesion;
import java.net.URL;
import java.io.IOException;

public class LoginController {
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtClave;
    @FXML private Label lblMensaje;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    @FXML
    private void iniciarSesion() {
        lblMensaje.setText("");
        lblMensaje.setStyle("-fx-text-fill: #923b35;");
        String usuario = txtUsuario.getText().trim();
        String clave = txtClave.getText();
        if (usuario.isEmpty() || clave.isEmpty()) {
            lblMensaje.setText("Ingrese el usuario y la contraseña.");
            return;
        }
        try {
            Usuario encontrado = usuarioDAO.autenticar(usuario, clave);
            txtClave.clear();
            if (encontrado == null) {
                lblMensaje.setText("Usuario o contraseña incorrectos.");
                return;
            }
            lblMensaje.setText("");
            Sesion.iniciarSesion(encontrado);
            abrirVentanaPrincipal();

        } catch (Exception e) {
            Sesion.cerrarSesion();
            txtClave.clear();
            lblMensaje.setStyle("-fx-text-fill: #923b35;");
            lblMensaje.setText("No se pudo iniciar sesión. Revise la consola.");
            e.printStackTrace();
        }
    }

    private void abrirVentanaPrincipal() throws IOException {
        Stage stage = (Stage) txtUsuario.getScene().getWindow();
        String rol = Sesion.getUsuarioActual().getRol();
        String ubicacionFXML;
        String titulo;
        switch (rol) {
            case "ADMIN":
                ubicacionFXML = "/ni/edu/uam/proyectoestadiouam/partidos.fxml";
                titulo = "Estadio UAM - Administración";
                break;

            case "VENTA":
                ubicacionFXML = "/ni/edu/uam/proyectoestadiouam/boletos.fxml";
                titulo = "Estadio UAM - Ventas";
                break;

            case "ACCESO":
                // Agregar la ubicación del FXML de control de acceso.
                ubicacionFXML = "/ni/edu/uam/proyectoestadiouam/acceso.fxml";
                titulo = "Estadio UAM - Control de acceso";
                break;

            default:
                throw new SecurityException("Rol no autorizado.");
        }

        URL vista = getClass().getResource(ubicacionFXML);
        if (vista == null) {
            Sesion.cerrarSesion();
            lblMensaje.setStyle("-fx-text-fill: #923b35;");
            lblMensaje.setText("La interfaz correspondiente al rol no está disponible.");
            return;
        }

        FXMLLoader cargador = new FXMLLoader(vista);
        Parent root = cargador.load();
        if (cargador.getController() instanceof BoletoController boletoController) {
            boletoController.setUsuarioActual(Sesion.getUsuarioActual());
        }
        stage.setScene(new Scene(root));
        stage.setTitle(titulo);
        stage.sizeToScene();
        stage.centerOnScreen();
    }
}
