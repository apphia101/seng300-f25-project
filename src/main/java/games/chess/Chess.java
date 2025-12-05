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
        this.capturedPieces = new ArrayList<>();
        this.alivePieces = new ArrayList<>();
        this.inCheck = false;
    }

    public Chess(Board board) {
        this.board = board;
        this.capturedPieces = new ArrayList<>();
        this.alivePieces = new ArrayList<>();
        this.inCheck = false;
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
        Rook wrook1 = new Rook(PieceColour.WHITE);
        Position wrook1p = new Position(7, 0);
        wrook1.callMoveTo(wrook1p);
        board.getCell(wrook1p).setPiece(wrook1);
        alivePieces.add(wrook1);

        Rook wrook2 = new Rook(PieceColour.WHITE);
        Position wrook2p = new Position(7, 7);
        wrook2.callMoveTo(wrook2p);
        board.getCell(wrook2p).setPiece(wrook2);
        alivePieces.add(wrook2);

        Knight wknight1 = new Knight(PieceColour.WHITE);
        Position wknight1p = new Position(7, 1);
        wknight1.callMoveTo(wknight1p);
        board.getCell(wknight1p).setPiece(wknight1);
        alivePieces.add(wknight1);

        Knight wknight2 = new Knight(PieceColour.WHITE);
        Position wknight2p = new Position(7, 6);
        wknight2.callMoveTo(wknight2p);
        board.getCell(wknight2p).setPiece(wknight2);
        alivePieces.add(wknight2);

        Bishop wbishop1 = new Bishop(PieceColour.WHITE);
        Position wbishop1p = new Position(7, 2);
        wbishop1.callMoveTo(wbishop1p);
        board.getCell(wbishop1p).setPiece(wbishop1);
        alivePieces.add(wbishop1);

        Bishop wbishop2 = new Bishop(PieceColour.WHITE);
        Position wbishop2p = new Position(7, 5);
        wbishop2.callMoveTo(wbishop2p);
        board.getCell(wbishop2p).setPiece(wbishop2);
        alivePieces.add(wbishop2);

        Queen whitequeen = new Queen(PieceColour.WHITE);
        Position wqueenp = new Position(7, 3);
        whitequeen.callMoveTo(wqueenp);
        board.getCell(wqueenp).setPiece(whitequeen);
        alivePieces.add(whitequeen);

        King whiteking = new King(PieceColour.WHITE);
        Position wkingp = new Position(7, 4);
        whiteking.callMoveTo(wkingp);
        board.getCell(wkingp).setPiece(whiteking);
        alivePieces.add(whiteking);

        for(int i=0; i<8; i++){
            Pawn pawn = new Pawn(PieceColour.WHITE);
            Position wpawnp = new Position(6, i);
            pawn.callMoveTo(wpawnp);
            board.getCell(wpawnp).setPiece(pawn);
            alivePieces.add(pawn);
        }



    //BLACK PIECES
//        board.getCell(new Position(0, 0)).setPiece(new Rook(PieceColour.BLACK));
        Rook brook1 = new Rook(PieceColour.BLACK);
        Position brook1p = new Position(0, 0);
        brook1.callMoveTo(brook1p);
        board.getCell(brook1p).setPiece(brook1);
        alivePieces.add(brook1);

//        board.getCell(new Position(0, 7)).setPiece(new Rook(PieceColour.BLACK));
        Rook brook2 = new Rook(PieceColour.BLACK);
        Position brook2p = new Position(0, 7);
        brook2.callMoveTo(brook2p);
        board.getCell(brook2p).setPiece(brook2);
        alivePieces.add(brook2);

//        board.getCell(new Position(0, 1)).setPiece(new Knight(PieceColour.BLACK));
        Knight bknight1 = new Knight(PieceColour.BLACK);
        Position bknight1p = new Position(0, 1);
        bknight1.callMoveTo(bknight1p);
        board.getCell(bknight1p).setPiece(bknight1);
        alivePieces.add(bknight1);
//        board.getCell(new Position(0, 6)).setPiece(new Knight(PieceColour.BLACK));
        Knight bknight2 = new Knight(PieceColour.BLACK);
        Position bknight2p = new Position(0, 6);
        bknight2.callMoveTo(bknight2p);
        board.getCell(bknight2p).setPiece(bknight2);
        alivePieces.add(bknight2);

        Bishop bbishop1 = new Bishop(PieceColour.BLACK);
        Position bbishop1p = new Position(0, 2);
        bbishop1.callMoveTo(bbishop1p);
        board.getCell(bbishop1p).setPiece(bbishop1);
        alivePieces.add(bbishop1);

        Bishop bbishop2 = new Bishop(PieceColour.BLACK);
        Position bbishop2p = new Position(0, 5);
        bbishop2.callMoveTo(bbishop2p);
        board.getCell(bbishop2p).setPiece(bbishop2);
        alivePieces.add(bbishop2);

        Queen blackqueen = new Queen(PieceColour.BLACK);
        Position bqueenp = new Position(0, 3);
        blackqueen.callMoveTo(bqueenp);
        board.getCell(bqueenp).setPiece(blackqueen);
        alivePieces.add(blackqueen);

        King blackking = new King(PieceColour.BLACK);
        Position bkingp = new Position(0, 4);
        blackking.callMoveTo(bkingp);
        board.getCell(bkingp).setPiece(blackking);
        alivePieces.add(blackking);

        for(int i=0; i<8; i++){
            Pawn pawn = new Pawn(PieceColour.BLACK);
            Position bpawnp = new Position(6, i);
            pawn.callMoveTo(bpawnp);
            board.getCell(bpawnp).setPiece(pawn);
            alivePieces.add(pawn);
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
