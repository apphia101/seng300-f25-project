package core_logic;

public class Move {
    // Fields
    private Position from;
    private Position to;
    private Piece pieceMoved;
    private Piece pieceCaptured;

    // Constructors
    public Move() {
        // empty default
    }

    public Move(Position to, Piece pieceMoved) {
        this.from = null;
        this.to = to;
        this.pieceMoved = pieceMoved;
        this.pieceCaptured = null;
    }

    public Move(Position from, Position to, Piece pieceMoved) {
        this.from = from;
        this.to = to;
        this.pieceMoved = pieceMoved;
        this.pieceCaptured = null;
    }

    // Method
    public void execute(Board board) {
        if (from == null || to == null) return;
        // Save cell state before move
        BoardCell fromCell = board.getCell(from);
        BoardCell toCell = board.getCell(to);
        if (fromCell == null || toCell == null) return;
        // get piece from cell where move started
        Piece movingPiece = fromCell.getPiece();
        this.pieceMoved = movingPiece;            // store what moved
        this.pieceCaptured = toCell.getPiece();   // store what was in to cell if any
        toCell.setPiece(movingPiece); // move piece to new cell
        fromCell.setPiece(null); // remove piece from old cell

        if (movingPiece != null) {
            movingPiece.moveTo(to); // keep piece.position in sync
        }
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

    //setters to allow callers to construct moves programmatically
    public void setFrom(Position from) {
        this.from = from;
    }

    public void setTo(Position to) {
        this.to = to;
    }

    public void setPieceMoved(Piece pieceMoved) {
        this.pieceMoved = pieceMoved;
    }

    public void setPieceCaptured(Piece pieceCaptured) {
        this.pieceCaptured = pieceCaptured;
    }
}
