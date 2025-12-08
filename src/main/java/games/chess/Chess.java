package games.chess;

import core_logic.*;
import games.PieceColour;
import network.GameSession;

import java.util.ArrayList;

public class Chess implements Game {
    // Fields
    private ArrayList<ChessPiece> capturedPieces;
    private ArrayList<ChessPiece> alivePieces;
    private PieceColour inCheck;
    private Board board;

    // Constructor
    public Chess() {
        this.board = board;
        this.capturedPieces = new ArrayList<>();
        this.alivePieces = new ArrayList<>();
        this.inCheck = null;
    }

    public Chess(Board board) {
        this.board = board;
        this.capturedPieces = new ArrayList<>();
        this.alivePieces = new ArrayList<>();
        this.inCheck = null;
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

    private void placePiece(ChessPiece piece, int row, int col) {
        Position pos = new Position(row, col);
        piece.callMoveTo(pos);
        board.getCell(pos).setPiece(piece);
        alivePieces.add(piece);
    }
    public void addPieceForTest(ChessPiece piece, int row, int col) {
        placePiece(piece, row, col);
    }

    @Override
    public void initializeBoard() {
        int size = 8; //8x8 chess board
        board = new Board(size, size);
//WHITE PIECES
        Rook wrook1 = new Rook(PieceColour.WHITE);
        placePiece(wrook1, 7, 0);

        Rook wrook2 = new Rook(PieceColour.WHITE);
        placePiece(wrook2, 7, 7);

        Knight wknight1 = new Knight(PieceColour.WHITE);
        placePiece(wknight1, 7, 1);

        Knight wknight2 = new Knight(PieceColour.WHITE);
        placePiece(wknight2, 7, 6);

        Bishop wbishop1 = new Bishop(PieceColour.WHITE);
        placePiece(wbishop1, 7, 2);

        Bishop wbishop2 = new Bishop(PieceColour.WHITE);
        placePiece(wbishop2, 7, 5);

        Queen whitequeen = new Queen(PieceColour.WHITE);
        placePiece(whitequeen, 7, 3);

        King whiteking = new King(PieceColour.WHITE);
        placePiece(whiteking, 7, 4);

        for(int i=0; i<8; i++){
            Pawn pawn = new Pawn(PieceColour.WHITE);
            placePiece(pawn, 6, i);
        }



    //BLACK PIECES
//        board.getCell(new Position(0, 0)).setPiece(new Rook(PieceColour.BLACK));
        Rook brook1 = new Rook(PieceColour.BLACK);
        placePiece(brook1, 0, 0);

        Rook brook2 = new Rook(PieceColour.BLACK);
        placePiece(brook2, 0, 7);

        Knight bknight1 = new Knight(PieceColour.BLACK);
        placePiece(bknight1, 0, 1);

        Knight bknight2 = new Knight(PieceColour.BLACK);
        placePiece(bknight2, 0, 6);

        Bishop bbishop1 = new Bishop(PieceColour.BLACK);
        placePiece(bbishop1, 0, 2);

        Bishop bbishop2 = new Bishop(PieceColour.BLACK);
        placePiece(bbishop2, 0, 5);

        Queen blackqueen = new Queen(PieceColour.BLACK);
        placePiece(blackqueen, 0, 3);

        King blackking = new King(PieceColour.BLACK);
        placePiece(blackking, 0, 4);

        for(int i=0; i<8; i++){
            Pawn pawn = new Pawn(PieceColour.BLACK);
            placePiece(pawn, 1, i);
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
    public PieceColour isCheckColour() {
        return inCheck;
    }
    public void setIsCheckColour(PieceColour inCheck) {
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
    public boolean isPinned(int currentRow, int currentCol, int newRow, int newCol) {
        boolean pinned = false;
        Position currentPos = new Position(currentRow, currentCol);
        Position newPos = new Position(newRow, newCol);

        BoardCell currentCell = board.getCell(currentPos);
        BoardCell newCell = board.getCell(newPos);

        Piece movingPiece = currentCell.getPiece();
        ChessPiece capturedPiece = (ChessPiece) newCell.getPiece();

        ChessPiece piece = (ChessPiece) currentCell.getPiece();

        // pretend move
        piece.callMoveTo(newPos);

        newCell.setPiece(movingPiece);
        currentCell.removePiece();
        if(capturedPiece != null){
            capturedPiece.callMoveTo(null);
        }
//        if (capturedPiece != null) {
//            alivePieces.remove(capturedPiece);
//        }
        if(isCheckCurrent((ChessPiece) movingPiece)) {

            if (isCheckColour() == piece.getColour()) {
                pinned = true;
            }
        }
        // undo move
        piece.callMoveTo(currentPos);
        currentCell.setPiece(movingPiece);
        newCell.setPiece(capturedPiece);
        if (capturedPiece != null) {
            capturedPiece.callMoveTo(newPos);
        }
//        if (capturedPiece != null) {
//            alivePieces.add((ChessPiece) capturedPiece);
//        }

        return pinned;
    }

    public boolean isCheckCurrent(ChessPiece currentPiece) {
        // Checks if either king is in check based on the current state of the board
        // Gets for all kings on the board
        for (ChessPiece king : alivePieces){
            if(king instanceof King && king.getColour() == currentPiece.getColour()){

                Position kingPosition = king.getPosition(); // get position of the king
                // Loops through all pieces on the board
                for (ChessPiece piece : alivePieces){
                    if (piece == null) continue;

                    // piece temporarily removed from board
                    if (piece.getPosition() == null) continue;

                    // Check valid moves of opponent pieces
                    if(piece.getColour() != king.getColour()){
                        for(Move m : piece.getValidMoves(board, piece.getPosition().getRow(),piece.getPosition().getColumn(), alivePieces)) {
                            if(m.getTo().getRow() == kingPosition.getRow() && m.getTo().getColumn() == kingPosition.getColumn()){
                                return true;
                            }
                        }

                    }
                }
            }
        }
        return false;
    }

    public boolean isCheck() {
        // Checks if either king is in check based on the current state of the board
        // Gets for all kings on the board
        for (ChessPiece king : alivePieces){
            if(king instanceof King){

                Position kingPosition = king.getPosition(); // get position of the king
                // Loops through all pieces on the board
                for (ChessPiece piece : alivePieces){
                    if (piece == null) continue;

                    // piece temporarily removed from board
                    if (piece.getPosition() == null) continue;

                    // Check valid moves of opponent pieces
                    if(piece.getColour() != king.getColour()){
                        for(Move m : piece.getValidMoves(board, piece.getPosition().getRow(),piece.getPosition().getColumn(), alivePieces)) {
                            if(m.getTo().getRow() == kingPosition.getRow() && m.getTo().getColumn() == kingPosition.getColumn()){
                                if(piece.getColour() == PieceColour.BLACK){ //white king in check because black piece is causing the check
                                    System.out.println("WHITE KING IN CHECK#########################");
                                    setIsCheckColour(PieceColour.WHITE);
                                }else{
                                    System.out.println("BLACK KING IN CHECK#########################");
                                    setIsCheckColour(PieceColour.BLACK);
                                }

                                return true;
                            }
                        }

                    }
                }
            }
        }
        return false;
    }


    public ArrayList<ChessPiece> isCheckArray(){
        ArrayList<ChessPiece> pieces = new ArrayList<>();
        for (ChessPiece piece : alivePieces){
            if(piece instanceof King){
                // somehow only add king that is being checked
                Position position = piece.getPosition();

                for (ChessPiece piece2 : alivePieces){
                    if(piece2.getColour() != piece.getColour()){
                        for(Move m : piece2.getAttackingMoves(board, piece2.getPosition().getRow(), piece2.getPosition().getColumn())){
                            int pieceRow = m.getTo().getRow();
                            int pieceCol = m.getTo().getColumn();
                            if(pieceRow == position.getRow() && pieceCol == position.getColumn()){
                                pieces.add(piece2);
                            }
                        }
                    }
                }
                if (pieces.size() != 0){
                    pieces.add(piece);
                    return pieces;
                }
            }
        }
        return pieces;
    }

    public boolean isCheckMate() {
        if (isCheck()) {
//            System.out.println("CHECK");
            ArrayList<ChessPiece> pieces = isCheckArray();
            King king = (King) pieces.getLast();
            System.out.println(king.getColour());

            System.out.println(pieces.size());

            System.out.println(king.getValidMoves(board, king.getPosition().getRow(), king.getPosition().getColumn(), alivePieces).size());
            if (king.getValidMoves(board, king.getPosition().getRow(), king.getPosition().getColumn(), alivePieces).isEmpty()){
                System.out.println("no moves");
                if (isCheckArray().size() >= 3) {
                    return true;
                }
                if (isCheckArray().size() == 2) {
//                    ArrayList<Position> posArrayList = new ArrayList<>();
//                    Position pos = pieces.getFirst().getPosition();
//                    int row = pos.getRow();
//                    int col = pos.getColumn();

//                    if (row - king.getPosition().getRow() == 0) { // Horizontal
//                        //create array here
//                        for (int c = Math.min(col, king.getPosition().getColumn()); c < Math.max(col, king.getPosition().getColumn()); c++) {
//                            posArrayList.add(new Position(row, c));
//                        }
//                    }
//                    else if (col - king.getPosition().getColumn() == 0) { // Vertical
//                        for (int r = Math.min(row, king.getPosition().getRow()); r < Math.max(row, king.getPosition().getRow()); r++) {
//                            posArrayList.add(new Position(r, col));
//                        }
//                    }
//                    else { // Diagonal
//                        int c = Math.min(col, king.getPosition().getColumn());
//                        for (int r = Math.min(row, king.getPosition().getRow()); r < Math.max(row, king.getPosition().getRow()); r++) {
//                            // forward slash (/) diagonal
//                            if((king.getPosition().getColumn() < col && king.getPosition().getRow() < row) || (king.getPosition().getColumn() > col && king.getPosition().getRow() > row)){
//                                posArrayList.add(new Position(r, c));
//                                c++;
//                            } // back slash (\) diagonal
//                            else {
//                                posArrayList.add(new Position(r, c));
//                                c--;
//                            }
//                        }
//                    }
                    for (ChessPiece piece : alivePieces) {
                        if(piece.getColour() == king.getColour()){ // Only for own pieces
                            System.out.println(piece.getClass());
                            System.out.println(piece.getColour());
                            for(Move m : piece.getValidMoves(board, piece.getPosition().getRow(), piece.getPosition().getColumn(), alivePieces)) {
                                if (!(isPinned(m.getFrom().getRow(), m.getFrom().getColumn(), m.getTo().getRow(), m.getTo().getColumn()))) {
                                    return false;
                                }

//                                for (Position position : posArrayList){
//                                    if (m.getTo().equals(position)){
//                                        return false;
//                                    }
//                                }
//                                if (m.getTo().equals(pos)){
//                                    return false;
//                            }
                            }
                        }
                    }
                    return true;
                }
            }
            return false;
        }
        return false;
    }


    public boolean isStalemate(ChessPiece currentPiece) {
        for(ChessPiece piece : alivePieces){
            // Need to get color of current turn
            if(piece.getColour() != currentPiece.getColour()){
                if(piece.getValidMoves(board, piece.getPosition().getRow(), piece.getPosition().getColumn(), alivePieces).size() != 0){
                    return false;
                }
            }
        }
        if(isCheck()){
            return false;
        }
        return true;
    }
}
