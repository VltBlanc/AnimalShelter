package app.ui;

import app.business.LoginFacade;
import app.business.exception.AuthenticationException;
import app.dto.LoginRequest;
import app.dto.UserDTO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Set;

/**
 * UI class for the controller of the  login window
 * @author emie
 */

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private LoginFacade loginFacade;
    /**
     * Sets the loginFacade of the loginController
     */
    public void setLoginFacade(LoginFacade facade) {
        this.loginFacade = facade;
    }
    /**
     * What happens when 'login' is clicked
     */
    @FXML
    private void onLoginClicked() {
        errorLabel.setText("");

        try{
        LoginRequest loginReq= new LoginRequest(usernameField.getText(),passwordField.getText());
            try {
                // TODO: réactiver quand la base est prête
                // UserDTO user = loginFacade.login(req);
                // showWelcome(user);
                showWelcome(new UserDTO(1, loginReq.username(), "Test", Set.of()));
            } catch (/*AuthenticationException |*/ IOException e ) {
                errorLabel.setText(e.getMessage());
            }
        }
        catch (IllegalArgumentException e ){
            errorLabel.setText("Veuillez remplir tous les champs.");
            errorLabel.setVisible(true);
            return;
        }
    }
    /**
     * What happens after a successful login, temporary
     */
    private void showWelcome(UserDTO user) throws IOException {
        URL fxml = getClass().getResource("/app/ui/welcome.fxml");
        Parent welcomeFxml = FXMLLoader.load(fxml);

        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.setTitle("Animal Shelter – Welcome " + user.username());
        stage.setScene(new Scene(welcomeFxml, 400, 300));
    }

}