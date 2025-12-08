package games.tictactoe;

import core_logic.*;
import network.GameSession;

public class TicTacToe implements Game {
    // Fields
    private Board board;
    private Player Player1;
    private Player Player2;
    private Player CurrentTurn;

    // Constructor
    public TicTacToe(Board board) {
        this.board = board;
    }

    // Interface Methods
    @Override
    public GameSession startGame() {
       initializeBoard();
        this.Player1 = new Player(1, "", ""); // which method if for playerID generated
        this.Player2 = new Player(2, "", "");
        GameSession session =new GameSession(Player1, Player2, null);
        this.CurrentTurn = Player1;
        return session;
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

        if (move.getPieceMoved() instanceof TicTacToePiece tp) {
            if (tp.getSymbol() == TicTacToeSymbol.X) {
                CurrentTurn = Player1;
            } else {
                CurrentTurn = Player2;
            }
        }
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
        if (!checkLineWin() && !checkDiagonalWin() && board.isFull()) {
            return null;
        }
        if (CurrentTurn == Player1) { // if its player1's turn => player2 just won
            return Player2;
        } else {
            return Player1;
        }
    }

    @Override
    public boolean validateMove(Move move) {
        return false;
    }

    // TicTacToe Methods
    // Creates a default game with a standard 3x3 tictactoe board to be used in GameLibrary
    public static TicTacToe createDefaultGame() {
        Board defaultBoard = new Board(3, 3);
        return new TicTacToe(defaultBoard);
    }

    /**
     * Checks if there is a winning line in any row or column.
     * A win occurs when three same TicTacToe symbols align in a row or column.
     *
     * @return boolean True if a row or column contains three matching symbols.
     */
    public boolean checkLineWin() {
        if (board == null) return false;

        BoardCell[][] g = board.getBoard();
        for (int r = 0; r < 3; r++) {
            Piece p1 = g[r][0].getPiece();
            Piece p2 = g[r][1].getPiece();
            Piece p3 = g[r][2].getPiece();

            if (p1 instanceof TicTacToePiece && p2 instanceof TicTacToePiece && p3 instanceof TicTacToePiece) {

                TicTacToeSymbol s1 = ((TicTacToePiece)p1).getSymbol();
                TicTacToeSymbol s2 = ((TicTacToePiece)p2).getSymbol();
                TicTacToeSymbol s3 = ((TicTacToePiece)p3).getSymbol();

                if (s1 == s2 && s2 == s3) return true;
            }
        }
        for (int c = 0; c < 3; c++) {
            Piece p1 = g[0][c].getPiece();
            Piece p2 = g[1][c].getPiece();
            Piece p3 = g[2][c].getPiece();

            if (p1 instanceof TicTacToePiece && p2 instanceof TicTacToePiece && p3 instanceof TicTacToePiece) {
                TicTacToeSymbol s1 = ((TicTacToePiece)p1).getSymbol();
                TicTacToeSymbol s2 = ((TicTacToePiece)p2).getSymbol();
                TicTacToeSymbol s3 = ((TicTacToePiece)p3).getSymbol();
                if (s1 == s2 && s2 == s3) return true;
            }
        }
        return false;
    }

    /**
     * Checks if either diagonal of the board contains a winning match.
     * Evaluates both main and anti-diagonals for three matching symbols.
     *
     * @return boolean True if a diagonal contains three matching symbols.
     */
    public boolean checkDiagonalWin() {
        if (board == null) return false;

        BoardCell[][] g = board.getBoard();
        Piece p1 = g[0][0].getPiece();
        Piece p2 = g[1][1].getPiece();
        Piece p3 = g[2][2].getPiece();

        // main diagonal
        if (p1 instanceof TicTacToePiece &&
                p2 instanceof TicTacToePiece &&
                p3 instanceof TicTacToePiece) {

            TicTacToeSymbol s1 = ((TicTacToePiece)p1).getSymbol();
            TicTacToeSymbol s2 = ((TicTacToePiece)p2).getSymbol();
            TicTacToeSymbol s3 = ((TicTacToePiece)p3).getSymbol();

            if (s1 == s2 && s2 == s3) {
                return true;
            }
        }

        // anti diagonal
        p1 = g[0][2].getPiece();
        p2 = g[1][1].getPiece();
        p3 = g[2][0].getPiece();

        if (p1 instanceof TicTacToePiece &&
                p2 instanceof TicTacToePiece &&
                p3 instanceof TicTacToePiece) {

            TicTacToeSymbol s1 = ((TicTacToePiece)p1).getSymbol();
            TicTacToeSymbol s2 = ((TicTacToePiece)p2).getSymbol();
            TicTacToeSymbol s3 = ((TicTacToePiece)p3).getSymbol();

            if (s1 == s2 && s2 == s3) {
                return true;
            }
        }

        return false;
    }

    //getter
    public Board getBoard() {
        return this.board;
    }
}
