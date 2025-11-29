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
    // Method to compare two positions
    public boolean equals(Position other) {
        if (other == null) return false;
        return this.row == other.row && this.column == other.column;
    }
    public boolean isWithinBounds(int rows, int cols) {
        // row 7 maps to 8 total rows as the ceiling similary to columns
        return row >= 0 && row < rows && column >= 0 && column < cols;
    }
}
