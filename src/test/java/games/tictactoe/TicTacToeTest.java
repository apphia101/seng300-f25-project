package games.tictactoe;

import core_logic.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TicTacToeTest {

    private TicTacToe game;
    private final Board board = new Board(3, 3);
    Player p1 = new Player(12345, "", "");
    Player p2 = new Player(11223, "", "");

    @BeforeEach
    void setUp() {
        game = new TicTacToe(board, p1, p2);
    }

    /**
     * startGame() should initialize/reset the board for TicTacToe.
     * We don't rely on its return value (it may be null by design).
     */
    @Test
    void startGame_initializesBoard() {
        game.startGame();

        assertNotNull(game.getBoard());
        assertEquals(3, game.getBoard().getRows());
        assertEquals(3, game.getBoard().getColumns());
    }


    /**
     * updateBoard() should place the given piece on the board when the move is valid.
     */
    @Test
    void updateBoard_placesPieceOnBoard() {
        game.startGame();

        // place X at (0,0)
        Move move = new Move(
                null,
                new Position(0, 0),
                new TicTacToePiece(TicTacToeSymbol.X)
        );

        boolean result = game.updateBoard(move);
        Position pos = new Position(0, 0);

        assertTrue(result);
        assertEquals("X", game.getBoard().getCell(pos).getPiece().toString());
    }

    /**
     * checkWinner() should return the correct player when there is a horizontal win.
     * Here, X is associated with p1 in the TicTacToe implementation.
     */
    @Test
    void checkWinner_winnerExists_rowWin() {
        game.startGame();

        // X X X on row 0
        game.updateBoard(new Move(null, new Position(0, 0), new TicTacToePiece(TicTacToeSymbol.X)));
        game.updateBoard(new Move(null, new Position(1, 0), new TicTacToePiece(TicTacToeSymbol.O)));
        game.updateBoard(new Move(null, new Position(0, 1), new TicTacToePiece(TicTacToeSymbol.X)));
        game.updateBoard(new Move(null, new Position(1, 1), new TicTacToePiece(TicTacToeSymbol.O)));
        game.updateBoard(new Move(null, new Position(0, 2), new TicTacToePiece(TicTacToeSymbol.X)));

        Player winner = game.checkWinner();

        assertEquals(p1, winner); // X-line => p1 wins
    }

    /**
     * checkWinner() should return null in a tie when the board is full and no winner exists.
     */
    @Test
    void checkWinner_tie_returnsNull() {
        game.startGame();

        // Fill the board with a known tie pattern
        game.updateBoard(new Move(null, new Position(1, 1), new TicTacToePiece(TicTacToeSymbol.X)));
        game.updateBoard(new Move(null, new Position(2, 1), new TicTacToePiece(TicTacToeSymbol.O)));
        game.updateBoard(new Move(null, new Position(2, 0), new TicTacToePiece(TicTacToeSymbol.X)));
        game.updateBoard(new Move(null, new Position(0, 2), new TicTacToePiece(TicTacToeSymbol.O)));
        game.updateBoard(new Move(null, new Position(0, 0), new TicTacToePiece(TicTacToeSymbol.X)));
        game.updateBoard(new Move(null, new Position(2, 2), new TicTacToePiece(TicTacToeSymbol.O)));
        game.updateBoard(new Move(null, new Position(1, 2), new TicTacToePiece(TicTacToeSymbol.X)));
        game.updateBoard(new Move(null, new Position(1, 0), new TicTacToePiece(TicTacToeSymbol.O)));
        game.updateBoard(new Move(null, new Position(0, 1), new TicTacToePiece(TicTacToeSymbol.X)));

        Player winner = game.checkWinner();
        assertNull(winner);
    }

    /**
     * checkLineWin() should detect a horizontal line of X's on the board and return p1.
     */
    @Test
    void checkLineWin_rowWinForPlayerOne() {
        Board board = new Board(3, 3);   // ensure fresh board each test
        TicTacToe game = new TicTacToe(board, p1, p2);

        game.startGame();
        BoardCell[][] grid = game.getBoard().getBoard();

        // Place X X X in row 0
        grid[0][0].setPiece(new TicTacToePiece(TicTacToeSymbol.X));
        grid[0][1].setPiece(new TicTacToePiece(TicTacToeSymbol.X));
        grid[0][2].setPiece(new TicTacToePiece(TicTacToeSymbol.X));

        assertEquals(p1, game.checkLineWin());
    }

    /**
     * checkDiagonalWin() should detect a diagonal line of X's and return p1.
     */
    @Test
    void checkDiagonalWin_mainDiagonalForPlayerOne() {
        TicTacToe game = new TicTacToe(board, p1, p2);
        game.startGame();
        BoardCell[][] grid = game.getBoard().getBoard();

        // Main diagonal X X X
        grid[0][0].setPiece(new TicTacToePiece(TicTacToeSymbol.X));
        grid[1][1].setPiece(new TicTacToePiece(TicTacToeSymbol.X));
        grid[2][2].setPiece(new TicTacToePiece(TicTacToeSymbol.X));

        assertEquals(p1, game.checkDiagonalWin());
    }
}
