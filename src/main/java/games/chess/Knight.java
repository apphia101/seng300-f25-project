package games.chess;

import core_logic.Board;
import core_logic.Move;
import games.PieceColour;

import java.util.ArrayList;

public class Knight extends ChessPiece {
    public Knight(PieceColour colour) {
        super(colour);
    }

    @Override
    public ArrayList<Move> getValidMoves(Board board) {
        return null;
    }
}
