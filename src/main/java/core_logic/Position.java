package core_logic;

public class Position {
    private int row;
    private int column;

    public Position(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public boolean equals(Position other) {
        return false;
    }
    public boolean isWithinBounds(int rows, int cols) {
        return true;
    }
}
