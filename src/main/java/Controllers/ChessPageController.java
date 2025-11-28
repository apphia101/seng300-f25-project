package Controllers;

import javafx.fxml.FXML;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class ChessPageController {

    @FXML
    private GridPane chessGrid;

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


