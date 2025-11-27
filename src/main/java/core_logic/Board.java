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

        // Initialize each cell
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                grid[r][c] = new BoardCell(new Position(r, c));
            }
        }
    }

    // Getters
    public int getRows() {
        return rows;
    }
    public int getColumns() {
        return columns;
    }
    public BoardCell[][] getBoard() {
        return grid;
    }

    // Methods
    // Get cell at position
    public BoardCell getCell(Position pos) {
        int r = pos.getRow();
        int c = pos.getColumn();

        if (r < 0 || r >= rows || c < 0 || c >= columns) {
            return null;  // or throw a new an exception?
        }
        // return cell at that position
        return grid[r][c];
    }

    // This method is not useful for Chess and Go but needed for TicTacToe
    public boolean isFull() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                BoardCell cell = grid[r][c];
                // If a cell is "empty", the board is not full
                if (cell.isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }}
