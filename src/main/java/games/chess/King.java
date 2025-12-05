package games.chess;

import core_logic.*;
import games.PieceColour;

import java.util.ArrayList;

public class King extends ChessPiece {
    public King(PieceColour colour) {
        super(colour);
    }

    @Override
    public ArrayList<Move> getValidMoves(Board board, int row, int col, ArrayList<ChessPiece> alivePieces) {
        ArrayList<Move> moves = new ArrayList<>();

        // 8 Directions (N, NE, E, SE, S, SW, W, NW)
        int[] drow = {-1, -1, 0, 1, 1, 1, 0, -1};
        int[] dcol = {0, 1, 1, 1, 0, -1, -1, -1};

        for (int dir = 0; dir < 8; dir++) {
            int newRow = row + drow[dir];
            int newColumn = col + dcol[dir];

            if (newRow < 0 || newRow >= 8 || newColumn < 0 || newColumn >= 8) {
                continue;
            }
            Position from = new Position(row, col);
            BoardCell cellFrom = board.getCell(from);
            ChessPiece me = (ChessPiece) cellFrom.getPiece();

            Position to = new Position(newRow, newColumn);
            BoardCell cell = board.getCell(to);
            ChessPiece piece = (ChessPiece) cell.getPiece();

            boolean protected_cell = false;

            // Loops through all pieces on board
            for(ChessPiece chessPiece : alivePieces) {
                // If piece is own piece
                if(chessPiece.getClass() == King.class && chessPiece.getColour() == me.getColour()) {
                    continue;
                }

                // If piece is opponent piece
                if (chessPiece.getColour() != me.getColour()) {

                    int pieceRow = chessPiece.getPosition().getRow();
                    int pieceCol = chessPiece.getPosition().getColumn();
                    for (Move move : chessPiece.getValidMoves(board, pieceRow, pieceCol, alivePieces)) {
                        // If one of those moves hits to position, King can't move there
                        if (move.getTo().equals(to)) {
                            protected_cell = true;
                            break;
                        }
                    }
                }
            }

            if (protected_cell){
                continue;
            }

            if(cell.isEmpty()){
                moves.add(new Move(from, to));
                continue;
            }

            if (piece.getColour() == me.getColour()) {
                continue;
            }

            moves.add(new Move(from, to));
        }
        return moves;
    }

    @Override
    public ArrayList<Move> getValidMoves(Board board) {
        return null;
    }

//    @Override
//    public ArrayList<Move> getValidMoves(Board board) {
//        return null;
//    }

    @Override
    public String getImage() {
        if(getColour() == PieceColour.WHITE) {
            return "/ChessPieces/white-king.png";
        } else {
            return "/ChessPieces/black-king.png";
        }
    }
}
