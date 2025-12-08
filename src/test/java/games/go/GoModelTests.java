package games.go;

import core_logic.Board;
import core_logic.BoardCell;
import core_logic.Move;
import core_logic.Position;
import games.PieceColour;
import core_logic.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GoModelTests {

    private Go game;
    private AutoCloseable closeable;

    @Mock
    private Board mockBoard;

    @Mock
    private BoardCell mockCell;

    @BeforeEach
    void setUp() {
        // Initialize mocks manually since we don't have MockitoExtension
        closeable = MockitoAnnotations.openMocks(this);

        game = new Go();
        game.setBoard(mockBoard); // Inject the mock board into the game
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    @Test
    void testIsValidMove_ReturnsFalse_WhenBoardReturnsNullCell() {
        Position p = new Position(1, 1);
        // Setup: Board returns null for this position
        when(mockBoard.getCell(p)).thenReturn(null);

        Move move = new Move(p, new GoPiece(PieceColour.BLACK));

        // Act
        boolean result = game.isValidMove(move);

        // Assert
        assertFalse(result, "Move should be invalid if cell is null");
    }

    @Test
    void testIsValidMove_ReturnsFalse_WhenCellIsOccupied() {
        Position p = new Position(5, 5);

        // Setup: Board returns a valid cell, but it is NOT empty
        when(mockBoard.getCell(p)).thenReturn(mockCell);
        when(mockCell.isEmpty()).thenReturn(false);

        Move move = new Move(p, new GoPiece(PieceColour.WHITE));

        // Act
        boolean result = game.isValidMove(move);

        // Assert
        assertFalse(result, "Move should be invalid on occupied cell");
    }

    @Test
    void testPassTurn_EndsGame_AfterTwoConsecutivePasses() {
        Player p1 = mock(Player.class);
        Player p2 = mock(Player.class);

        // Spy on the game to verify endGame() is called
        Go spyGame = spy(game);

        // 1. First pass
        spyGame.passTurn(p1);
        verify(spyGame, times(0)).endGame();

        // 2. Second pass
        spyGame.passTurn(p2);
        verify(spyGame, times(1)).endGame();
    }
}
