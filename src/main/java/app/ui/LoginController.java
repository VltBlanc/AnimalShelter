package app.ui;
//import app.business.LoginFacade;
import app.dto.LoginRequest;
import app.dto.UserDTO;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
/**
 * UI class for the controller of the  login window
 * @author emie
 */

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    //private LoginFacade loginFacade;
    /*
    public void setLoginFacade(LoginFacade facade) {
        this.loginFacade = facade;
    } */
    /**
     * What happens when 'login' is clicked
     */
    @FXML
    private void onLoginClicked() {
        errorLabel.setText("");

        try{
        LoginRequest loginReq= new LoginRequest(usernameField.getText(),passwordField.getText());
        }
        catch (IllegalArgumentException e){
            errorLabel.setText("Veuillez remplir tous les champs.");
            errorLabel.setVisible(true);
            return;
        }
        try {
            showWelcome();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    //private void showWelcome(UserDTO user) throws IOException {
    //Il faudra qu'il s'adapte au user en vrai donc voilà
    /**
     * What happens after a successful login, temporary
     */
    private void showWelcome() throws IOException {

        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.setTitle("Animal Shelter – Welcome");
        stage.setScene(new Scene(new Label("Vous savez dans l'ia, il y a le training set et le test set"), 320, 120));
    }
}