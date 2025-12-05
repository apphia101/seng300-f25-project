package core_logic;

import java.util.Objects;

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

    public Move(Position posFrom, Position posTo) {
        this.from = posFrom;
        this.to = posTo;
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

    // Getters added for other games to inspect the move details
    public Position getFrom() {
        return this.from;
    }

    public Position getTo() {
        return this.to;
    }

    public Piece getPieceMoved() {
        return pieceMoved;
    }

    public Piece getPieceCaptured() {
        return pieceCaptured;
    }

    // Setters to allow callers to construct moves programmatically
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

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) {

            return false;
        }
        Move other = (Move) obj;
//        return Objects.equals(this.from, other.from) &&
//                Objects.equals(this.to, other.to);
        return this.from.equals(other.from) && this.to.equals(other.to);
    }
//
    @Override
    public int hashCode() {
        return Objects.hash(from, to);
    }
    public Position getFrom() {
        return from;
    }
}
