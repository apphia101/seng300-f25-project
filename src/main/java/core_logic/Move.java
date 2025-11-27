package core_logic;

public class Move {
    // Fields
    private Position from;
    private Position to;
    private Piece pieceMoved;
    private Piece pieceCaptured;

    public  Move(Position from, Position to) {
        this.from = from;
        this.to = to;
        //NULL
        this.pieceMoved = null;
        this.pieceCaptured = null;
    }
}
