package ni.edu.uam.proyectoestadiouam;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import ni.edu.uam.proyectoestadiouam.database.JPAUtil;
import ni.edu.uam.proyectoestadiouam.dao.UsuarioDAO;
import ni.edu.uam.proyectoestadiouam.seguridad.Sesion;

public class Launcher {
    public static void main(String[] args) {
        Application.launch(PruebaModulo.class, args);
    }

    public static class PruebaModulo extends Application {
        @Override
        public void start(Stage stage) {
            try {
                JPAUtil.iniciar();
                new UsuarioDAO().crearUsuariosIniciales();
                stage.setScene(new Scene(FXMLLoader.load(Launcher.class.getResource("login.fxml"))));
                stage.setTitle("Estadio UAM - Inicio de sesión");
                stage.setResizable(false);
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
                Alert alerta = new Alert(Alert.AlertType.ERROR);
                alerta.setHeaderText("No se pudo iniciar el módulo");
                alerta.setContentText(e.getMessage());
                alerta.showAndWait();
                javafx.application.Platform.exit();
            }
        }

        @Override
        public void stop() {
            Sesion.cerrarSesion();
            JPAUtil.cerrar();
        }
    }
}
