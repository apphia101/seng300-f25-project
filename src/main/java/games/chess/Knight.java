package games.chess;

import core_logic.*;
import games.PieceColour;
import javafx.geometry.Pos;

import java.util.ArrayList;

public class Knight extends ChessPiece {
    public Knight(PieceColour colour) {
        super(colour);
    }

    @Override
    public ArrayList<Move> getValidMoves(Board board) {
        return null;
    }

    @Override
    public ArrayList<Move> getValidMoves(Board board, int row, int col, ArrayList<ChessPiece> alivePieces) {
        ArrayList<Move> moves = new ArrayList<>();

//        int r = this.position.getRow();
//        int c = this.position.getColumn();

        //8 positions: up2l1, up2r1, up1r2, ... etc
        int[] dr = {-2, -2, -1, 1, 2, 2, 1, -1};
        int[] dc = {-1, 1, 2, 2, 1, -1, -2, -2};

        for (int dir = 0; dir < 8; dir++) {
            int newRow = row;
            int newCol = col;

            newRow += dr[dir];
            newCol += dc[dir];

            //check bounds
            if (newRow < 0 || newRow >= 8 || newCol < 0 || newCol >= 8) continue;
            Position to = new Position(newRow, newCol);
            BoardCell cell = board.getCell(to);
            Piece p = board.getCell(to).getPiece();

            //chesspiece p in order to get getColour later
            ChessPiece chessPiece = (ChessPiece) p;
            Position position = new Position(row, col);

            if (cell.isEmpty()) {//cell is empty
                moves.add(new Move(position, to,null));
            } else if (!cell.isEmpty()){//piece is in cell that queen wants to move to -->capture
                //capture logic:
                Position from = new Position(row, col);
                ChessPiece me = (ChessPiece) board.getCell(from).getPiece();
                if (me.getColour() != chessPiece.getColour()) { //capture piece
                    moves.add(new Move(position, to,null));
                    //TODO add this to captured pieces array^^^^^^
                }
            }
        }
        return moves;
    }

    @Override
    public ArrayList<Move> getAttackingMoves(Board board, int row, int col) {
        ArrayList<Move> moves = new ArrayList<>();

//        int r = this.position.getRow();
//        int c = this.position.getColumn();

        //8 positions: up2l1, up2r1, up1r2, ... etc
        int[] dr = {-2, -2, -1, 1, 2, 2, 1, -1};
        int[] dc = {-1, 1, 2, 2, 1, -1, -2, -2};

        for (int dir = 0; dir < 8; dir++) {
            int newRow = row;
            int newCol = col;

            newRow += dr[dir];
            newCol += dc[dir];

            //check bounds
            if (newRow < 0 || newRow >= 8 || newCol < 0 || newCol >= 8) continue;
            Position to = new Position(newRow, newCol);
            BoardCell cell = board.getCell(to);
            Piece p = board.getCell(to).getPiece();

            //chesspiece p in order to get getColour later
            ChessPiece chessPiece = (ChessPiece) p;
            Position position = new Position(row, col);
            moves.add(new Move(position, to,null));
        }
        return moves;
    }

    //
//    @Override
//    public ArrayList<Move> getValidMoves(Board board) {
//        ArrayList<Move> validMoves = new ArrayList<>();
//        Position f = new Position(5,5);
//        Position t = new Position(3,6);
//
//        //validMoves.add(new Move(f, t));
//        return validMoves;
//    }
    @Override
    public String getImage() {
        if(getColour() == PieceColour.WHITE) {
            return "/ChessPieces/white-knight.png";
        } else {
            return "/ChessPieces/black-knight.png";
        }
    }
}
