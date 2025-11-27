package network;

import core_logic.Player;
import java.util.HashMap;

// Singleton

public class Database {
    // Fields
    private final HashMap<String, Player> players; // Username (Key): Player (Value)
    private final HashMap<Integer, GameSession> matches; // Username (Key): Player (Value)

    // Private, unique instance
    private static final Database instance = new Database();

    // Private constructor
    private Database() {
        players = new HashMap<>();
        matches = new HashMap<>();
    }

    // Return the unique instance
    public static synchronized Database getInstance() { return instance; }

    // Getters
    public HashMap<String, Player> getPlayers() {
        return players;
    }
    public HashMap<Integer, GameSession> getMatches() {
        return matches;
    }

    // Methods
    public void addMatchData(GameSession match) {

    }
    public void addPlayerData() {

    }

    public GameSession getMatchData(int sessionId) {
        return null;
    }
    public Player getPlayerData(String username) {
        return null;
    }
}
