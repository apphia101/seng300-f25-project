package core_logic;

public class Position {
    // Fields
    private int row;
    private int column;

    // Getter
    public int getRow() {
        return row;
    }
    public int getColumn() {
        return column;
    }

    // Constructor
    public Position(int row, int column) {
        this.row = row;
        this.column = column;
    }

    // Methods
    public boolean equals(Position other) {
        return false;
    }
    public boolean isWithinBounds(int rows, int cols) {
        return true;
    }
}
