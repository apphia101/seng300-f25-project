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

    public Player[] getTopTenPlayers() {
        // add the top ten players in the leaderboard

        return topTenPlayers;
    }

    /**
     *
     * @param allPlayers: Map of players from the database
     */
    public void sortLeaderboard(HashMap<String, Player> allPlayers) {
        // Get the list of players from the map

        // Sort the list
        leaderboard = mSort((ArrayList<Player>) allPlayers.values());
    }


    private ArrayList<Player> mSort(ArrayList<Player> list) {
        // Check if the base case has been reached; stop splitting
        if (list.size() <= 1) {
            return list;
        }

        // Split the list
        int mid = list.size() / 2;
        ArrayList<Player> left = new ArrayList<>(list.subList(0, mid));
        ArrayList<Player> right = new ArrayList<>(list.subList(0, mid));

        // Split the sub-lists further
        left = mSort(left);
        right = mSort(right);

        // Merge the sub-lists
        return mSortMerge(left, right);
    }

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
            mergedList.add(left.get(j++));
        }

        // Return the sorted, merged list
        return mergedList;
    }
}
