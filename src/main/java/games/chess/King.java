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
        int[] drow = {0, 1, 1, 1, 0, -1, -1, -1};
        int[] dcol = {1, 1, 0, -1, -1, -1, 0, 1};

        // Castling :(

        for (int dir = 0; dir < 8; dir++) {
            int newRow = row + drow[dir];
            int newColumn = col + dcol[dir];

            if (newRow < 0 || newRow >= 8 || newColumn < 0 || newColumn >= 8) {
                continue;
            }
            Position to = new Position(newRow, newColumn);
            BoardCell cell = board.getCell(to);
            Piece p = cell.getPiece();
            if (p != null) {
                ChessPiece chessPiece = (ChessPiece) p;
                boolean protected_cell = false;

                // Loops through all pieces on board
                for(ChessPiece piece : alivePieces){
                    // If piece is opponent piece
                    if(piece.getColour() != this.getColour()){

                        // Check all moves for that piece
                        // Need to get row and col for that piece somehow (hardcoded to test if anywork)
                        // Position piecePosition = piece.position.getRow();

                        for(Move move : piece.getValidMoves(board, 1, 1, alivePieces)) {
                            // If one of those moves hits to position, King can't move there
                            if(move.getTo().equals(to)){
                                protected_cell = true;
                            }
                        }
                    }
                }

                if (chessPiece.getColour() == this.getColour()) {
                    continue;
                }

                if (protected_cell){
                    continue;
                }

                moves.add(new Move(this.position, to, this));
            }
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
