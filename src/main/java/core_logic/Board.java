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
        this.grid = new BoardCell[this.rows][this.columns];

        //initializing each cell with BoardCell(pos)
        for (int i = 0; i < rows; i++) {
            for (int j= 0; j < columns; j++) {
                Position p = new Position(i, j);
                this.grid[i][j] = new BoardCell(p);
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

        int r = pos.getRow();
        int c = pos.getColumn();

        if (r < 0 || r >= this.rows || c < 0 || c >= this.columns) {
            return null;  // or throw a new an exception?
        }
        // return cell at that position
        return this.grid[r][c];
    }

    public BoardCell getCell(Position pos) {
        int r = pos.getRow();
        int c = pos.getColumn();

        if (r < 0 || r >= this.rows || c < 0 || c >= this.columns) {
            return null;  // or throw a new an exception?
        }
        // return cell at that position
        return this.grid[r][c];
    }

    // This method is not useful for Chess and Go but needed for TicTacToe
    public boolean isFull() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                BoardCell cell = grid[r][c];
                //If a cell is "empty", the board is not full
                if (cell.isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }
}
