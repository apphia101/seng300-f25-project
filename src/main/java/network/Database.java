package network;

import core_logic.Player;
import java.util.HashMap;

// Singleton

public class Database {
    // Fields
    private final HashMap<Integer, Player> allPlayers; // Username (Key): Player (Value)
    private final HashMap<Integer, GameSession> allMatches; // Username (Key): Player (Value)

    //BLOCK 1 START
    // Private, unique instance
    private static final Database instance = new Database();

    // Private constructor
    private Database() {
        allPlayers = new HashMap<>();
        allMatches = new HashMap<>();
    }
    //BLOCK 1 END

    //----Comment Block1 and uncomment Block2 for tests with FakeDatabase----//

    //BLOCK 2 START
//    protected static  Database instance = new Database();
//    public static synchronized void setInstance(Database newInstance) {
//        if (newInstance == null) {
//            throw new IllegalArgumentException("Database instance cannot be null");
//        }
//        instance = newInstance;
//    }
//    Database() {
//        allPlayers = new HashMap<>();
//        allMatches = new HashMap<>();
//    }
    //BLOCK 2 END

    // Return the unique instance
    public static synchronized Database getInstance() { return instance; }

    // Getters
    public HashMap<Integer, Player> getAllPlayers() {
        return allPlayers;
    }
    public HashMap<Integer, GameSession> getAllMatches() {
        return allMatches;
    }

    // Methods
    public boolean addMatchData(GameSession match) {
        // Overwrites the old match data if the sessionId already exists
        allMatches.put(match.getSessionId(), match);
        return true;
    }
    public boolean addPlayerData(Player player) {
        allPlayers.put(player.getPlayerId(), player);
        return true;
    }

    public GameSession getMatchData(int sessionId) {
        // Check if the sessionId doesn't exist
        if (!allMatches.containsKey(sessionId)) {
            return null;
        }

        return allMatches.get(sessionId);
    }
    public Player getPlayerData(int playerId) {
        // Check if the playerId doesn't exist
        if (!allMatches.containsKey(playerId)) {
            return null;
        }

        return allPlayers.get(playerId);
    }
}
