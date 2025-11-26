package core_logic;

public class Board {
    // Fields
    private int rows;
    private int columns;
    private BoardCell[][] grid;

    // Constructor
    public Board(int rows, int columns) {
        this.rows = rows;
        this.columns = columns;

        grid = new BoardCell[this.rows][this.columns];
    }

    // Methods
    public int getRows() {
        return rows;
    }
    public int getColumns() {
        return columns;
    }
    public BoardCell[][] getBoard() {
        return grid;
    }
    public BoardCell getCell(Position pos) {
        return null;
    }

    public boolean isFull() {
        return false;
    }
}
