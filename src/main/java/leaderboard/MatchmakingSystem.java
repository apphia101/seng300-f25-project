package leaderboard;

import core_logic.Game;
import core_logic.Player;
import core_logic.Rank;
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

    // Getters
    public Queue<Player> getBronzeQueue() {
        return bronzeQueue;
    }
    public Queue<Player> getSilverQueue() {
        return silverQueue;
    }
    public Queue<Player> getGoldQueue() {
        return goldQueue;
    }

    // Methods

    /**
     * Adds a player to the queue corresponding to their rank, sets their selected game
     * @param player: The player wishing to join a queue
     * @param game: The game they selected
     */
    public void addToQueue(Player player, Game game) {
        if (player == null || game == null) { return; }

        switch (player.getRank()) {
            case Rank.BRONZE:
                bronzeQueue.offer(player);
                break;
            case Rank.SILVER:
                silverQueue.offer(player);
                break;
            case Rank.GOLD:
                goldQueue.offer(player);
        }

        player.setSelectedGame(game);
    }

    /**
     * Used when a player selects "Leave Queue"
     * @param player: The player to-leave to the queue
     * @param game: The game they are leaving
     */
    public void removeFromQueue(Player player, Game game) {
        if (player == null || game == null) { return; }

        switch (player.getRank()) {
            case Rank.BRONZE:
                bronzeQueue.remove(player);
                break;
            case Rank.SILVER:
                silverQueue.remove(player);
                break;
            case Rank.GOLD:
                goldQueue.remove(player);
        }

        player.setSelectedGame(null);
    }

    /**
     * Dequeues the first two players of the given queue to create a match
     * @param queue: The queue to check
     * @return A gameSession with both players and the initial state of the game
     */
    public GameSession createMatch(Queue<Player> queue) {
        // Check if the given queue has at least two players
        if (queue.size() < 2) { return null; }

        // Remove the first two players from the queue
        Player p1 = queue.poll();
        Player p2 = queue.poll();

        // Every player in the queue must have been added alongside a game
        Game game = p1.getSelectedGame();

        return new GameSession(p1, p2, game);
    }
}
