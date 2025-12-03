package Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.event.ActionEvent;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.util.Duration;


public class TicTacToeController {

    private boolean xTurn = true; // true = X's turn, false = O's turn
    private Timeline dotAnimation;       // for the ... animation

    @FXML private GridPane ticTacToeGrid;
    @FXML private Label searchLabel;

    @FXML private VBox chatPanel;
    @FXML private Button queueButton;
    @FXML private Label opponentLabel;
    @FXML private Label userLabel;
    @FXML private VBox chatMessagesBox;
    @FXML private TextField chatInputField;

    @FXML
    public void initialize() {
        // board should not be interactable at the start
        if (ticTacToeGrid != null) {
            ticTacToeGrid.setDisable(true);
        }

        // chat hidden initially
        chatPanel.setVisible(false);
        chatPanel.setManaged(false);

        // labels
        userLabel.setText(UserSession.getUsername()); // or "Guest"
        opponentLabel.setText("Opponent");

        // ensure search label is hidden
        if (searchLabel != null) {
            searchLabel.setVisible(false);
            searchLabel.setManaged(false);
        }
    }

    @FXML
    private void handleQueue(ActionEvent e) {
        // hide queue button
        queueButton.setVisible(false);
        queueButton.setManaged(false);

        // show "Searching for game" label
        searchLabel.setText("Searching for game");
        searchLabel.setVisible(true);
        searchLabel.setManaged(true);

        // keep board disabled while searching
        ticTacToeGrid.setDisable(true);

        // DOT DOT DOT animation
        dotAnimation = new Timeline(
                new KeyFrame(Duration.ZERO,          ev -> searchLabel.setText("Searching for game")),
                new KeyFrame(Duration.millis(400),   ev -> searchLabel.setText("Searching for game.")),
                new KeyFrame(Duration.millis(800),   ev -> searchLabel.setText("Searching for game..")),
                new KeyFrame(Duration.millis(1200),  ev -> searchLabel.setText("Searching for game..."))
        );
        dotAnimation.setCycleCount(Timeline.INDEFINITE);
        dotAnimation.play();

        // 2-second wait
        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(ev -> {
            // stop animation
            dotAnimation.stop();

            // hide searching label
            searchLabel.setVisible(false);
            searchLabel.setManaged(false);

            // show chat panel
            chatPanel.setVisible(true);
            chatPanel.setManaged(true);

            // now allow board interaction
            ticTacToeGrid.setDisable(false);

            System.out.println("Game found! You can play now.");
        });

        pause.play();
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

        // Don't allow overwriting a square
        if (clicked.getText() != null && !clicked.getText().isEmpty()) {
            return;
        }

        // Set text based on whose turn it is
        if (xTurn) {
            clicked.setText("X");
        } else {
            clicked.setText("O");
        }
        clicked.setStyle("-fx-font-size: 36px; -fx-font-weight: bold;");

        // Switch turn
        xTurn = !xTurn;


        String id = clicked.getId();   // example: "b12"

        // extract row and column from the ID
        int row = Character.getNumericValue(id.charAt(1));
        int col = Character.getNumericValue(id.charAt(2));
        if (winCheck(event, row, col)){
            System.out.println("someone won!");
            //TODO end game somehow
        }
        System.out.println("Clicked square: (" + row + ", " + col + ")");
    }

    //TODO make it check for win
    public Boolean winCheck(ActionEvent event, int row, int col) {
        return Boolean.FALSE;
    }


}

