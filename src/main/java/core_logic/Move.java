package core_logic;

public class Move {
    // Fields
    private Position from;
    private Position to;
    private Piece pieceMoved;
    private Piece pieceCaptured;

    // Method
    public void execute(Board board) {
        // take the piece from the "from" position
        BoardCell fromCell = board.getCell(from);
        Piece movingPiece = fromCell.getPiece();
        // place it in the "to" position
        BoardCell toCell = board.getCell(to);
        toCell.setPiece(movingPiece);
        fromCell.setPiece(null);
    }

    //getters added for other games to inspect the move details
    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    public Piece getPieceMoved() {
        return pieceMoved;
    }

    public Piece getPieceCaptured() {
        return pieceCaptured;
    }
}
