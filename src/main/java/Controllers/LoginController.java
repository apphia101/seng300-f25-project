package Controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.event.ActionEvent;
import javafx.stage.Stage;

public class LoginController {

    // Runs when Login button clicked
    @FXML
    private void handleLogin(ActionEvent event) throws Exception {

        Parent newRoot = FXMLLoader.load(getClass().getResource("Main-page.fxml"));

        // Get the current scene (same window)
        Scene scene = ((Node) event.getSource()).getScene();

        // Replace the root node → page switch
        scene.setRoot(newRoot);

        // Optional: go fullscreen
        Stage stage = (Stage) scene.getWindow();

        stage.setMaximized(true);
    }

}

