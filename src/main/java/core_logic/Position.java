package core_logic;

public class Position {
    private int row;
    private int column;

    public int getRow() {
        return row;
    }
    public int getColumn() {
        return column;
    }


    public Position(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public boolean equals(Position other) {

        if (other == null) return false;
        return this.row == other.row && this.column == other.column;
    }

    public boolean isWithinBounds(int rows, int cols) {
        return row >= 0 && row < rows && column >= 0 && column < cols;
    }
}
