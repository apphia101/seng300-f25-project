package Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class ChessPageController {

    @FXML
    private GridPane chessGrid;

    @FXML
    private VBox chatMessagesBox;

    @FXML
    private TextField chatInputField;

    private static final int SIZE = 8;
    private static final double TILE_SIZE = 60;

    private Rectangle[][] squares = new Rectangle[SIZE][SIZE];
    private Rectangle selectedSquare = null;

    @FXML
    public void initialize() {
        generateChessBoard();
    }

    private void generateChessBoard() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {

                Rectangle square = new Rectangle(TILE_SIZE, TILE_SIZE);

                // alternating colors
                boolean light = (row + col) % 2 == 0;
                square.setFill(light ? Color.BEIGE : Color.SADDLEBROWN);

                // store reference
                squares[row][col] = square;

                // capture row/col for the lambda
                final int r = row;
                final int c = col;

                // make it clickable
                square.setOnMouseClicked(e -> handleSquareClick(r, c));

                chessGrid.add(square, col, row);
            }
        }

    }

    // -----------------------
    // CHAT HANDLING
    // -----------------------

    @FXML
    private void handleSendChat(javafx.event.ActionEvent event) {
        if (chatInputField == null || chatMessagesBox == null) return;

        String text = chatInputField.getText();
        if (text == null || text.trim().isEmpty()) {
            return; // ignore empty
        }

        addChatMessage(UserSession.getUsername(), text.trim());
        chatInputField.clear();
    }


    private void addChatMessage(String sender, String message) {
        Label label = new Label(sender + ": " + message);
        label.setWrapText(true);
        chatMessagesBox.getChildren().add(label);

        //NOT NEEDED
        label = new Label("Opponent: beep boop");
        label.setWrapText(true);
        chatMessagesBox.getChildren().add(label);

    }

    @FXML
    private void handleSquareClick(int row, int col) {
        // clear previous selection


        System.out.println("Clicked square at row " + row + ", col " + col);
    }
    @FXML
    private void handleQueue(javafx.event.ActionEvent event) {
        System.out.println("Queue button clicked for Chess!");
        // later: call matchmaking / queue logic here
    }
}


