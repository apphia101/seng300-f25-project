package games.go;

import core_logic.Board;
import core_logic.Move;
import core_logic.Piece;
import games.PieceColour;

import java.util.ArrayList;

public class GoPiece extends Piece {
    private final PieceColour colour;

    // Constructor
    public GoPiece(PieceColour colour) {
        this.colour = colour;
    }

    @Override
    protected ArrayList<Move> getValidMoves(Board board) {
        //for now, return an empty list to avoid returning null.
        return new ArrayList<>();
    }

    public PieceColour getColour() {
        return colour;
    }
}
