package leaderboard;

// Singleton class

import core_logic.Player;
import network.GameServer;
import java.util.ArrayList;
import java.util.HashMap;

public class Leaderboard {
    // Fields
    private final Player[] topTenPlayers = new Player[10];
    private final GameServer server = GameServer.getInstance(); // probably don't need
    private ArrayList<Player> leaderboard = new ArrayList<>();

    // Private, unique instance
    private static final Leaderboard instance = new Leaderboard();

    // Private constructor
    private Leaderboard() {}

    // Return the unique instance
    public static synchronized Leaderboard getInstance() { return instance; }

    // Getters and setters
    public ArrayList<Player> getLeaderboardList() {
        return leaderboard;
    }
    public void setLeaderboardList(ArrayList<Player> newLeaderboard) {
        leaderboard = newLeaderboard;
    }

    public Player[] getTopTenPlayers() {
        return topTenPlayers;
    }

    // Methods
    /**
     * Assumes that the leaderboard is already sorted
     * Adds the top ten players from the leaderboard into the array
     * If the leaderboard has less than 10 players, the rest of the spots in the array are filled with NULL
     */
    public void fillTopTen() {
        int i = 0;

        // Copy players over from the leaderboard to the array
        while (i < leaderboard.size() && i < 10) {
            topTenPlayers[i] = leaderboard.get(i);
            i++;
        }

        // Fill in the rest of the array if the leaderboard had less than 10 players
        while (i < 10) {
            topTenPlayers[i] = null;
            i++;
        }
    }

    /**
     * Checks for the matching player in the leaderboard using their playerId
     * Assumes that the leaderboard is already sorted
     * @param player: The player to search for
     * @return The player's index in the leaderboard list +1 (e.g., 0th position returns 1)
     * Returns a -1 otherwise, indicating that the player was not found in the leaderboard at all
     */
    public int getPlayerLeaderboardRank(Player player) {
        // Loop through the leaderboard to get the player's position
        for (int i = 0; i < leaderboard.size(); i++) {
            if (player.getPlayerId() == leaderboard.get(i).getPlayerId()) {
                // Return their ranking; ranking is plus one so that the first place isn't "0th" place
                return i+1;
            }
        }

        return -1; // player not found in the leaderboard
    }
    // This overloaded version takes in a playerId rather than a pointer to a Player
    public int getPlayerLeaderboardRank(int playerId) {
        // Loop through the leaderboard to get the player's position
        for (int i = 0; i < leaderboard.size(); i++) {
            if (playerId == leaderboard.get(i).getPlayerId()) {
                // Return their ranking; ranking is plus one so that the first place isn't "0th" place
                return i+1;
            }
        }

        return -1; // player not found in the leaderboard
    }

    /**
     * Points the leaderboard field to a new list of sorted Players
     * @param allPlayers: Map of players from the database
     */
    public void sortLeaderboard(HashMap<Integer, Player> allPlayers) {
        leaderboard = new ArrayList<>(allPlayers.values());

        // Sort the list of players given from the map
        leaderboard = mSort(leaderboard);
    }

    /**
     * Uses merge sort to sort a given list of players by their rating
     * Returns back the given list if it is empty
     * @param list: List of Player objects
     * @return a sorted list of Players
     */
    private ArrayList<Player> mSort(ArrayList<Player> list) {
        // Check if the base case has been reached; stop splitting
        if (list.size() <= 1) {
            return list;
        }

        // Split the list
        int mid = list.size() / 2;
        ArrayList<Player> left = new ArrayList<>(list.subList(0, mid));
        ArrayList<Player> right = new ArrayList<>(list.subList(mid, list.size()));

        // Split the sub-lists further
        left = mSort(left);
        right = mSort(right);

        // Merge the sub-lists
        return mSortMerge(left, right);
    }

    // Merges two sub-lists and returns the sorted total list
    private ArrayList<Player> mSortMerge(ArrayList<Player> left, ArrayList<Player> right) {
        ArrayList<Player> mergedList = new ArrayList<>();

        // Pointers for both sub-lists
        int i = 0, j = 0;

        // Iterate through both sub-lists using the pointers
        while (i < left.size() && j < right.size()) {
            // Compare the rating of the ith player in the left list with the jth player in the right list
            if (left.get(i).getSkillRating() >= right.get(j).getSkillRating()) {
                // Add the player in the left list and increment the counter
                mergedList.add(left.get(i++));
            } else {
                mergedList.add(right.get(j++));
            }
        }

        // Add any remaining players in whichever list isn't finished
        while (i < left.size()) {
            mergedList.add(left.get(i++));
        }
        while (j < right.size()) {
            mergedList.add(right.get(j++));
        }

        // Return the sorted, merged list
        return mergedList;
    }
}
