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
import network.*;
import core_logic.*;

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


        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        // Authenticate via GameServer
        GameServer server = GameServer.getInstance();
        if (!server.authenticate(username, password)) {
            System.out.println("Invalid credentials.");
            return;
        }

        // Create Player & Client
        Player currentUser = new Player(0, username, password); // fetch actual ID from DB
        Client currentClient = new Client(currentUser);
        currentClient.connectToServer();
        UserSession.setClient(currentClient); // save globally for other controllers

        // Switch scene
        Parent newRoot = FXMLLoader.load(getClass().getResource("Main-page.fxml"));
        Scene scene = ((Node) event.getSource()).getScene();
        scene.setRoot(newRoot);
        ((Stage) scene.getWindow()).setMaximized(true);
    }
}


