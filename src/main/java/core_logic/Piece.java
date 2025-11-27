package core_logic;

import java.util.ArrayList;

public abstract class Piece {
    protected Position position;

    // Methods
    protected abstract ArrayList<Move> getValidMoves(Board board);

    protected void moveTo(Position newPosition) {
        position = newPosition;
    }
}
