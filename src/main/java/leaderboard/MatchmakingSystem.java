package leaderboard;

import core_logic.Game;
import core_logic.Player;
import core_logic.Rank;
import games.chess.Chess;
import games.go.Go;
//import games.tictactoe.TicTacToe;
import network.GameSession;
import java.util.ArrayDeque;
import java.util.Queue;

// Singleton

public class MatchmakingSystem {
    // Fields
    private final Queue<Player> chessQueue = new ArrayDeque<>();
    private final Queue<Player> goQueue = new ArrayDeque<>();
    private final Queue<Player> tttQueue = new ArrayDeque<>();
    // ArrayDeque methods: poll() (dequeue), offer(E e) (enqueue), remove(E e), size(), peek(), clear()

    // Private, unique instance
    private static final MatchmakingSystem instance = new MatchmakingSystem();

    // Private constructor
    private MatchmakingSystem() {}

    // Return the unique instance
    public static synchronized MatchmakingSystem getInstance() { return instance; }

    // Getters
    public Queue<Player> getChessQueue() {
        return chessQueue;
    }
    public Queue<Player> getGoQueue() {
        return goQueue;
    }
    public Queue<Player> getTTTQueue() {
        return tttQueue;
    }

    // Methods

    /**
     * Adds a player to the queue corresponding to their rank, sets their selected game
     * @param player: The player wishing to join a queue
     * @param game: The game they selected
     */
    public void addToQueue(Player player, Game game) {
        if (player == null || game == null) { return; }

        // Add player to the respective queue based on the game selected
        if (game instanceof Chess) {
            chessQueue.offer(player);
        }
        else if (game instanceof Go) {
            goQueue.offer(player);
        }
        else {
            tttQueue.offer(player);
        }

        player.setSelectedGame(game);
    }

    /**
     * Used when a player selects "Leave Queue"
     * @param player: The player to-leave to the queue
     */
    public void removeFromQueue(Player player) {
        if (player == null) { return; }

        Game game = player.getSelectedGame();

        // Add player to the respective queue based on the game selected
        if (game instanceof Chess) {
            chessQueue.offer(player);
        }
        else if (game instanceof Go) {
            goQueue.offer(player);
        }
        else {
            tttQueue.offer(player);
        }

        player.setSelectedGame(null);
    }

    /**
     * Dequeues the first two players with matching rank of the given queue to create a match
     * @param queue: The queue to check
     * @return A gameSession with both players and the initial state of the game
     * Returns a null pointer if the queue size is less than 2 or if no two players of the same rank are in the queue
     */
    public GameSession createMatch(Queue<Player> queue) {
        // Check if the given queue has at least two players
        if (queue.size() < 2) { return null; }

        // Check the rank of every player in the queue for each player in the queue
        for (int i = 0; i < queue.size(); i++) {
            Player p1 = getAt(queue, i);

            // Loop through every following entry
            for (int j = i+1; j < queue.size(); j++) {
                Player opponent = getAt(queue, j);

                if (p1.getRank().equals(opponent.getRank())) {
                    // Remove both players from the queue
                    queue.remove(p1);
                    queue.remove(opponent);

                    // Every player in the queue must have been added alongside a game
                    Game game = p1.getSelectedGame();
                    return new GameSession(p1, opponent, game);
                }
            }
        }

        return null; // No players with matching rank were found in the queue, no match created
    }

    // Helper function to get the element at a specific index in a queue
    private Player getAt(Queue<Player> queue, int index) {
        // Check for index out of bounds
        if (queue.isEmpty() || index < 0) {
            return null;
        }

        // Iterate until i reaches the given index, then return the player in the queue
        int i = 0;
        for (Player p : queue) {
            if (i == index) {
                return p;
            }
            i++;
        }

        return null;
    }
}
