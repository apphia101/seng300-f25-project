package Controllers;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.event.ActionEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.layout.StackPane;
import javafx.scene.Node;
import javafx.scene.effect.DropShadow;
import javafx.util.Duration;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;



public class ChessPageController {

    // For two-click selection
    private Integer selectedRow = null;
    private Integer selectedCol = null;
    private Rectangle selectedPiece = null;
    private Timeline dotAnimation;


    @FXML private GridPane chessGrid;

    @FXML private Label searchLabel;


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

        // board should not be interactable at the start
        if (chessGrid != null) {
            chessGrid.setDisable(true);
        }

        // ensure initial visibility matches FXML
        if (chatPanel != null) {
            chatPanel.setVisible(false);
            chatPanel.setManaged(false);
        }

    }

    private void generateChessBoard() {
        chessGrid.getChildren().clear();
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {

                Rectangle base = new Rectangle(TILE_SIZE, TILE_SIZE);
                boolean light = (row + col) % 2 == 0;
                base.setFill(light ? Color.BEIGE : Color.SADDLEBROWN);

                squares[row][col] = base;

                // Highlight overlay (same size, transparent, inside the StackPane)
                Rectangle highlight = new Rectangle(TILE_SIZE, TILE_SIZE);
                highlight.setFill(Color.TRANSPARENT);
                highlight.setStroke(null);
                highlight.setStrokeWidth(3);

                // Store overlay using userData
                highlight.setUserData("HL-" + row + "-" + col);

                StackPane cell = new StackPane(base, highlight);

                final int r = row;
                final int c = col;
                cell.setOnMouseClicked(e -> handleSquareClick(r, c));

                chessGrid.add(cell, col, row);
            }
        }

        // White pieces
        placePiece("/ChessPieces/white-rook.png",   7, 0);
        placePiece("/ChessPieces/white-knight.png", 7, 1);
        placePiece("/ChessPieces/white-bishop.png", 7, 2);
        placePiece("/ChessPieces/white-queen.png",  7, 3);
        placePiece("/ChessPieces/white-king.png",   7, 4);
        placePiece("/ChessPieces/white-bishop.png", 7, 5);
        placePiece("/ChessPieces/white-knight.png", 7, 6);
        placePiece("/ChessPieces/white-rook.png",   7, 7);
        for (int col = 0; col < SIZE; col++) {
            placePiece("/ChessPieces/white-pawn.png", 6, col);
        }

        // Black pieces
        placePiece("/ChessPieces/black-rook.png",   0, 0);
        placePiece("/ChessPieces/black-knight.png", 0, 1);
        placePiece("/ChessPieces/black-bishop.png", 0, 2);
        placePiece("/ChessPieces/black-queen.png",  0, 3);
        placePiece("/ChessPieces/black-king.png",   0, 4);
        placePiece("/ChessPieces/black-bishop.png", 0, 5);
        placePiece("/ChessPieces/black-knight.png", 0, 6);
        placePiece("/ChessPieces/black-rook.png",   0, 7);
        for (int col = 0; col < SIZE; col++) {
            placePiece("/ChessPieces/black-pawn.png", 1, col);
        }
    }


    private javafx.scene.Node getNodeFromGridPane(GridPane gridPane, int col, int row) {
        for (javafx.scene.Node node : gridPane.getChildren()) {
            Integer c = GridPane.getColumnIndex(node);
            Integer r = GridPane.getRowIndex(node);
            if (c != null && r != null && c == col && r == row) {
                return node;
            }
        }
        return null;
    }

    // Convenience: get the StackPane cell at (row, col)
    private StackPane getCell(int row, int col) {
        return (StackPane) getNodeFromGridPane(chessGrid, col, row);
    }

    public void placePiece(String imagePath, int row, int col) {
        // Load the square from the GridPane
        StackPane cell = getCell(row, col);
        if (cell == null) {
            System.err.println("No cell at (" + row + "," + col + ")");
            return;
        }

        // Create image view
        //
        Image img;
        try {
            img = new Image(getClass().getResourceAsStream(imagePath));
        } catch (Exception e) {
            System.err.println("Could not load image: " + imagePath);
            e.printStackTrace();
            return;
        }

        ImageView imageView = new ImageView(img);
        imageView.setFitWidth(TILE_SIZE);
        imageView.setFitHeight(TILE_SIZE);
        imageView.setPreserveRatio(true);

        // Put the image on the square
        cell.getChildren().add(imageView);
    }

    // Move the piece's ImageView from one cell to another
    //TODO make it so you can only move your turns piece
    private void movePiece(int fromRow, int fromCol, int toRow, int toCol) {
        StackPane fromCell = getCell(fromRow, fromCol);
        StackPane toCell   = getCell(toRow, toCol);

        if (fromCell == null || toCell == null) {
            System.out.println("Invalid cell in movePiece");
            return;
        }

        // Find the piece on the FROM cell
        ImageView piece = null;
        for (Node child : fromCell.getChildren()) {
            if (child instanceof ImageView) {
                piece = (ImageView) child;
                break;
            }
        }

        if (piece == null) {
            System.out.println("No piece on the selected FROM square.");
            return;
        }


        // Remove any existing piece on the DESTINATION cell
        toCell.getChildren().removeIf(n -> n instanceof ImageView);

        // Move piece: remove from fromCell, add to toCell
        fromCell.getChildren().remove(piece);
        toCell.getChildren().add(piece);

        System.out.println("Moved piece from (" + fromRow + ", " + fromCol + ") to (" + toRow + ", " + toCol + ")");
    }

    // TODO make it send locations to chess code
    private void handleSquareClick(int row, int col) {

        StackPane cell = getCell(row, col);

        // Find piece (ImageView) in this cell, if any
        Rectangle pieceInCell = null;
        for (Node child : cell.getChildren()) {
            if (child instanceof Rectangle iv) {
                pieceInCell = iv;
                break;
            }
        }

        // FIRST CLICK: select FROM square (must have a piece)
        if (selectedRow == null || selectedCol == null) {

            if (pieceInCell == null) {
                System.out.println("Clicked empty square at (" + row + ", " + col + "), nothing selected.");
                return;
            }

            // remove highlight from previously selected piece
            if (selectedPiece != null) {
                selectedPiece.setEffect(null);
            }

            selectedRow = row;
            selectedCol = col;
            selectedPiece = pieceInCell;

            //  highlight the PIECE
            DropShadow glow = new DropShadow();
            glow.setColor(Color.RED);
            glow.setRadius(25);
            selectedPiece.setEffect(glow);

            System.out.println("Selected FROM square: (" + row + ", " + col + ")");
            return;
        }

        // SECOND CLICK: TO square
        int fromRow = selectedRow;
        int fromCol = selectedCol;
        int toRow   = row;
        int toCol   = col;

        movePiece(fromRow, fromCol, toRow, toCol);
        //TODO check for win
        System.out.println("Move from (" + fromRow + ", " + fromCol + ") to (" + toRow + ", " + toCol + ")");

        // remove highlight from piece after move
        if (selectedPiece != null) {
            selectedPiece.setEffect(null);
            selectedPiece = null;
        }

        // reset for next selection
        selectedRow = null;
        selectedCol = null;
    }
    //TODO MAKE IT CHECK IF MOVES LEGAL
    private Boolean checkMovePiece(int fromRow, int fromCol, int toRow, int toCol) {

        return Boolean.TRUE;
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
        // show searching label
        searchLabel.setText("Looking for game...");
        searchLabel.setVisible(true);
        searchLabel.setManaged(true);

        // DOT-DOT-DOT animation (updates every 400ms) plays while looking for match
        dotAnimation = new Timeline(
                new KeyFrame(Duration.ZERO, e -> searchLabel.setText("Looking for game")),
                new KeyFrame(Duration.millis(400), e -> searchLabel.setText("Looking for game.")),
                new KeyFrame(Duration.millis(800), e -> searchLabel.setText("Looking for game..")),
                new KeyFrame(Duration.millis(1200), e -> searchLabel.setText("Looking for game..."))
        );
        dotAnimation.setCycleCount(Timeline.INDEFINITE);
        dotAnimation.play();

        //"SEARCHS" FOR GAME                DONT WANT TO WAIT, SET TO 0 \/
        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(e -> {
            searchLabel.setVisible(false);
            searchLabel.setManaged(false);

            // stop animation
            dotAnimation.stop();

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
            // now allow interacting with the board
            if (chessGrid != null) {
                chessGrid.setDisable(false);
            }

            System.out.println("Queued! Chat opened.");
        });
        pause.play();

        // safely show/enable the quitGame button after the scene is ready
        Platform.runLater(() -> {
            if (chessGrid == null || chessGrid.getScene() == null) return;
            Node n = chessGrid.getScene().lookup("#quitGame");
            if (n instanceof Button quitBtn) {
                // make it visible and managed so layout and hit-testing work
                quitBtn.setVisible(true);
                quitBtn.setManaged(true);
                // ensure it's enabled (not disabled by a parent or previous code)
                quitBtn.setDisable(false);
            }
        });
    }

    @FXML
    private void handleSendChat(ActionEvent event) {
        if (chatInputField == null || chatMessagesBox == null) return;

        String msg = chatInputField.getText();
        if (msg == null || msg.trim().isEmpty()) return;

        Label messageLabel = new Label( UserSession.getUsername()+ ": " + msg.trim());
        messageLabel.setWrapText(true);

        chatMessagesBox.getChildren().add(messageLabel);
        chatInputField.clear();
    }
}




