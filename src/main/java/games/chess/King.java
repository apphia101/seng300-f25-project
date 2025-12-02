package games.chess;

import core_logic.*;
import games.PieceColour;

import java.util.ArrayList;

public class King extends ChessPiece {
    public King(PieceColour colour) {
        super(colour);
    }

    @Override
    public ArrayList<Move> getValidMoves(Board board) {
        ArrayList<Move> moves = new ArrayList<>();

        int row = this.position.getRow();
        int column = this.position.getColumn();

        // 8 Directions (N, NE, E, SE, S, SW, W, NW)
        int[] drow = {0, 1, 1, 1, 0, -1, -1, -1};
        int[] dcol = {1, 1, 0, -1, -1, -1, 0, 1};

        // Castling :(

        for (int dir = 0; dir < 8; dir++) {
            int newRow = row + drow[dir];
            int newColumn = column + dcol[dir];

            if (newRow < 0 || newRow >= 8 || newColumn < 0 || newColumn >= 8) {
                continue;
            }
            Position to = new Position(newRow, newColumn);
            BoardCell cell = board.getCell(to);
            Piece p = cell.getPiece();
            if (p != null) {
                ChessPiece chessPiece = (ChessPiece) p;

                if (cell.isEmpty()){
                    // Loop through all opponent pieces, check if their valid moves is the new position king is moving to
                }
                // If cell is empty
                // If other position is in attack line of opponent piece can't move
                // Else add to moves

                if (chessPiece.getColour() == this.getColour()) {
                    continue;
                }

                if (chessPiece.getColour() != this.getColour()) {
                    // If piece is protected, can't take
                    // Else, add to moves
                }
            }
        }
        return moves;
    }
}
