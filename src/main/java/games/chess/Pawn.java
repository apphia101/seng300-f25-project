package games.chess;

import core_logic.Board;
import core_logic.Move;
import games.PieceColour;

import java.util.ArrayList;

public class Pawn extends ChessPiece {
    public Pawn(PieceColour colour) {
        super(colour);
    }

    @Override
    public ArrayList<Move> getValidMoves(Board board, ArrayList<ChessPiece> alivePieces) {
        return null;
    }
}
