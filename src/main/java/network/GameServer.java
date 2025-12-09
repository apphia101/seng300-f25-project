// Game Server
// Edited by Zeel (Sleep-deprived)
// Changed SessionID from String->Int (coz Reasons)

// This is the Authority for the session.
// ITS THE SOURCE OF TRUTH (it knows the secret of One Piece)
// It stores all active sessions
// It stores all connected clients
// It owns the real game state (Canon event)
// Controls validation (apply move)
// Notifies listeners when something changes
// I made it look like network callbacks


package network;

import core_logic.Game;
import core_logic.Player;
import core_logic.Move;



import auth.AuthenticationSystem;
import leaderboard.Leaderboard;
import leaderboard.MatchmakingSystem;
import java.util.ArrayList;
import java.util.HashMap;


// Coordinator class
// Handles local sessions, clients, and notifies listeners.


public class GameServer {
    // Fields
    private HashMap<Integer, GameSession> activeSessions; // Map<sessionId, GameSession>
    private ArrayList<Client> connectedClients;
    private final ArrayList<Listeners> listeners;
    // Changed sessionID from String to Integer to reduce dependencies and increase potential for future expansion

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


    // Listener support
    public void addListener(Listeners listener) {
        if (listener != null && !listeners.contains(listener)) listeners.add(listener);
    }

    public void removeListener(Listeners listener) {
        listeners.remove(listener);
    }



    // ---------------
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

    // -------------------------------------------
    // Session management
    // -------------------------------
    public GameSession createSession(Player p1, Player p2, Game game) {
        GameSession session = new GameSession(p1, p2, game);
        activeSessions.put(session.getSessionId(), session);
        return session;
    }

    public GameSession findSessionById(int sessionId) {
        return activeSessions.get(sessionId);
    }
    public void addSession(GameSession session) {
        if (session == null) return;
        activeSessions.put(session.getSessionId(), session);
    }



    // Game state updates
    // Helper
    private void notifyGameStateUpdate(int sessionId) {
        for (Listeners l : listeners) {
            l.onGameStateUpdated(sessionId);
        }
    }


    public boolean playerMakeMove(int sessionId, Player actor, Move move) {
        GameSession session = findSessionById(sessionId);
        if (session == null) return false;

        boolean success = session.applyMove(actor, move);

        // Notify listeners about the updated state
        notifyGameStateUpdate(sessionId);

        return success;
    }


    public void sendGameState(int sessionId) {
        GameSession session = findSessionById(sessionId);
        if (session == null) return;

        for (Listeners l : listeners) {
            l.onGameStateUpdated(sessionId);
        }
    }

// NOT IMPLEMENTED YET
    private final MatchmakingSystem matchmakingSystem = MatchmakingSystem.getInstance();
    private final Leaderboard leaderboard = Leaderboard.getInstance();
    private final AuthenticationSystem authenticationSystem = AuthenticationSystem.getInstance();
    private final Database database = Database.getInstance();


    // Authentication & DB stubs
    // -------------------------------
    public boolean authenticate(String username, String password) {
        return authenticationSystem.authenticate(username, password);
    }

    public Player registerPlayer(String username, String password) {
        // create via AuthenticationSystem (returns Player already)
        Player p = (Player) AuthenticationSystem.getInstance().registerUser(username, password);
        if (p == null) return null;
        database.addPlayerData(p);
        return p;
    }

    public boolean addPlayerToDB() {
        return true;
    }

    public void sendGame(Game game) { }

    public void receiveGame(Game game) { }

    public void broadcastGame(Game game) { }

}
// True One Piece was the friends we made along the way

