package games.tictactoe;

import core_logic.*;
import games.go.PassTracker;
import network.GameSession;

import java.util.ArrayList;

public class TicTacToe implements Game {
    // Fields
    private Board board;
    private Player Player1;
    private Player Player2;
    private Player CurrentTurn;

    // Constructor
    public TicTacToe(Board board, Player p1, Player p2) {
        this.board = board;
        this.Player1 = p1;
        this.Player2 = p2;
        this.CurrentTurn = p1;
    }

    public TicTacToe() {
        this.board = board;
        this.Player1 = Player1;
        this.Player2 = Player2;
        this.CurrentTurn = CurrentTurn;
    }

    // Interface Methods
    @Override
    public GameSession startGame() {
       initializeBoard();
//        this.Player1 = new Player(1, "", ""); // which method if for playerID generated
//        this.Player2 = new Player(2, "", "");
//        GameSession session =new GameSession(Player1, Player2, null);
//        this.CurrentTurn = Player1;
        return null;
    }

    @Override
    public void endGame() {}

    /**
     * Displays the TicTacToe board in the console.
     * Shows each cell's symbol (X/O) or "_" if empty.
     */
    @Override
    public void displayBoard() {

        if (board == null) {
            System.out.println("Board not initialized.");
            return;
        }

        BoardCell[][] grid = board.getBoard();
        int rows = board.getRows();
        int cols = board.getColumns();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                BoardCell cell = grid[r][c];
                Piece piece = cell.getPiece();
                if (piece instanceof TicTacToePiece t) {
                    System.out.print(" " + t.getSymbol());
                } else {
                    System.out.print(" _");
                }
            }
            System.out.println();
        }
    }

    @Override
    public void initializeBoard() {
        this.board = new Board(3, 3);
    }

    /**
     * Updates the board by placing a piece at the target position.
     * Validates the move first, then updates the cell and switches turns.
     *
     * @param move Move object containing destination position and piece to place.
     * @return boolean True if update succeeds, false if move is invalid.
     */
    @Override
    // VERSION MAIN
    public boolean updateBoard(Move move) {
        if (!isValidMove(move) ) return false;

        Position to = move.getTo();
        BoardCell cell = board.getCell(to);

        cell.setPiece(move.getPieceMoved());

//        if (move.getPieceMoved() instanceof TicTacToePiece tp) {
//            if (tp.getSymbol() == TicTacToeSymbol.X) {
//                CurrentTurn = Player1;
//            } else {
//                CurrentTurn = Player2;
//            }
//        }
        return true;
    }
    // VERSION NETWORK
