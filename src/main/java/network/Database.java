package network;

import core_logic.Player;
import java.util.HashMap;

// Singleton

public class Database {
    // Fields
    private final HashMap<String, Player> allPlayers; // Username (Key): Player (Value)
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
