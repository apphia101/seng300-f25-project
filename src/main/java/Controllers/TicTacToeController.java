package Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class TicTacToeController {

    @FXML private Button cell00;
    @FXML private Button cell01;
    @FXML private Button cell02;
    @FXML private Button cell10;
    @FXML private Button cell11;
    @FXML private Button cell12;
    @FXML private Button cell20;
    @FXML private Button cell21;
    @FXML private Button cell22;

    @FXML
    private void handleQueue(javafx.event.ActionEvent event) {
        System.out.println("Queue button clicked for TicTacToe!");
        // later: call matchmaking / queue logic here
    }

    // You can add game logic later (X/O turns, win check, reset, etc.)
}

