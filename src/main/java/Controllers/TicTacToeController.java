package Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.event.ActionEvent;

public class TicTacToeController {

    @FXML private GridPane ticTacToeGrid;

    @FXML private VBox chatPanel;
    @FXML private Button queueButton;
    @FXML private Label opponentLabel;
    @FXML private Label userLabel;
    @FXML private VBox chatMessagesBox;
    @FXML private TextField chatInputField;

    @FXML
    public void initialize() {
        // build 3x3 grid into ticTacToeGrid here
        chatPanel.setVisible(false);
        chatPanel.setManaged(false);

        userLabel.setText(UserSession.getUsername()); // or "Guest"
        opponentLabel.setText("Opponent");
    }

    @FXML
    private void handleQueue(ActionEvent e) {
        queueButton.setVisible(false);
        queueButton.setManaged(false);

        chatPanel.setVisible(true);
        chatPanel.setManaged(true);
    }

    @FXML
    private void handleSendChat(ActionEvent e) {
        String msg = chatInputField.getText();
        if (msg == null || msg.trim().isEmpty()) return;
        Label l = new Label("You: " + msg.trim());
        l.setWrapText(true);
        chatMessagesBox.getChildren().add(l);
        chatInputField.clear();
    }

    @FXML
    private void handleSquareClick(ActionEvent event) {
        Button clicked = (Button) event.getSource();
        String id = clicked.getId();   // example: "b12"

        // extract row and column from the ID
        int row = Character.getNumericValue(id.charAt(1));
        int col = Character.getNumericValue(id.charAt(2));

        System.out.println("Clicked square: (" + row + ", " + col + ")");
    }

    // You can add game logic later (X/O turns, win check, reset, etc.)
}

