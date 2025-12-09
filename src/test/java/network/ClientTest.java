package network;

import core_logic.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ClientTest {

    private Player testPlayer;
    private Client client;

    @BeforeEach
    void setUp() {
        testPlayer = createTestPlayer();
        client = new Client(testPlayer);
    }

    /**
     * Helper to create a Player suitable for tests.
     */
    private Player createTestPlayer() {
        return new Player(12345, "user", "password");
    }

    private GameServer getServer() {
        return GameServer.getInstance();
    }

    // ----------------------------------------------------------------------
    // Constructor & basic getters/setters
    // ----------------------------------------------------------------------

    /**
     * Verifies constructor sets all fields to their expected initial values.
     */
    @Test
    void constructor_initialStateIsCorrect() {
        assertNull(client.getLocalGameState(), "localGameState should start as null");
        assertNull(client.getCurrentSessionId(), "currentSessionId should start as null");
        assertEquals(ClientState.NOT_AUTH, client.getState(), "Initial state should be NOT_AUTH");
        assertSame(testPlayer, client.getLocalPlayer(), "localPlayer should be the one passed into constructor");
    }

    /**
     * Ensures setLocalGameState() properly stores the given Game object.
     */
    @Test
    void setAndGetLocalGameState() {
        Game dummyGame = createDummyGame();
        client.setLocalGameState(dummyGame);
        assertSame(dummyGame, client.getLocalGameState());
    }

    /**
     * Confirms that session ID setter and getter behave correctly.
     */
    @Test
    void setAndGetCurrentSessionId() {
        assertNull(client.getCurrentSessionId());
        client.setCurrentSessionId(42);
        assertEquals(42, client.getCurrentSessionId());
    }

    /**
     * Ensures the client state setter updates to the correct enum value.
     */
    @Test
    void setAndGetState() {
        client.setState(ClientState.IN_GAME);
        assertEquals(ClientState.IN_GAME, client.getState());
    }

    // ----------------------------------------------------------------------
    // joinSession
    // ----------------------------------------------------------------------

    /**
     * Verifies that joinSession correctly sets session ID, local game state,
     * and transitions the client into IN_GAME state.
     */
    @Test
    void joinSession_updatesSessionIdLocalGameAndState() {
        int sessionId = 100;
        Game initialState = createDummyGame();

        client.joinSession(sessionId, initialState);

        assertEquals(sessionId, client.getCurrentSessionId());
        assertSame(initialState, client.getLocalGameState());
        assertEquals(ClientState.IN_GAME, client.getState());
    }

    // ----------------------------------------------------------------------
    // connectToServer / disconnectFromServer
    // ----------------------------------------------------------------------

    /**
     * Tests that connectToServer returns true when the GameServer registers the client successfully.
     */
    @Test
    void connectToServer_returnsTrueWhenServerRegistersClient() {
        GameServer server = getServer();
        boolean result = client.connectToServer();
        assertTrue(result, "Expected connectToServer() to return true in normal conditions");
    }

    /**
     * Ensures disconnectFromServer does not throw any exceptions.
     */
    @Test
    void disconnectFromServer_doesNotThrow() {
        client.disconnectFromServer();
    }

    // ----------------------------------------------------------------------
    // retrieveGameState
    // ----------------------------------------------------------------------

    /**
     * Ensures retrieveGameState does nothing when the client has not joined a session.
     */
    @Test
    void retrieveGameState_doesNothingWhenNoSessionId() {
        assertNull(client.getCurrentSessionId());
        client.retrieveGameState();
        assertNull(client.getLocalGameState());
    }

    // ----------------------------------------------------------------------
    // updateLocalGameState
    // ----------------------------------------------------------------------

    /**
     * Ensures updateLocalGameState does nothing when no session ID is set
     * and does not alter the current client state.
     */
    @Test
    void updateLocalGameState_noSessionIdDoesNothing() {
        client.setState(ClientState.IN_GAME);
        client.updateLocalGameState();
        assertEquals(ClientState.IN_GAME, client.getState());
    }

    // ----------------------------------------------------------------------
    // sendMove
    // ----------------------------------------------------------------------

    /**
     * Verifies that sendMove does nothing (and does not throw) when no session is active.
     */
    @Test
    void sendMove_withNoSessionIdDoesNothing() {
        Move move = createDummyMove();
        client.sendMove(move); // should not throw
    }

    // ----------------------------------------------------------------------
    // Helper: dummy Game & Move for above test to be used
    // ----------------------------------------------------------------------

    /**
     * Creates a minimal dummy Game object for tests that only need a placeholder implementation.
     */
    private Game createDummyGame() {
        return new Game() {

            private Board board = null;

            @Override
            public GameSession startGame() { return null; }

            @Override
            public void endGame() {}

            @Override
            public void displayBoard() {}

            @Override
            public void initializeBoard() {}

            @Override
            public boolean updateBoard(Move move) { return true; }

            @Override
            public boolean isValidMove(Move move) { return true; }

            @Override
            public Player checkWinner() { return null; }

            @Override
            public boolean validateMove(Move move) { return true; }

            @Override
            public Board getBoard() { return board; }
        };
    }

    /**
     * Creates a basic Move object for tests involving sendMove.
     */
    private Move createDummyMove() {
        return new Move(new Position(0, 0), new Position(0, 1));
    }

}
