package Controllers;

import core_logic.*;
import games.PieceColour;
import games.chess.*;
import javafx.animation.PauseTransition;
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
    private Chess chess;
    private Board board;
    // For two-click selection
    private Integer selectedRow = -1;
    private Integer selectedCol = -1;
    private Rectangle selectedPiece = null;
    private Timeline dotAnimation;
    private int currentRow;
    private int currentCol;

    @FXML private GridPane chessGrid;

    @FXML private Label searchLabel;


    @FXML private Button queueButton;
    @FXML private VBox chatPanel;

    @FXML private Label opponentLabel;
    @FXML private Label userLabel;

    @FXML private VBox chatMessagesBox;
    @FXML private TextField chatInputField;
    private boolean waitingForFirstClick = true;
//    Chess chess = new Chess();
//    Board board = chess.getBoard();

    private static final int SIZE = 8;
    private static final double TILE_SIZE = 90;
    private Rectangle[][] squares = new Rectangle[SIZE][SIZE];

    @FXML
    public void initialize() {
        generateChessBoard();
        chess = new Chess();
        chess.initializeBoard();
        //Chess chess = new Chess();
        board = chess.getBoard();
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
    public void removePiece(int row, int col) {
        StackPane toCell = getCell(row, col);
        toCell.getChildren().removeIf(n->n instanceof ImageView);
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
        if(waitingForFirstClick==true){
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
                if(chess.isValidMove(move)){
                    if(chess.isPinned(currentRow, currentCol, row, col)){
                        waitingForFirstClick = true;
                        return;
                    }else {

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
                        return;
                    }
                    if (chess.isStalemate((ChessPiece) piece)){
                        System.out.println("STALEMATE");
                        return;
                    }
                }
            } else if (!board.getCell(posTo).isEmpty()) { //first click: Piece, second click: has a piece
                if(chess.isValidMove(move)){
                    if(chess.isPinned(currentRow, currentCol, row, col)){
                        waitingForFirstClick = true;
                        return;
                    }else{
                    if(currentRow == row && currentCol == col) { //if first and second click is the same cell
                        System.out.println("You clicked the same cell twice");
                        return;
                    } else if (chessPieceCurrent.getColour() == chessPieceNew.getColour()) { //if first and second piece are the same color
                        System.out.println("You tried moving your piece into one of your pieces");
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
                            return;
                        }
                        if (chess.isStalemate((ChessPiece) piece)){
                            System.out.println("STALEMATE TIED");
                            return;
                        }
                    }
                }
            }
            waitingForFirstClick = true;
        }
    }
