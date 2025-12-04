package network;

import core_logic.Game;
import core_logic.Player;


import auth.AuthenticationSystem;
import leaderboard.Leaderboard;
import leaderboard.MatchmakingSystem;
import java.util.ArrayList;
import java.util.HashMap;


/**
 * Coordinator class
 * Handles local sessions, clients, and notifies listeners.
 */

public class GameServer {
    // Fields
    private HashMap<Integer, GameSession> activeSessions; // Map<sessionId, GameSession>
    private ArrayList<Client> connectedClients;
    private final ArrayList<Listeners> listeners;

    // Singleton instance
    private static final GameServer instance = new GameServer();

    private GameServer() {
        activeSessions = new HashMap<>();
        connectedClients = new ArrayList<>();
        listeners = new ArrayList<>();
    }

    public static synchronized GameServer getInstance(){
        return instance;
    }

    // -------------------------------
    // Listener support
    // -------------------------------
    public void addListener(Listeners listener) {
        if (listener != null && !listeners.contains(listener)) listeners.add(listener);
    }

    public void removeListener(Listeners listener) {
        listeners.remove(listener);
    }



    private final MatchmakingSystem matchmakingSystem = MatchmakingSystem.getInstance();
    private final Leaderboard leaderboard = Leaderboard.getInstance();
    private final AuthenticationSystem authenticationSystem = AuthenticationSystem.getInstance();
    private final Database database = Database.getInstance();

    // -------------------------------
    // Client management
    // -------------------------------
    public boolean registerClient(Client client) {
        if (connectedClients.contains(client)) return false;
        connectedClients.add(client);
        for (Listeners l : listeners) l.onClientConnected(client);
        return true;
    }

    public void unregisterClient(Client client) {
        connectedClients.remove(client);
        for (Listeners l : listeners) l.onClientDisconnected(client);
    }

    // -------------------------------
    // Session management
    // -------------------------------
    public GameSession createSession(Player p1, Player p2, Game game) {
        GameSession session = new GameSession(p1, p2, game);
        activeSessions.put(session.getSessionId(), session);
        return session;
    }

    private GameSession findSessionById(int sessionId) {
        return activeSessions.get(sessionId);
    }



    // Methods
    public boolean authenticateClient(Client client) {
        return true;
    }
    public boolean addPlayerToDB() {
        return true;
    }
    public void sendGame(Game game) {
        return;
    }
    public void receiveGame(Game game) {
        return;
    }

    public void broadcastGame(Game game) {
        return;
    }

    private void listener(){
        return;
    }


    // Takes the local game state of a client and the sessionId of its true game state,
    // Then updates the true game state
    public void updateGameState(int trueStateSessionId, Game updatedLocalState) {

    }


    // Sends the updated true game state to the opponent client
    public void sendGameState(int sessionId) {

    }

}
