package games.go;

import core_logic.*;
import network.*;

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
        //if captured
    }
    @Override
    public void displayBoard() {
        //display board logic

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
    public void passTurn(Player player) {

    }
    public void calculateTerritory() {
        //calculate territory logic for each player after game ends

    }
    public void calculatePiecesCaptured() {

    }
}
