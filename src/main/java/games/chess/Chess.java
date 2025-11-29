package games.chess;

import core_logic.*;
import network.GameSession;

import java.util.ArrayList;

public class Chess implements Game {
    // Fields
    private ArrayList<ChessPiece> capturedPieces;
    private boolean inCheck;
    private Board board;

    // Constructor
    public Chess(Board board) {
        this.board = board;
        capturedPieces = new ArrayList<>();
        inCheck = false;
    }

    // Methods from interface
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
        int size = 8; //8x8 chess board
        board = new Board(size, size);
    }
    @Override
    public boolean updateBoard(Move move) {
        return true;
    }
    @Override
    public boolean isValidMove(Move move) {
        return true;
    }
    @Override
    public Player checkWinner() {
        return null;
    }
    @Override
    public boolean validateMove(Move move) {
        return true;
    }

    // Getters and Setters
    public boolean isInCheck() {
        return inCheck;
    }
    public void setInCheck(boolean inCheck) {
        this.inCheck = inCheck;
    }

    public Board getBoard() {
        return board;
    }
    public void setBoard(Board board) {
        this.board = board;
    }

    public ArrayList<ChessPiece> getCapturedPieces() {
        return capturedPieces;
    }
    public void addCapturedPiece(ChessPiece piece) {
        // todo: logic for adding a piece to the list of captured pieces
    }

    // Chess Methods
    // Creates a default game with a standard 8x8 chess board to be used in GameLibrary
    public static Chess createDefaultGame() {
        Board defaultBoard = new Board(8, 8);
        return new Chess(defaultBoard);
    }
    public boolean isCheck() {
        // Checks if either king is in check based on the current state of the board
        return false;
    }
    public boolean isCheckMate() {
        return false;
    }
    public boolean isStalemate() {
        return false;
    }
}
