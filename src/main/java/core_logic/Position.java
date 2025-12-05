package core_logic;

import java.util.Objects;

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

    public Position(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public boolean isWithinBounds(int rows, int cols) {
        // row 7 maps to 8 total rows as the ceiling similary to columns
        return row >= 0 && row < rows && column >= 0 && column < cols;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Position other = (Position) obj;
        return this.row == other.row && this.column == other.column;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, column);
    }
}
