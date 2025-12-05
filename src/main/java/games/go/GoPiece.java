package games.go;

import core_logic.Board;
import core_logic.Move;
import core_logic.Piece;
import core_logic.Position;
import games.PieceColour;

import java.util.ArrayList;

public class GoPiece extends Piece {
    private final PieceColour colour;

    // Constructor
    public GoPiece(PieceColour colour) {
        this.colour = colour;
    }

    /**
     * returns a list of valid moves for this piece on the given board
     * @param board the current game board
     * @return a list of valid moves
     */
    @Override
    public ArrayList<Move> getValidMoves(Board board) {
        //for now, return an empty list to avoid returning null.
        return new ArrayList<>();
    }

    /**
     * moves the piece to the specified position
     * @param pos the position to move to
     */
    public void moveTo(Position pos) {
        super.moveTo(pos);
    }

    /**
     * gets the colour of the piece
     * @return the colour of the piece
     */
    public PieceColour getColour() {
        return colour;
    }
}
