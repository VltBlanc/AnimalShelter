package app.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * UI class for the login window
 * @author emie
 */
public class LoginFrame extends Application {

    /**
     * Sets up the login window when LoginFrame.launch() is used
     * @param stage is where in javaFX everything is going to appear
     */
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
    }

}
