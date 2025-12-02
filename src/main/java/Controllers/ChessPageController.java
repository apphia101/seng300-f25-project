package Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.ListView;
import javafx.scene.Node;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextFormatter;
import javafx.event.ActionEvent;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.Control;
import javafx.scene.control.Labeled;
import javafx.scene.control.TextArea;
import javafx.scene.control.ListView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.control.ListCell;
import javafx.scene.text.Text;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.HBox;

public class ChessPageController {

    @FXML private GridPane chessGrid;

    @FXML private Button queueButton;
    @FXML private VBox chatPanel;

    @FXML private Label opponentLabel;
    @FXML private Label userLabel;

    @FXML private VBox chatMessagesBox;
    @FXML private TextField chatInputField;

    private static final int SIZE = 8;
    private static final double TILE_SIZE = 90;
    private Rectangle[][] squares = new Rectangle[SIZE][SIZE];

    @FXML
    public void initialize() {
        generateChessBoard();

        // ensure initial visibility matches FXML
        if (chatPanel != null) {
            chatPanel.setVisible(false);
            chatPanel.setManaged(false);
        }
    }

    private void generateChessBoard() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {

                Rectangle square = new Rectangle(TILE_SIZE, TILE_SIZE);
                boolean light = (row + col) % 2 == 0;
                square.setFill(light ? Color.BEIGE : Color.SADDLEBROWN);

                squares[row][col] = square;

                final int r = row;
                final int c = col;
                square.setOnMouseClicked(e -> handleSquareClick(r, c));

                chessGrid.add(square, col, row);
            }
        }
    }

    private void handleSquareClick(int row, int col) {
        System.out.println("Clicked square at row " + row + ", col " + col);
    }

    // -----------------------
    // QUEUE + CHAT
    // -----------------------

    @FXML
    private void handleQueue(ActionEvent event) {
        // hide the queue button
        if (queueButton != null) {
            queueButton.setVisible(false);
            queueButton.setManaged(false);
        }

        // show the chat panel
        if (chatPanel != null) {
            chatPanel.setVisible(true);
            chatPanel.setManaged(true);
        }

        // set names
        if (userLabel != null) {
            userLabel.setText(UserSession.getUsername());  // assuming UserSession exists
        }
        if (opponentLabel != null) {
            opponentLabel.setText("Opponent");
        }

        System.out.println("Queued! Chat opened.");
    }

    @FXML
    private void handleSendChat(ActionEvent event) {
        if (chatInputField == null || chatMessagesBox == null) return;

        String msg = chatInputField.getText();
        if (msg == null || msg.trim().isEmpty()) return;

        Label messageLabel = new Label("You: " + msg.trim());
        messageLabel.setWrapText(true);

        chatMessagesBox.getChildren().add(messageLabel);
        chatInputField.clear();
    }
}



