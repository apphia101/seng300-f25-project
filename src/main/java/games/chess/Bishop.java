package games.chess;

import core_logic.*;
import games.PieceColour;

import java.util.ArrayList;

public class Bishop extends ChessPiece {
    public Bishop(PieceColour colour) {
        super(colour);
    }

    @Override
    public ArrayList<Move> getValidMoves(Board board, int row, int col, ArrayList<ChessPiece> alivePieces) {
        ArrayList<Move> moves = new ArrayList<>();
        // Get current position


        // 4 directions (SE, NE, SW, NW)
        int[] drow = {1, -1, -1, 1};
        int[] dcol = {1, 1, -1, -1};

        for (int dir = 0; dir < 4; dir++) {
            // Back to initial position for each direction
            int newRow = row;
            int newColumn = col;

            while(true){
                newRow += drow[dir];
                newColumn += dcol[dir];

                if(newRow < 0 || newRow >= 8 || newColumn < 0 || newColumn >= 8){
                    break;
                }
                Position from = new Position(row, col);
                BoardCell cellFrom = board.getCell(from);
                ChessPiece me = (ChessPiece) cellFrom.getPiece();

                Position to = new Position(newRow, newColumn);
                BoardCell cell = board.getCell(to);
                ChessPiece piece = (ChessPiece) cell.getPiece();

                if (cell.isEmpty()){
                    moves.add(new Move(from, to,null));
                    continue;
                }

                if (piece.getColour() == me.getColour()) {
                    break;
                }

                if(piece.getColour() != me.getColour()) {
                    moves.add(new Move(from, to,null));
                    break;
                }

            }
        }
        return moves;
    }

    @Override
    public ArrayList<Move> getAttackingMoves(Board board, int row, int col) {
        ArrayList<Move> moves = new ArrayList<>();
        // Get current position


        // 4 directions (SE, NE, SW, NW)
        int[] drow = {1, -1, -1, 1};
        int[] dcol = {1, 1, -1, -1};

        for (int dir = 0; dir < 4; dir++) {
            // Back to initial position for each direction
            int newRow = row;
            int newColumn = col;

            while(true){
                newRow += drow[dir];
                newColumn += dcol[dir];

                if(newRow < 0 || newRow >= 8 || newColumn < 0 || newColumn >= 8){
                    break;
                }
                Position from = new Position(row, col);
                BoardCell cellFrom = board.getCell(from);
                ChessPiece me = (ChessPiece) cellFrom.getPiece();

                Position to = new Position(newRow, newColumn);
                BoardCell cell = board.getCell(to);
                ChessPiece piece = (ChessPiece) cell.getPiece();

                if (cell.isEmpty()){
                    moves.add(new Move(from, to,null));
                    continue;
                }

                if (piece.getColour() == me.getColour()) {
                    moves.add(new Move(from, to,null));
                    break;
                }

                if(piece.getColour() != me.getColour()) {
                    moves.add(new Move(from, to,null));
                    break;
                }

            }
        }
        return moves;
    }

    @Override
    public ArrayList<Move> getValidMoves(Board board) {
        return null;
    }

    @Override
    public String getImage() {
        if(getColour() == PieceColour.WHITE) {
            return "/ChessPieces/white-bishop.png";
        } else {
            return "/ChessPieces/black-bishop.png";
        }
    }
}
