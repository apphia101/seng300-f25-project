// Updated ChessPageController with enforced turn-based logic

package Controllers;

import core_logic.*;
import games.PieceColour;
import games.chess.*;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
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
import javafx.util.Duration;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;

public class ChessPageController {
    private Chess chess;
    private Board board;

    private Integer selectedRow = -1;
    private Integer selectedCol = -1;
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

    private boolean waitingForFirstClick = true;
    private int currentRow;
    private int currentCol;

    private PieceColour currentTurn = PieceColour.WHITE;

    @FXML
    public void initialize() {
        generateChessBoard();
        chess = new Chess();
        chess.initializeBoard();
        board = chess.getBoard();

        if (chessGrid != null) chessGrid.setDisable(true);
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

                Rectangle highlight = new Rectangle(TILE_SIZE, TILE_SIZE);
                highlight.setFill(Color.TRANSPARENT);

                StackPane cell = new StackPane(base, highlight);
                final int r = row;
                final int c = col;
                cell.setOnMouseClicked(e -> handleSquareClick(r, c));
                chessGrid.add(cell, col, row);
            }
        }

        placePiece("/ChessPieces/white-rook.png",7,0);
        placePiece("/ChessPieces/white-knight.png",7,1);
        placePiece("/ChessPieces/white-bishop.png",7,2);
        placePiece("/ChessPieces/white-queen.png",7,3);
        placePiece("/ChessPieces/white-king.png",7,4);
        placePiece("/ChessPieces/white-bishop.png",7,5);
        placePiece("/ChessPieces/white-knight.png",7,6);
        placePiece("/ChessPieces/white-rook.png",7,7);
        for (int col = 0; col < SIZE; col++) placePiece("/ChessPieces/white-pawn.png",6,col);

        placePiece("/ChessPieces/black-rook.png",0,0);
        placePiece("/ChessPieces/black-knight.png",0,1);
        placePiece("/ChessPieces/black-bishop.png",0,2);
        placePiece("/ChessPieces/black-queen.png",0,3);
        placePiece("/ChessPieces/black-king.png",0,4);
        placePiece("/ChessPieces/black-bishop.png",0,5);
        placePiece("/ChessPieces/black-knight.png",0,6);
        placePiece("/ChessPieces/black-rook.png",0,7);
        for (int col = 0; col < SIZE; col++) placePiece("/ChessPieces/black-pawn.png",1,col);
    }

    private StackPane getCell(int row, int col) {
        for (Node node : chessGrid.getChildren()) {
            Integer c = GridPane.getColumnIndex(node);
            Integer r = GridPane.getRowIndex(node);
            if (c != null && r != null && c == col && r == row) return (StackPane) node;
        }
        return null;
    }

    public void placePiece(String img, int row, int col) {
        StackPane cell = getCell(row,col);
        if (cell == null) return;
        ImageView v = new ImageView(new Image(getClass().getResourceAsStream(img)));
        v.setFitWidth(TILE_SIZE);
        v.setFitHeight(TILE_SIZE);
        cell.getChildren().add(v);
    }

    public void removePiece(int row, int col) {
        StackPane cell = getCell(row,col);
        cell.getChildren().removeIf(n -> n instanceof ImageView);
    }

    private void setCellHighlight(int row, int col, boolean on) {
        StackPane cell = getCell(row,col);
        if (cell == null) return;
        Rectangle hl = (Rectangle) cell.getChildren().get(1);
        hl.setFill(on ? Color.color(1,0,0,0.4) : Color.TRANSPARENT);
    }

    private void movePiece(int fr, int fc, int tr, int tc) {
        StackPane from = getCell(fr,fc);
        StackPane to = getCell(tr,tc);
        ImageView piece = null;
        for (Node n : from.getChildren()) if (n instanceof ImageView) piece = (ImageView)n;
        if (piece == null) return;
        to.getChildren().removeIf(n -> n instanceof ImageView);
        from.getChildren().remove(piece);
        to.getChildren().add(piece);
    }

    private void handleSquareClick(int row, int col) {
        if(waitingForFirstClick==true){
            Position p = new Position(row,col);
            BoardCell c = board.getCell(p);



            ChessPiece cp = (ChessPiece) c.getPiece();
            setCellHighlight(row, col, true);
            System.out.println("Clicked square at row " + row + ", col " + col);
            /**
             * first segment of code (first click)
             */
            //get piece
            Position posFrom = new Position(row,col);
            BoardCell cell = board.getCell(posFrom);
            if(cell.getPiece()==null) {
                System.out.println("Your first click does not have a piece");
                setCellHighlight(row, col, false);
                return;
            }else if (cp.getColour() != currentTurn) { //not player's turn
                System.out.println("not your turn");
                setCellHighlight(row, col, false);
                return;
            }
            Piece piece = cell.getPiece();//getting the piece in the cell

            currentRow = row;
            currentCol = col;
            //TODO then probably highlight the cell here

            waitingForFirstClick = false;
        } else if (waitingForFirstClick==false) {
            System.out.println("second Clicked square at row " + row + ", col " + col);
            /**
             * second segment of code (second click)
             */

            setCellHighlight(currentRow, currentCol, false);
            //getting the first cell clicked
            Position posFrom = new Position(currentRow,currentCol);
            BoardCell currentCell = board.getCell(posFrom);
            Piece piece = currentCell.getPiece();
            ChessPiece chessPieceCurrent = (ChessPiece) piece;

            //getting the second cell clicked
            Position posTo = new Position(row, col);
            BoardCell newCell = board.getCell(posTo);
            Piece newPiece = newCell.getPiece();
            ChessPiece chessPieceNew = (ChessPiece) newPiece;

            //create Move
            Move move = new Move(posFrom, posTo);

            if (board.getCell(posTo).isEmpty()) { //first click: Piece, second click: empty
                if(chess.isValidMove(move) || (currentCell.getPiece() instanceof King)){
                    if(chess.isPinned(currentRow, currentCol, row, col)){
                        waitingForFirstClick = true;
                        return;
                    }else{

                        removePiece(row, col);

                        newCell.setPiece(piece);
                        placePiece(chessPieceCurrent.getImage(), row, col);
                        ((ChessPiece) piece).callMoveTo(posTo);

                        currentCell.removePiece();
                        removePiece(currentRow, currentCol);


                        if (newCell.getPiece() instanceof Pawn && (newCell.getPosition().getRow() == 0 || newCell.getPosition().getRow() == 7)) {//PAWN PROMOTION
                            ChessPiece pawn = (ChessPiece) newCell.getPiece();
                            chess.addCapturedPiece(pawn);
                            Queen q = new Queen(((Pawn) newCell.getPiece()).getColour());
                            removePiece(row, col);
                            newCell.setPiece(q);

                            ChessPiece chessPieceNew2 = (ChessPiece) newCell.getPiece();
                            placePiece(chessPieceNew2.getImage(), newCell.getPosition().getRow(), newCell.getPosition().getColumn());
                            chess.addPieceForTest(q, row, col);
                        }
                    }
                    chess.isCheck();
                    if (chess.isCheckMate()){
                        System.out.println("CHECKMATE: " + ((ChessPiece) piece).getColour() + " WINS");
                        winningPopUp(currentTurn);
                        return;
                    }
                    if (chess.isStalemate((ChessPiece) piece)){
                        System.out.println("STALEMATE");
                        return;
                    }
                }else{
                    waitingForFirstClick = true;
                    return;
                }

            } else if (!board.getCell(posTo).isEmpty()) { //first click: Piece, second click: has a piece
                if(chess.isValidMove(move)){
                    if(chess.isPinned(currentRow, currentCol, row, col)){
                        waitingForFirstClick = true;
                        return;
                    }else{
                        if(currentRow == row && currentCol == col) { //if first and second click is the same cell
                            System.out.println("You clicked the same cell twice");
                            waitingForFirstClick = true;
                            return;
                        } else if (chessPieceCurrent.getColour() == chessPieceNew.getColour()) { //if first and second piece are the same color
                            System.out.println("You tried moving your piece into one of your pieces");
                            waitingForFirstClick = true;
                            return;
                        } else if (chessPieceCurrent.getColour() != chessPieceNew.getColour()) { //if first and second pieces are different color
                            //capturing

                            newCell.setPiece(piece); //placing piece on actual board

                            removePiece(row, col); //remove picture of old piece on the new cell
                            placePiece(chessPieceCurrent.getImage(), row, col); //placing image of the new piece on new cell
                            ((ChessPiece) piece).callMoveTo(posTo);
                            chess.addCapturedPiece(chessPieceNew);


                            currentCell.removePiece(); //removing piece on current cell because it moved
                            removePiece(currentRow, currentCol);

                            if (newCell.getPiece() instanceof Pawn && (newCell.getPosition().getRow() == 0 || newCell.getPosition().getRow() == 7)) {
                                ChessPiece pawn = (ChessPiece) newCell.getPiece();
                                chess.addCapturedPiece(pawn);
                                Queen q = new Queen(((Pawn) newCell.getPiece()).getColour());
                                removePiece(row, col);
                                newCell.setPiece(q);

                                ChessPiece chessPieceNew2 = (ChessPiece) newCell.getPiece();
                                placePiece(chessPieceNew2.getImage(), newCell.getPosition().getRow(), newCell.getPosition().getColumn());
                                chess.addPieceForTest(q, row, col);

                            }
                        }
                        chess.isCheck();
                        System.out.println(chess.isCheckMate());
                        if (chess.isCheckMate()){
                            System.out.println("CHECKMATE: " + ((ChessPiece) piece).getColour() + " WINS");
                            winningPopUp(currentTurn);
                            return;
                        }
                        if (chess.isStalemate((ChessPiece) piece)){
                            System.out.println("STALEMATE TIED");
                            return;
                        }
                    }

                }else{
                    waitingForFirstClick = true;
                    return;
                }
            }
            if(currentTurn == PieceColour.WHITE){
                currentTurn = PieceColour.BLACK;
            } else if (currentTurn == PieceColour.BLACK) {
                currentTurn = PieceColour.WHITE;
            }
            waitingForFirstClick = true;
        }
    }

    @FXML
    private void handleQueue(ActionEvent e) {
        queueButton.setVisible(false);
        queueButton.setManaged(false);

        searchLabel.setText("Looking for game...");
        searchLabel.setVisible(true);
        searchLabel.setManaged(true);

        dotAnimation = new Timeline(
                new KeyFrame(Duration.ZERO,e2 -> searchLabel.setText("Looking for game")),
                new KeyFrame(Duration.millis(400),e2 -> searchLabel.setText("Looking for game.")),
                new KeyFrame(Duration.millis(800),e2 -> searchLabel.setText("Looking for game..")),
                new KeyFrame(Duration.millis(1200),e2 -> searchLabel.setText("Looking for game..."))
        );
        dotAnimation.setCycleCount(Timeline.INDEFINITE);
        dotAnimation.play();

        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(ex -> {
            searchLabel.setVisible(false);
            searchLabel.setManaged(false);
            dotAnimation.stop();

            chatPanel.setVisible(true);
            chatPanel.setManaged(true);

            userLabel.setText(UserSession.getUsername());
            opponentLabel.setText("Opponent");

            chessGrid.setDisable(false);
        });
        pause.play();
    }

    @FXML
    private void handleSendChat(ActionEvent e) {
        String msg = chatInputField.getText();
        if (msg == null || msg.trim().isEmpty()) return;
        Label l = new Label(UserSession.getUsername()+": "+msg.trim());
        chatMessagesBox.getChildren().add(l);
        chatInputField.clear();
    }
    private void winningPopUp(PieceColour winner) {
        // Create root pane for popup
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.7);");

        // Load winner image
        String imgPath = (winner == currentTurn) ? "/winner.png" : "/loser.png";
        ImageView imgView = new ImageView(new Image(getClass().getResourceAsStream(imgPath)));
        imgView.setFitWidth(200);
        imgView.setFitHeight(200);

        Label message = new Label(winner == currentTurn ? "You Win!" : "You Lose!");
        message.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        VBox content = new VBox(20, imgView, message);
        content.setAlignment(javafx.geometry.Pos.CENTER);
        overlay.getChildren().add(content);

        // Add overlay on top of the current scene root
        Scene scene = chessGrid.getScene();
        if (scene.getRoot() instanceof StackPane root) {
            root.getChildren().add(overlay);
        } else {
            // Wrap existing root in a StackPane
            Parent oldRoot = scene.getRoot();
            StackPane newRoot = new StackPane(oldRoot, overlay);
            scene.setRoot(newRoot);
        }

        // Close after 10 seconds or on click
        PauseTransition wait = new PauseTransition(Duration.seconds(10));
        wait.setOnFinished(e -> returnToHome());
        wait.play();

        overlay.setOnMouseClicked(e -> returnToHome());
    }


    private void returnToHome() {
        try {
            Parent homeRoot = FXMLLoader.load(getClass().getResource("Main-page.fxml"));
            chessGrid.getScene().setRoot(homeRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}