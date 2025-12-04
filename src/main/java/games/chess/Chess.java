package games.chess;

import core_logic.*;
import games.PieceColour;
import network.GameSession;

import java.util.ArrayList;

public class Chess implements Game {
    // Fields
    private ArrayList<ChessPiece> capturedPieces;
    private ArrayList<ChessPiece> alivePieces;
    private boolean inCheck;
    private Board board;

    // Constructor
    public Chess(Board board) {
        this.board = board;
        capturedPieces = new ArrayList<>();
        alivePieces = new ArrayList<>();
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
    //WHITE PIECES
        Rook wlrook = new Rook(PieceColour.WHITE);
        board.getCell(new Position(8, 0)).setPiece(wlrook);
        alivePieces.add(wlrook);

        Rook wrrook = new Rook(PieceColour.WHITE);
        board.getCell(new Position(0, 7)).setPiece(new Rook(PieceColour.WHITE));
        alivePieces.add(wrrook); // Continue for all pieces, check with others to check merge conflict

        board.getCell(new Position(8, 1)).setPiece(new Knight(PieceColour.WHITE));
        board.getCell(new Position(8, 6)).setPiece(new Knight(PieceColour.WHITE));

        board.getCell(new Position(8, 2)).setPiece(new Bishop(PieceColour.WHITE));
        board.getCell(new Position(8, 5)).setPiece(new Bishop(PieceColour.WHITE));


        board.getCell(new Position(8, 3)).setPiece(new Queen(PieceColour.WHITE));
        board.getCell(new Position(8, 4)).setPiece(new King(PieceColour.WHITE));

        for(int i=0; i<8; i++){
            board.getCell(new Position(7, i)).setPiece(new Pawn(PieceColour.WHITE));
        }


    //BLACK PIECES
        board.getCell(new Position(0, 0)).setPiece(new Rook(PieceColour.BLACK));
        board.getCell(new Position(0, 7)).setPiece(new Rook(PieceColour.BLACK));

        board.getCell(new Position(0, 1)).setPiece(new Knight(PieceColour.BLACK));
        board.getCell(new Position(0, 6)).setPiece(new Knight(PieceColour.BLACK));

        board.getCell(new Position(0, 2)).setPiece(new Bishop(PieceColour.BLACK));
        board.getCell(new Position(0, 5)).setPiece(new Bishop(PieceColour.BLACK));

        board.getCell(new Position(0, 3)).setPiece(new Queen(PieceColour.BLACK));
        board.getCell(new Position(0, 4)).setPiece(new King(PieceColour.BLACK));

        for(int i=0; i<8; i++){
            board.getCell(new Position(1, i)).setPiece(new Pawn(PieceColour.BLACK));
        }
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
    public ArrayList<ChessPiece> getAlivePieces() {return alivePieces;}

    public void addCapturedPiece(ChessPiece piece) {
        // todo: logic for adding a piece to the list of captured pieces
        // need to remove pieces from alivePieces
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
