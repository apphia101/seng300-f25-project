package network;

import auth.AuthenticationSystem;
import core_logic.Game;
import leaderboard.Leaderboard;
import leaderboard.MatchmakingSystem;
import java.util.ArrayList;
import java.util.HashMap;

// Coordinator class; Singleton

public class GameServer {
    // Fields
    private HashMap<String, GameSession> activeSessions; // Map<sessionId, GameSession>
    private ArrayList<Client> connectedClients;

    private final MatchmakingSystem matchmakingSystem = MatchmakingSystem.getInstance();
    private final Leaderboard leaderboard = Leaderboard.getInstance();
    private final AuthenticationSystem authenticationSystem = AuthenticationSystem.getInstance();
    private final Database database = Database.getInstance();

    // Private, unique instance
    private static final GameServer instance = new GameServer();

    // Private constructor
    private GameServer() {}

    // Return the unique instance
    public static synchronized GameServer getInstance() { return instance; }

    // Methods
    public boolean authenticateClient(Client client) {
        return true;
    }
    public boolean addPlayerToDB() {
        return true;
    }

    // Takes the local game state of a client and the sessionId of its true game state,
    // Then updates the true game state
    public void updateGameState(int trueStateSessionId, Game updatedLocalState) {

    }

    // Used in updateGameState to find the session to-update
    private GameSession findSessionById(int sessionId) {
        return null;
    }

    // Sends the updated true game state to the opponent client
    public void sendGameState(int sessionId) {

    }

}
