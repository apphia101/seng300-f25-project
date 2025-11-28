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

        //initializing each cell with BoardCell(pos)
        for (int i = 0; i < rows; i++) {
            for (int j= 0; j < columns; j++) {
                Position p = new Position(i, j);
                grid[i][j] = new BoardCell(p);
            }
        }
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
