package leaderboard;

import core_logic.Game;
import core_logic.Player;
import network.GameSession;
import java.util.ArrayDeque;
import java.util.Queue;

// Singleton

public class MatchmakingSystem {
    // Fields
    private final Queue<Player> bronzeQueue = new ArrayDeque<>();
    private final Queue<Player> silverQueue = new ArrayDeque<>();
    private final Queue<Player> goldQueue = new ArrayDeque<>();
    // ArrayDeque methods: poll() (dequeue), offer(E e) (enqueue), remove(E e), size(), peek(), clear()

    // Private, unique instance
    private static final MatchmakingSystem instance = new MatchmakingSystem();

    // Private constructor
    private MatchmakingSystem() {}

    // Return the unique instance
    public static synchronized MatchmakingSystem getInstance() { return instance; }

    // Methods
    // Adds a player to the queue corresponding to their rank, sets their selected game
    public void addToQueue(Player player, Game game) {

    }

    public void removeFromQueue(Player player) {

    }

    public GameSession createMatch(Queue<Player> queue) {
        return null;
    }
}
