package games.go;

import core_logic.*;
import games.chess.Chess;
import network.GameSession;

import java.util.ArrayList;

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

    }
    @Override
    public void displayBoard() {

    }
    @Override
    public void initializeBoard() {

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

    }
    public void calculatePiecesCaptured() {

    }
}
