package network;

import core_logic.Player;
import java.util.HashMap;

// Singleton

public class Database {
    // Fields
    private final HashMap<String, Player> allPlayers; // Username (Key): Player (Value)
    private final HashMap<Integer,  GameSession> allMatches; // Username (Key): Player (Value)

    // Private, unique instance
    private static final Database instance = new Database();

    // Private constructor
    private Database() {
        allPlayers = new HashMap<>();
        allMatches = new HashMap<>();
    }

    // Return the unique instance
    public static synchronized Database getInstance() { return instance; }

    // Getters
    public HashMap<String, Player> getAllPlayers() {
        return allPlayers;
    }
    public HashMap<Integer, GameSession> getAllMatches() {
        return allMatches;
    }

    // Methods
    public boolean addMatchData(GameSession match) {
        return true;
    }
    public boolean addPlayerData(Player player) {
        return true;
    }

    public GameSession getMatchData(int sessionId) {
        return null;
    }
    public Player getPlayerData(String username) {
        return null;
    }
}
