package core_logic;

public class BoardCell {
    // Fields
    private final Position position;
    private Piece piece; // the piece that is occupying the space

    // Getters and Setters
    public void setPiece(Piece newPiece) {
        this.piece = newPiece;
    }
    public Piece getPiece() {
        return piece;
    }
    public Position getPosition() {
        return position;
    }

    // Constructors
    public BoardCell(Position position) {
        this.position = position;
        this.piece = null;
    }
    // Initializing a piece on the cell is optional (required in chess)
    public BoardCell(Position position, Piece piece) {
        this.position = position;
        this.piece = piece;
    }

    // Methods


    public boolean isEmpty() {
        return this.piece == null;
    }

    public void removePiece() {
        this.piece = null;
    }
}
