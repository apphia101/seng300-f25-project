package Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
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

    // For two-click selection
    private Integer selectedRow = null;
    private Integer selectedCol = null;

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

                // Wrap the rectangle in a StackPane
                StackPane cell = new StackPane();
                cell.getChildren().add(square);

                final int r = row;
                final int c = col;
                cell.setOnMouseClicked(e -> handleSquareClick(r, c));

                chessGrid.add(cell, col, row);
            }
        }

        placePiece("/ChessPieces/white-rook.png", 7, 0);
        placePiece("/ChessPieces/white-knight.png", 7, 1);
        placePiece("/ChessPieces/white-bishop.png", 7, 2);
        placePiece("/ChessPieces/white-queen.png", 7, 3);
        placePiece("/ChessPieces/white-king.png", 7, 4);
        placePiece("/ChessPieces/white-bishop.png", 7, 5);
        placePiece("/ChessPieces/white-knight.png", 7, 6);
        placePiece("/ChessPieces/white-rook.png", 7, 7);
        for (int col = 0; col < SIZE; col++) {
            placePiece("/ChessPieces/white-pawn.png", 6, col);
        }

        // Black pieces
        placePiece("/ChessPieces/black-rook.png", 0, 0);
        placePiece("/ChessPieces/black-knight.png", 0, 1);
        placePiece("/ChessPieces/black-bishop.png", 0, 2);
        placePiece("/ChessPieces/black-queen.png", 0, 3);
        placePiece("/ChessPieces/black-king.png", 0, 4);
        placePiece("/ChessPieces/black-bishop.png", 0, 5);
        placePiece("/ChessPieces/black-knight.png", 0, 6);
        placePiece("/ChessPieces/black-rook.png", 0, 7);
        for (int col = 0; col < SIZE; col++) {
            placePiece("/ChessPieces/black-pawn.png", 1, col);
        }



    }
    private javafx.scene.Node getNodeFromGridPane(GridPane gridPane, int col, int row) {
        for (javafx.scene.Node node : gridPane.getChildren()) {
            if (GridPane.getColumnIndex(node) == col && GridPane.getRowIndex(node) == row) {
                return node;
            }
        }
        return null;
    }

    public void placePiece(String imagePath, int row, int col) {
        // Load the square from the GridPane
        StackPane square = (StackPane) getNodeFromGridPane(chessGrid, col, row);

        // Clear old piece if any
        //square.getChildren().clear();

        // Create image view
        ImageView imageView = new ImageView(new Image(imagePath));
        imageView.setFitWidth(TILE_SIZE);
        imageView.setFitHeight(TILE_SIZE);
        imageView.setPreserveRatio(true);

        // Put the image on the square
        square.getChildren().add(imageView);
    }
    // Load image from resources








    private void handleSquareClick(int row, int col) {
        // First click: store starting square
        if (selectedRow == null || selectedCol == null) {
            selectedRow = row;
            selectedCol = col;
            System.out.println("Selected FROM square: (" + row + ", " + col + ")");
            return;
        }

        // Second click: we now have FROM and TO
        int fromRow = selectedRow;
        int fromCol = selectedCol;
        int toRow = row;
        int toCol = col;

        System.out.println("Move from (" + fromRow + ", " + fromCol + ") to (" + toRow + ", " + toCol + ")");




        // Reset selection so the next click starts a new pair
        selectedRow = null;
        selectedCol = null;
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



