package app.ui;

import app.business.AuthenticationManager;
import app.business.LoginFacade;
import app.business.UserMapper;
import app.persistence.dao.UserDAO;
import app.persistence.factory.DAOFactory;
import app.persistence.postgresql.ConnectionProvider;
import app.persistence.postgresql.PostgreSQLDAOFactory;
import app.security.BCryptPasswordEncoder;
import app.security.PasswordEncoder;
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
            String url = envOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/animal_shelter");
            String user = envOrDefault("DB_USER", "postgres");
            String dbPassword = System.getenv().getOrDefault("DB_PASSWORD", "");
            ConnectionProvider connectionProvider = new ConnectionProvider(url, user, dbPassword);
            DAOFactory daoFactory = new PostgreSQLDAOFactory(connectionProvider);
            UserDAO userDAO = daoFactory.getUserDAO();

            PasswordEncoder encoder = new BCryptPasswordEncoder();

            AuthenticationManager manager = new AuthenticationManager(userDAO, encoder);
            UserMapper mapper = new UserMapper();
            LoginFacade facade = new LoginFacade(manager, mapper);

            Parent log = loader.load();
            LoginController controller = loader.getController();
            controller.setLoginFacade(facade);
            stage.setTitle("Login Prototype");
            stage.setScene(new Scene(log, 500, 300));
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static String envOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

}
