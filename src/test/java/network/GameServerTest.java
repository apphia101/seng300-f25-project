package network;

import core_logic.Game;
import core_logic.Move;
import core_logic.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GameServerTest {

    private GameServer server;

    @BeforeEach
    void setUp() throws Exception {
        server = GameServer.getInstance();

        // Reset internal collections on the singleton so tests are isolated
        Field sessionsField = GameServer.class.getDeclaredField("activeSessions");
        sessionsField.setAccessible(true);
        ((HashMap<?, ?>) sessionsField.get(server)).clear();

        Field clientsField = GameServer.class.getDeclaredField("connectedClients");
        clientsField.setAccessible(true);
        ((ArrayList<?>) clientsField.get(server)).clear();

        Field listenersField = GameServer.class.getDeclaredField("listeners");
        listenersField.setAccessible(true);
        ((ArrayList<?>) listenersField.get(server)).clear();
    }

    /**
     * Ensures GameServer is a true singleton.
     */
    @Test
    void getInstance_returnsSameSingleton() {
        GameServer s1 = GameServer.getInstance();
        GameServer s2 = GameServer.getInstance();
        assertSame(s1, s2);
    }

    /**
     * registerClient() adds a new client and notifies listeners.
     * A second registration of the same client returns false and doesn't re-notify.
     */
    @Test
    void registerClient_newClientAddsAndNotifies() {
        Client client = mock(Client.class);
        TestListener listener = new TestListener();
        server.addListener(listener);

        boolean first = server.registerClient(client);
        boolean second = server.registerClient(client);

        assertTrue(first);
        assertFalse(second);

        assertEquals(List.of(client), listener.connected);
        assertTrue(listener.disconnected.isEmpty());
    }

    /**
     * unregisterClient() removes client and notifies listeners.
     */
    @Test
    void unregisterClient_removesAndNotifies() {
        Client client = mock(Client.class);
        TestListener listener = new TestListener();
        server.addListener(listener);

        server.registerClient(client);
        server.unregisterClient(client);

        assertEquals(List.of(client), listener.disconnected);
    }

    /**
     * createSession() creates a session and stores it in activeSessions so it can be found by id.
     */
    @Test
    void createSession_storesSessionAndFindsById() {
        Player p1 = new Player(1, "u1", "");
        Player p2 = new Player(2, "u2", "");
        Game game = mock(Game.class);

        GameSession session = server.createSession(p1, p2, game);

        assertNotNull(session);
        int id = session.getSessionId();
        GameSession lookedUp = server.findSessionById(id);
        assertSame(session, lookedUp);
    }


    /**
     * playerMakeMove() returns false and does not notify listeners if session does not exist.
     */
    @Test
    void playerMakeMove_noSuchSessionReturnsFalseAndDoesNotNotify() {
        TestListener listener = new TestListener();
        server.addListener(listener);

        Player actor = new Player(1, "p", "");
        Move move = mock(Move.class);

        boolean result = server.playerMakeMove(99999, actor, move);

        assertFalse(result);
        assertTrue(listener.updatedSessions.isEmpty());
    }

    /**
     * playerMakeMove() delegates to GameSession.applyMove() and notifies listeners on success.
     */
    @Test
    void playerMakeMove_delegatesToSessionAndNotifies() {
        TestListener listener = new TestListener();
        server.addListener(listener);

        GameSession session = mock(GameSession.class);
        when(session.getSessionId()).thenReturn(42);

        Player actor = new Player(1, "p", "");
        Move move = mock(Move.class);
        when(session.applyMove(actor, move)).thenReturn(true);

        server.addSession(session);

        boolean result = server.playerMakeMove(42, actor, move);

        assertTrue(result);
        verify(session, times(1)).applyMove(actor, move);
        assertEquals(List.of(42), listener.updatedSessions);
    }

    /**
     * sendGameState() does nothing (no notifications) if the session does not exist.
     */
    @Test
    void sendGameState_noSessionDoesNothing() {
        TestListener listener = new TestListener();
        server.addListener(listener);

        server.sendGameState(777);

        assertTrue(listener.updatedSessions.isEmpty());
    }

    /**
     * sendGameState() notifies all listeners when the session exists.
     */
    @Test
    void sendGameState_existingSessionNotifiesListeners() {
        TestListener listener = new TestListener();
        server.addListener(listener);

        GameSession session = mock(GameSession.class);
        when(session.getSessionId()).thenReturn(10);
        server.addSession(session);

        server.sendGameState(10);

        assertEquals(List.of(10), listener.updatedSessions);
    }

    /**
     * Simple test listener that records calls.
     */
    private static class TestListener implements Listeners {
        final java.util.List<Client> connected = new ArrayList<>();
        final java.util.List<Client> disconnected = new ArrayList<>();
        final java.util.List<Integer> updatedSessions = new ArrayList<>();

        @Override
        public void onClientConnected(Client client) {
            connected.add(client);
        }

        @Override
        public void onClientDisconnected(Client client) {
            disconnected.add(client);
        }

        @Override
        public void onGameStateUpdated(int sessionId) {
            updatedSessions.add(sessionId);
        }
    }
}
