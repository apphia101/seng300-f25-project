package games.tictactoe;

import core_logic.*;
import network.GameSession;
import org.junit.jupiter.api.BeforeEach;

import java.util.function.BooleanSupplier;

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


    @org.junit.jupiter.api.Test
    void startGame() {
        GameSession session = game.startGame();
        assertNotNull(session);
    }



    @org.junit.jupiter.api.Test
    void displayBoard() {
        // set up
        StringBuilder sb = new StringBuilder();
        Board board = new Board(3, 3);
        BoardCell[][] grid = board.getBoard();


        // actual result

        grid[0][0].setPiece(new TicTacToePiece(TicTacToeSymbol.X));
        grid[1][0].setPiece(new TicTacToePiece(TicTacToeSymbol.O));

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                sb.append(
                        grid[i][j].getPiece() == null
                                ? "_"
                                : grid[i][j].getPiece().toString()
                );
                sb.append(" ");
            }
            sb.append("\n");
        }


        String expected =
                "X _ _ \n" +
                "O _ _ \n" +
                "_ _ _ \n";

        assertEquals(expected, sb.toString());

    }


    @org.junit.jupiter.api.Test
    void updateBoard() {
        // should place piece and switch turn
        // set up
        TicTacToe game = new TicTacToe(board, p1, p2);
        GameSession session = game.startGame();
        // place X at 0,0
        Move move = new Move(null,
                new Position(0,0),
                new TicTacToePiece(TicTacToeSymbol.X)
        );
        boolean result = game.updateBoard(move);
        Position pos= new Position(0,0);
        // check if X has been placed in correct position
        assertTrue(result);
        assertEquals("X", game.getBoard().getCell(pos).getPiece().toString());
        // switch turn
        assertNotEquals(session.getPlayerTwo(), session.getCurrentTurn());


    }

    @org.junit.jupiter.api.Test
    void checkWinner_winner_is_exist() {
        GameSession session=game.startGame();
        // X X X on row 0
        game.updateBoard(new Move(null, new Position(0,0), new TicTacToePiece(TicTacToeSymbol.X)));
        game.updateBoard(new Move(null, new Position(1,0), new TicTacToePiece(TicTacToeSymbol.O))); // switch turn
        game.updateBoard(new Move(null, new Position(0,1), new TicTacToePiece(TicTacToeSymbol.X)));
        game.updateBoard(new Move(null, new Position(1,1), new TicTacToePiece(TicTacToeSymbol.O))); // switch turn
        game.updateBoard(new Move(null, new Position(0,2), new TicTacToePiece(TicTacToeSymbol.X)));

        Player winner = game.checkWinner();
        assertEquals(session.getPlayerTwo(),winner);
    }

    @org.junit.jupiter.api.Test
    void checkWinner_tie() {
        GameSession session=game.startGame();
        // X X X on row 0
        game.updateBoard(new Move(null, new Position(1,1), new TicTacToePiece(TicTacToeSymbol.X)));
        game.updateBoard(new Move(null, new Position(2,1), new TicTacToePiece(TicTacToeSymbol.O))); // switch turn
        game.updateBoard(new Move(null, new Position(2,0), new TicTacToePiece(TicTacToeSymbol.X)));
        game.updateBoard(new Move(null, new Position(0,2), new TicTacToePiece(TicTacToeSymbol.O))); // switch turn
        game.updateBoard(new Move(null, new Position(0,0), new TicTacToePiece(TicTacToeSymbol.X)));
        game.updateBoard(new Move(null, new Position(2,2), new TicTacToePiece(TicTacToeSymbol.O))); // switch turn
        game.updateBoard(new Move(null, new Position(1,2), new TicTacToePiece(TicTacToeSymbol.X)));
        game.updateBoard(new Move(null, new Position(1,0), new TicTacToePiece(TicTacToeSymbol.O)));
        game.updateBoard(new Move(null, new Position(0,1), new TicTacToePiece(TicTacToeSymbol.X)));

        Player winner = game.checkWinner();
        Player expected = null;

        assertSame(winner, expected);
    }



    @org.junit.jupiter.api.Test
    void checkLineWin() {
        Board board = new Board(3, 3);   // ensure fresh board each test
        TicTacToe game = new TicTacToe(board, p1, p2);

        game.startGame();
        BoardCell[][] grid = game.getBoard().getBoard();

        // Place X X X in row 0
        grid[0][0].setPiece(new TicTacToePiece(TicTacToeSymbol.X));
        grid[0][1].setPiece(new TicTacToePiece(TicTacToeSymbol.X));
        grid[0][2].setPiece(new TicTacToePiece(TicTacToeSymbol.X));

        assertEquals(p1, game.checkLineWin());    }


    @org.junit.jupiter.api.Test
    void checkDiagonalWin() {
        TicTacToe game = new TicTacToe(board, p1, p2);
        game.startGame();
        BoardCell[][] grid = game.getBoard().getBoard();
        grid[0][0].setPiece(new TicTacToePiece(TicTacToeSymbol.X));
        grid[1][1].setPiece(new TicTacToePiece(TicTacToeSymbol.X));
        grid[2][2].setPiece(new TicTacToePiece(TicTacToeSymbol.X));

        assertEquals(p1, game.checkLineWin());    }
}