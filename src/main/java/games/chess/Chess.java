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
    public Chess() {
        this.board = board;
    }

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
    //WHITE PIECES
        board.getCell(new Position(7, 0)).setPiece(new Rook(PieceColour.WHITE));
        board.getCell(new Position(7, 7)).setPiece(new Rook(PieceColour.WHITE));

        board.getCell(new Position(7, 1)).setPiece(new Knight(PieceColour.WHITE));
        board.getCell(new Position(7, 6)).setPiece(new Knight(PieceColour.WHITE));

        board.getCell(new Position(7, 2)).setPiece(new Bishop(PieceColour.WHITE));
        board.getCell(new Position(7, 5)).setPiece(new Bishop(PieceColour.WHITE));


        board.getCell(new Position(7, 3)).setPiece(new Queen(PieceColour.WHITE));
        board.getCell(new Position(5, 6)).setPiece(new Queen(PieceColour.WHITE));
        board.getCell(new Position(7, 4)).setPiece(new King(PieceColour.WHITE));

        //for(int i=0; i<8; i++){
           // board.getCell(new Position(7, i)).setPiece(new Pawn(PieceColour.WHITE));
       // }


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
        Position from = move.getFrom();
        //Position to = move.getTo();

        Piece piece = board.getCell(from).getPiece();
        ChessPiece cp = (ChessPiece) piece;
//
        for (Move m : cp.getValidMoves(board, from.getRow(), from.getColumn(), alivePieces)) {
            if (m.equals(move)) {
                return true;
//            }
//        }
            }
        }

//        return false;
        return false;
    }
//        System.out.println("CHESS1");
//        if (move == null) {
//            System.out.println("FALSE1");
//            return false;
//        }

//        System.out.println("CHESS2");
//        Position from = move.getFrom();
//

//        if (from == null) {
//            System.out.println("FALSE2");
//            return false;
//        }


//        System.out.println("CHESS3");
//        Piece piece = board.getCell(from).getPiece();
//        ChessPiece cp = (ChessPiece) piece;
//
//        currentRow = from.getRow();
//        currentCol = from.getColumn();
//        for (Move m : cp.getValidMoves(board, currentRow, currentCol, alivePieces)) {
//            Position position1 = new Position(7,3);
//            Position position = new Position(5,3); //hardcoded to test stuff

            //   Move move2 = new Move(position1, position);
//            System.out.println("LOOPING");
//            if (m.equals(move)) { //.equals works
//                System.out.println("returning true");
//                return true;
//            }
//        } //####MAIN ERROR NEED TO FIX TODO
//        return false;
//    }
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
        capturedPieces.add(piece);
        alivePieces.remove(piece);
    }

    // Chess Methods
    // Creates a default game with a standard 8x8 chess board to be used in GameLibrary
    public static Chess createDefaultGame() {
        Board defaultBoard = new Board(8, 8);
        return new Chess(defaultBoard);
    }
    public boolean isCheck() {
        // Checks if either king is in check based on the current state of the board
        // Gets for all kings on the board
        for (ChessPiece king : alivePieces){
            if(king instanceof King){

                Position position = king.getPosition(); // get position of the king
                // Loops through all pieces on the board
                for (ChessPiece piece : alivePieces){
                    // Check valid moves of opponent pieces
                    if(piece.getColour() != king.getColour()){
                        ArrayList<Move> moves = piece.getValidMoves(board, piece.getPosition().getRow(), piece.getPosition().getColumn(), alivePieces);
                        // Check if moves hits king position
                        for(Move m : moves){

                            int pieceRow = m.getTo().getRow();
                            int pieceCol = m.getTo().getColumn();

                            if(pieceRow == position.getRow() && pieceCol == position.getColumn()){
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }
    public boolean isCheckMate() {
        return false;
    }
    public boolean isStalemate() {
        return false;
    }
}