//        System.out.println("Clicked square at row " + row + ", col " + col);
//        // First click: store starting square
//        Position newPos = new Position(row, col);
//        BoardCell cellNew = board.getCell(newPos);
//        if(cellNew.getPiece() instanceof Queen){
//            System.out.println("THIS IS A QUEEN PIECE");
//        }
//        if (selectedRow == -1 || selectedCol == -1) {
//            selectedRow = row;
//            selectedCol = col;
//
//            //   Position posFrom = new Position(row, col);
//            //  BoardCell cell = board.getCell(posFrom);
//            //maybe check if it's empty first*****
//            System.out.println("Selected FROM square: (" + row + ", " + col + ")");
//
//            return;
//
//        }
//
//        // Second click: we now have FROM and TO
//        int fromRow = selectedRow;
//        int fromCol = selectedCol;
//        int toRow = row;
//        int toCol = col;
//        Position currentPos = new Position(fromRow, fromCol);
//        //Position newPos = new Position(toRow, toCol);##
//        BoardCell cellCurrent = board.getCell(currentPos);
//        //BoardCell cellNew = board.getCell(newPos);##
//
//        System.out.println("Move from (" + fromRow + ", " + fromCol + ") to (" + toRow + ", " + toCol + ")");
//
////        Position posFrom = new Position(fromRow, fromCol);
////        Position posTo = new Position(toRow, toCol);
//        Position posFrom = new Position(fromRow,fromCol); //hardcoded to test stuff
//        Position posTo = new Position(toRow,toCol);
//        Move move = new Move(posFrom, posTo);
//        System.out.println(move.getFrom().getColumn());
//        System.out.println(move.getFrom().getRow());
//        BoardCell cell = board.getCell(posFrom);
//
//        Piece piece = cell.getPiece();
//
//
//        ChessPiece chessPiece = (ChessPiece) piece;
//        if (!board.getCell(posTo).isEmpty()){ //if cell is NOT empty
//            System.out.println("HELLO1111");
//            //first check if it's valid move. If valid:
//            if(chess.isValidMove(move)){
//                //place piece in new cell
//                System.out.println("HELLO");
//                removePiece(row, col);
//                //cellNew.removePiece();
//
//                placePiece(chessPiece.getImage(),row,col);
//                cellNew.setPiece(piece);
//
//                removePiece(fromRow, fromCol);
//                //cellCurrent.removePiece();
//                if(cellNew.getPiece() instanceof Queen){
//                    System.out.println("THIS IS A QUEEN PIECE");
//                } else if (cellCurrent.getPiece() instanceof Queen) {
//                    System.out.println("THIS IS A QUEEN PIECE2");
//                }
//                System.out.println(chessPiece.getImage());
//
//                //delete piece from original cell
//
//
//            } else {
//                System.out.println("BYE");
//
//            }
//
//
//
//        } else { //if cell is empty
//            if(chess.isValidMove(move)) {
//
//                System.out.println("BYE2");
//                placePiece(chessPiece.getImage(),row,col); //TODO removePiece currently removes everything. not just the piece#needs fixing
//                removePiece(fromRow, fromCol);
//                cellNew.setPiece(piece);
//                cellCurrent.removePiece();
//            }
//
//        }
//
//
//
//
//        // Reset selection so the next click starts a new pair
//        selectedRow = -1;
//        selectedCol = -1;
//
//    }-----------------------------------------

    //    private void handleSquareClick(int row, int col) {
//
//        StackPane cell = getCell(row, col);
//
//        // Find piece (ImageView) in this cell, if any
//        Rectangle pieceInCell = null;
//        for (Node child : cell.getChildren()) {
//            if (child instanceof Rectangle iv) {
//                pieceInCell = iv;
//                break;
//            }
//        }
//
//        // FIRST CLICK: select FROM square (must have a piece)
//        if (selectedRow == null || selectedCol == null) {
//
//            if (pieceInCell == null) {
//                System.out.println("Clicked empty square at (" + row + ", " + col + "), nothing selected.");
//                return;
//            }
//
//            // remove highlight from previously selected piece
//            if (selectedPiece != null) {
//                selectedPiece.setEffect(null);
//            }
//
//            selectedRow = row;
//            selectedCol = col;
//            selectedPiece = pieceInCell;
//
//            //  highlight the PIECE
//            DropShadow glow = new DropShadow();
//            glow.setColor(Color.RED);
//            glow.setRadius(25);
//            selectedPiece.setEffect(glow);
//
//            System.out.println("Selected FROM square: (" + row + ", " + col + ")");
//            return;
//        }
//
//        // SECOND CLICK: TO square
//        int fromRow = selectedRow;
//        int fromCol = selectedCol;
//        int toRow   = row;
//        int toCol   = col;
//
//        movePiece(fromRow, fromCol, toRow, toCol);
//        //TODO check for win
//        System.out.println("Move from (" + fromRow + ", " + fromCol + ") to (" + toRow + ", " + toCol + ")");
//
//        // remove highlight from piece after move
//        if (selectedPiece != null) {
//            selectedPiece.setEffect(null);
//            selectedPiece = null;
//        }
//
//        // reset for next selection
//        selectedRow = null;
//        selectedCol = null;
//    }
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

    private void setCellHighlight(int row, int col, boolean on) {
        StackPane cell = getCell(row, col);
        if (cell == null) return;

        // base is index 0, highlight is index 1
        if (cell.getChildren().size() < 2) return;

        Rectangle highlight = (Rectangle) cell.getChildren().get(1);

        if (on) {
            // semi-transparent red overlay
            highlight.setFill(Color.color(1, 0, 0, 0.4));
        } else {
            // clear highlight
            highlight.setFill(Color.TRANSPARENT);
        }
    }
}
