package games.go;

import core_logic.*;
import games.chess.Chess;
import network.GameSession;

import java.util.ArrayList;
import games.PieceColour;

public class Go implements Game {
    // Fields
    private ArrayList<GoPiece> capturedPieces;
    private Board board;

    // Constructor
    public Go(Board board) {
        this.board = board;
        capturedPieces = new ArrayList<>();
    }

    // Interface Methods
    @Override
    public GameSession startGame() {
        return null;
    }
    @Override
    public void endGame() {
        //if no more space to move on the board or if both players pass their turn
        calculateTerritory();
        calculatePiecesCaptured();
    }
    @Override
    public void displayBoard() {
        // Console/text representation of the board
        if (board == null) {
            System.out.println("Board not initialized.");
            return;
        }

        int rows = board.getRows();
        int cols = board.getColumns();
        BoardCell[][] grid = board.getBoard();

        // Column labels (A, B, C, ...)
        System.out.print("   ");
        for (int c = 0; c < cols; c++) {
            char label = (c < 26) ? (char)('A' + c) : '?';
            System.out.print(" " + label);
        }
        System.out.println();

        // Rows
        for (int r = 0; r < rows; r++) {
            System.out.printf("%2d ", r + 1);
            for (int c = 0; c < cols; c++) {
                BoardCell cell = null;
                if (grid != null && grid.length > r && grid[r] != null && grid[r].length > c) {
                    cell = grid[r][c];
                }

                Piece piece = (cell != null) ? cell.getPiece() : null;
                String symbol = "."; // empty
                if (piece instanceof GoPiece gp) {
                    if (gp.getColour() == PieceColour.BLACK) {
                        symbol = "●"; // black stone
                    } else if (gp.getColour() == PieceColour.WHITE) {
                        symbol = "○"; // white stone
                    }
                }
                System.out.print(" " + symbol);
            }
            System.out.println();
        }
    }
    @Override
    public void initializeBoard() {
        // use 13x13 board for now
        this.board = new Board(13, 13);
    }
    @Override
    public boolean updateBoard(Move move) {
        return false;
    }
    @Override
    public boolean isValidMove(Move move) {
        return false;
    }
    @Override
    public Player checkWinner() {
        return null;
    }
    @Override
    public boolean validateMove(Move move) {
        return false;
    }

    // Go Methods
    // Creates a default game with a standard 8x8 go board to be used in GameLibrary
    public static Go createDefaultGame() {
        Board defaultBoard = new Board(8, 8);
        return new Go(defaultBoard);
    }
    public void passTurn(Player player) {

    }
    public void calculateTerritory() {
        //calculate territory logic for each player after game ends
        //if no more moves can be made, then the game will calculate territory
        //or should it be calculated when both players plays turns
    }
    public void calculatePiecesCaptured() {
        //calculate captured pieces for each player after game ends
        //if player surrounds opponent's pieces, those pieces are captured
    }
}
