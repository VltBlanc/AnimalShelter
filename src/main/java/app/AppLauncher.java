package app;

import app.ui.LoginFrame;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Label;

/**
 * Point d'entrée de l'application.
 */
public class AppLauncher extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Login Prototype");
        stage.setScene(new Scene(new Label("Vous savez dans l'ia, il y a le training set et le test set"), 320, 120));
        stage.show();
    }

    /**
     * Lance l'application JavaFX.
     *
     * @param args arguments de la ligne de commande
     */
    public static void main(String[] args) {
        Application.launch(LoginFrame.class, args);
        //launch(args);
    }
}