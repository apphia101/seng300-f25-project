package network;

import core_logic.Game;
import core_logic.Player;
import core_logic.Move;
import core_logic.Board;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class GameSessionTest {

    // ------------------------------
    // Constructor & basic getters
    // ------------------------------

    /** Ensures constructor initializes players, state, ids, turn, and flags correctly. */
    @Test
    void constructor_initializesFieldsCorrectly() {
        Game game = mock(Game.class);
        Player p1 = mock(Player.class);
        Player p2 = mock(Player.class);

        GameSession session = new GameSession(p1, p2, game);

        assertSame(p1, session.getPlayerOne());
        assertSame(p2, session.getPlayerTwo());
        assertSame(game, session.getCanonState());
        assertSame(p1, session.getCurrentTurn());
        assertFalse(session.isFinished());
        assertNull(session.getWinner());

        int id = session.getSessionId();
        assertTrue(id >= 1_000_000 && id <= 9_999_999);
    }

    // ------------------------------
    // containsPlayer()
    // ------------------------------

    /** Verifies containsPlayer() returns true for either participating player. */
    @Test
    void containsPlayer_returnsTrueForEitherPlayer() {
        Game game = mock(Game.class);
        Player p1 = mock(Player.class);
        Player p2 = mock(Player.class);

        GameSession session = new GameSession(p1, p2, game);

        assertTrue(session.containsPlayer(p1));
        assertTrue(session.containsPlayer(p2));
    }

    /** Verifies containsPlayer() returns false for any unrelated player. */
    @Test
    void containsPlayer_returnsFalseForUnrelatedPlayer() {
        Game game = mock(Game.class);
        Player p1 = mock(Player.class);
        Player p2 = mock(Player.class);
        Player other = mock(Player.class);

        GameSession session = new GameSession(p1, p2, game);

        assertFalse(session.containsPlayer(other));
    }

    // ------------------------------
    // applyMove(): guard conditions
    // ------------------------------

    /** Ensures applyMove() fails immediately if session is already marked as finished. */
    @Test
    void applyMove_returnsFalseIfSessionAlreadyFinished() {
        Game game = mock(Game.class);
        Player p1 = mock(Player.class);
        Player p2 = mock(Player.class);
        Move move = mock(Move.class);

        GameSession session = new GameSession(p1, p2, game);
        session.setFinished(true);

        boolean result = session.applyMove(p1, move);

        assertFalse(result);
        verifyNoInteractions(game);
    }

    /** Ensures applyMove() fails when the wrong player attempts to move. */
    @Test
    void applyMove_returnsFalseIfNotActorsTurn() {
        Game game = mock(Game.class);
        Player p1 = mock(Player.class);
        Player p2 = mock(Player.class);
        Move move = mock(Move.class);

        GameSession session = new GameSession(p1, p2, game);

        boolean result = session.applyMove(p2, move);

        assertFalse(result);
        verify(game, never()).isValidMove(any());
        verify(game, never()).updateBoard(any());
    }

    /** Ensures applyMove() fails if the move is invalid according to the Game rules. */
    @Test
    void applyMove_returnsFalseIfMoveIsInvalid() {
        Game game = mock(Game.class);
        Player p1 = mock(Player.class);
        Player p2 = mock(Player.class);
        Move move = mock(Move.class);

        when(game.isValidMove(move)).thenReturn(false);

        GameSession session = new GameSession(p1, p2, game);

        boolean result = session.applyMove(p1, move);

        assertFalse(result);
        verify(game).isValidMove(move);
        verify(game, never()).updateBoard(any());
        verify(game, never()).checkWinner();
    }

    /** Ensures applyMove() fails if updateBoard() returns false. */
    @Test
    void applyMove_returnsFalseIfUpdateBoardFails() {
        Game game = mock(Game.class);
        Player p1 = mock(Player.class);
        Player p2 = mock(Player.class);
        Move move = mock(Move.class);

        when(game.isValidMove(move)).thenReturn(true);
        when(game.updateBoard(move)).thenReturn(false);

        GameSession session = new GameSession(p1, p2, game);

        boolean result = session.applyMove(p1, move);

        assertFalse(result);
        verify(game).isValidMove(move);
        verify(game).updateBoard(move);
        verify(game, never()).checkWinner();
    }

    // ------------------------------
    // applyMove(): winning move
    // ------------------------------

    /** Ensures applyMove() sets winner, marks finished, and keeps turn unchanged when a win occurs. */
    @Test
    void applyMove_setsWinnerAndFinishedWhenGameHasWinner() {
        Game game = mock(Game.class);
        Player p1 = mock(Player.class);
        Player p2 = mock(Player.class);
        Move move = mock(Move.class);

        when(game.isValidMove(move)).thenReturn(true);
        when(game.updateBoard(move)).thenReturn(true);
        when(game.checkWinner()).thenReturn(p1);

        GameSession session = new GameSession(p1, p2, game);

        boolean result = session.applyMove(p1, move);

        assertTrue(result);
        assertTrue(session.isFinished());
        assertSame(p1, session.getWinner());
        assertSame(p1, session.getCurrentTurn());
        verify(game).checkWinner();
        verify(game, never()).getBoard();
    }

    // ------------------------------
    // applyMove(): normal move → swap turn
    // ------------------------------

    /** Ensures applyMove() swaps turn when no winner exists and board is not full. */
    @Test
    void applyMove_swapsTurnWhenNoWinnerAndBoardNotFull() {
        Game game = mock(Game.class);
        Board board = mock(Board.class);
        Player p1 = mock(Player.class);
        Player p2 = mock(Player.class);
        Move move = mock(Move.class);

        when(game.isValidMove(move)).thenReturn(true);
        when(game.updateBoard(move)).thenReturn(true);
        when(game.checkWinner()).thenReturn(null);
        when(game.getBoard()).thenReturn(board);
        when(board.isFull()).thenReturn(false);

        GameSession session = new GameSession(p1, p2, game);

        boolean result = session.applyMove(p1, move);

        assertTrue(result);
        assertFalse(session.isFinished());
        assertNull(session.getWinner());
        assertSame(p2, session.getCurrentTurn());
    }

    // ------------------------------
    // setWinner / setFinished
    // ------------------------------

    /** Ensures setWinner() and setFinished() correctly update session state. */
    @Test
    void setWinnerAndSetFinished_updateState() {
        Game game = mock(Game.class);
        Player p1 = mock(Player.class);
        Player p2 = mock(Player.class);

        GameSession session = new GameSession(p1, p2, game);

        assertNull(session.getWinner());
        assertFalse(session.isFinished());

        session.setWinner(p2);
        session.setFinished(true);

        assertSame(p2, session.getWinner());
        assertTrue(session.isFinished());
    }

    // ------------------------------
    // getLoser() – expected behavior
    // ------------------------------

    /** Ensures getLoser() returns playerTwo when playerOne is the winner. */
    @Test
    void getLoser_returnsOtherPlayerWhenWinnerIsPlayerOne() {
        Game game = mock(Game.class);
        Player p1 = mock(Player.class);
        Player p2 = mock(Player.class);

        GameSession session = new GameSession(p1, p2, game);
        session.setWinner(p1);
        session.setFinished(true);

        assertSame(p2, session.getLoser());
    }

    /** Ensures getLoser() returns playerOne when playerTwo is the winner. */
    @Test
    void getLoser_returnsOtherPlayerWhenWinnerIsPlayerTwo() {
        Game game = mock(Game.class);
        Player p1 = mock(Player.class);
        Player p2 = mock(Player.class);

        GameSession session = new GameSession(p1, p2, game);
        session.setWinner(p2);
        session.setFinished(true);

        assertSame(p1, session.getLoser());
    }

    /** Ensures getLoser() returns null if game is unfinished or ended in a draw. */
    @Test
    void getLoser_returnsNullWhenNoWinnerOrNotFinished() {
        Game game = mock(Game.class);
        Player p1 = mock(Player.class);
        Player p2 = mock(Player.class);

        GameSession session = new GameSession(p1, p2, game);

        assertNull(session.getLoser());

        session.setFinished(true);
        session.setWinner(null);

        assertNull(session.getLoser());
    }
}
