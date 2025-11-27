package leaderboard;

// Singleton

import core_logic.Player;
import network.GameServer;

public class Leaderboard {
    private final Player[] topTenPlayers = new Player[10];
    private final GameServer server = GameServer.getInstance();

    // Private, unique instance
    private static final Leaderboard instance = new Leaderboard();

    // Private constructor
    private Leaderboard() {}

    // Return the unique instance
    public static synchronized Leaderboard getInstance() { return instance; }

    public Player[] getTopTenPlayers() {
        return topTenPlayers;
    }

    // private sortTopTen
        // get the list of all players from the gameServer
}
