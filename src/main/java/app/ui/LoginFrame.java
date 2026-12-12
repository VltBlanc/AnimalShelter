package app.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Point d'entrée de l'application.
 */
public class LoginFrame extends Application {

    @Override
    public void start(Stage stage) {
        URL fxml = getClass().getResource("/app/ui/login.fxml");
        FXMLLoader loader = new FXMLLoader(fxml);
        try {
            Parent log = loader.load(fxml);
            LoginController controller = loader.getController();
            stage.setTitle("Login Prototype");
            stage.setScene(new Scene(log, 500, 300));
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        //stage.setScene(new Scene(new Label("Vous savez dans l'ia, il y a le training set et le test set"), 320, 120));

    }

    /**
     * Lance l'application JavaFX.
     *
     * @param args arguments de la ligne de commande
     */
    public static void main(String[] args) {
        launch(args);
    }
}
