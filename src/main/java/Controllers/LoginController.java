package Controllers;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.fxml.FXMLLoader;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private void handleGuestLogin(ActionEvent event) throws Exception {
        // Set the session name
        UserSession.setUsername("Guest");

        // Switch to the main page
        Parent newRoot = FXMLLoader.load(getClass().getResource("/Controllers/Main-page.fxml"));

        Scene scene = ((Node) event.getSource()).getScene();
        scene.setRoot(newRoot);
    }


    @FXML
    private void handleLogin(ActionEvent event) throws Exception {


        // Save username in global session
        UserSession.setUsername(usernameField.getText());

        // Load main page
        Parent newRoot = FXMLLoader.load(getClass().getResource("Main-page.fxml"));

        Scene scene = ((Node) event.getSource()).getScene();
        scene.setRoot(newRoot);

        Stage stage = (Stage) scene.getWindow();
        stage.setMaximized(true);
    }
}