//    public boolean updateBoard(Move move) {
//        if (!isValidMove(move)) return false;
//
//        Position to = move.getTo();
//        BoardCell cell = board.getCell(to);
//
//        TicTacToePiece piece = (TicTacToePiece) move.getPieceMoved();
//        cell.setPiece(piece);
//
//        // switch turn
//        CurrentTurn = (piece.getSymbol() == TicTacToeSymbol.X) ? Player2 : Player1;
//
//        return true;
//    }

    /**
     * Checks if a given move is valid for TicTacToe.
     * Conditions: board exists, destination exists, cell not occupied, piece is TicTacToePiece.
     *
     * @param move Move object containing target cell and piece to place.
     * @return boolean True if the move is legal, false otherwise.
     */
    @Override
    public boolean isValidMove(Move move) {
        if (board == null || move == null) return false;
        Position to = move.getTo();
        if (to == null) return false;

        BoardCell cell = board.getCell(to);
        if (cell == null) return false;

        if (!cell.isEmpty()) return false;

        if (!(move.getPieceMoved() instanceof TicTacToePiece)) return false;

        return true;
    }

    /**
     * Determines if there is a winner or draw.
     * Checks line and diagonal wins, or returns null if no winner and board not full.
     * @return Player who won, or null if no winner yet or draw state detected.
     */
    @Override
    public Player checkWinner() {
        // 1. Check for a line win (Row or Column)
        Player lineWinner = checkLineWin();
        if (lineWinner != null) {
            return lineWinner;
        }

        // 2. Check for a diagonal win
        Player diagonalWinner = checkDiagonalWin();
        if (diagonalWinner != null) {
            return diagonalWinner;
        }

        // 3. Check for a Draw (No winner AND the board is full)
        if (board.isFull()) {
            return null; // Returning null when full and no winner signals a Draw
        }

        // 4. Game is ongoing
        return null;
    }
    @Override
    public boolean validateMove(Move move) {
        return false;
    }

    // TicTacToe Methods
    // Creates a default game with a standard 3x3 tictactoe board to be used in GameLibrary
    public static TicTacToe createDefaultGame(Player p1, Player p2) {
        Board defaultBoard = new Board(3, 3);
        return new TicTacToe(defaultBoard,p1, p2);
    }

    /**
     * Checks if there is a winning line in any row or column.
     * A win occurs when three same TicTacToe symbols align in a row or column.
     *
     * @return boolean True if a row or column contains three matching symbols.
     */
    public Player checkLineWin() { // Changed return type from boolean to Player
        if (board == null) return null;

        BoardCell[][] g = board.getBoard();
        // Check Rows and Columns (Lines)
        for (int i = 0; i < 3; i++) {
            // --- Row Check ---
            Piece rP1 = g[i][0].getPiece();
            Piece rP2 = g[i][1].getPiece();
            Piece rP3 = g[i][2].getPiece();

            if (rP1 instanceof TicTacToePiece && rP2 instanceof TicTacToePiece && rP3 instanceof TicTacToePiece) {
                TicTacToeSymbol s1 = ((TicTacToePiece)rP1).getSymbol();
                TicTacToeSymbol s2 = ((TicTacToePiece)rP2).getSymbol();
                TicTacToeSymbol s3 = ((TicTacToePiece)rP3).getSymbol();

                if (s1 == s2 && s2 == s3) {
                    // Return the player whose symbol matches the winning line
                    return (s1 == TicTacToeSymbol.X) ? Player1 : Player2;
                }
            }

            // --- Column Check ---
            Piece cP1 = g[0][i].getPiece();
            Piece cP2 = g[1][i].getPiece();
            Piece cP3 = g[2][i].getPiece();

            if (cP1 instanceof TicTacToePiece && cP2 instanceof TicTacToePiece && cP3 instanceof TicTacToePiece) {
                TicTacToeSymbol s1 = ((TicTacToePiece)cP1).getSymbol();
                TicTacToeSymbol s2 = ((TicTacToePiece)cP2).getSymbol();
                TicTacToeSymbol s3 = ((TicTacToePiece)cP3).getSymbol();

                if (s1 == s2 && s2 == s3) {
                    // Return the player whose symbol matches the winning line
                    return (s1 == TicTacToeSymbol.X) ? Player1 : Player2;
                }
            }
        }
        return null; // No line win found
    }
    /**
     * Checks if either diagonal of the board contains a winning match.
     * Evaluates both main and anti-diagonals for three matching symbols.
     *
     * @return boolean True if a diagonal contains three matching symbols.
     */
    public Player checkDiagonalWin() { // Changed return type from boolean to Player
        if (board == null) return null;

        BoardCell[][] g = board.getBoard();

        // --- Main Diagonal (Top-Left to Bottom-Right) ---
        Piece p1 = g[0][0].getPiece();
        Piece p2 = g[1][1].getPiece();
        Piece p3 = g[2][2].getPiece();

        if (p1 instanceof TicTacToePiece && p2 instanceof TicTacToePiece && p3 instanceof TicTacToePiece) {
            TicTacToeSymbol s1 = ((TicTacToePiece)p1).getSymbol();
            TicTacToeSymbol s2 = ((TicTacToePiece)p2).getSymbol();
            TicTacToeSymbol s3 = ((TicTacToePiece)p3).getSymbol();

            if (s1 == s2 && s2 == s3) {
                return (s1 == TicTacToeSymbol.X) ? Player1 : Player2;
            }
        }

        // --- Anti-Diagonal (Top-Right to Bottom-Left) ---
        p1 = g[0][2].getPiece();
        p2 = g[1][1].getPiece();
        p3 = g[2][0].getPiece();

        if (p1 instanceof TicTacToePiece && p2 instanceof TicTacToePiece && p3 instanceof TicTacToePiece) {
            TicTacToeSymbol s1 = ((TicTacToePiece)p1).getSymbol();
            TicTacToeSymbol s2 = ((TicTacToePiece)p2).getSymbol();
            TicTacToeSymbol s3 = ((TicTacToePiece)p3).getSymbol();

            if (s1 == s2 && s2 == s3) {
                return (s1 == TicTacToeSymbol.X) ? Player1 : Player2;
            }
        }

        return null; // No diagonal win found
    }

    //getter
    public Board getBoard() {
        return this.board;
    }
}
