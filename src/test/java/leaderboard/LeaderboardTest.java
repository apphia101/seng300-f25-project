package leaderboard;

import core_logic.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.util.ArrayList;
import java.util.HashMap;

public class LeaderboardTest {
    HashMap<String, Player> allPlayers = new HashMap<>();

    @BeforeEach
    void setup() {
        allPlayers = new HashMap<>();
    }

    @Test
    void sameTwoInstancesTest() {
        Leaderboard l1 = Leaderboard.getInstance();
        Leaderboard l2 = Leaderboard.getInstance();

        Assertions.assertSame(l1, l2);
    }

    @Test
    void sameFieldTest() {
        Leaderboard l1 = Leaderboard.getInstance();
        Leaderboard l2 = Leaderboard.getInstance();

        // Add the leaderboard list to only l2
        ArrayList<Player> leaderboard = new ArrayList<>();
        l2.setLeaderboardList(leaderboard);

        Assertions.assertSame(l1.getLeaderboardList(), l2.getLeaderboardList());
    }

    @Test
    void sortingTest() {
        // Set up the map of players
        Leaderboard leaderboard = Leaderboard.getInstance();
        Player p1 = new Player(12345, "", "");
        p1.setSkillRating(1000);

        Player p2 = new Player(11223, "", "");
        p2.setSkillRating(2000);

        Player p3 = new Player(14040, "", "");
        p3.setSkillRating(1500);

        allPlayers.put("12345", p1);
        allPlayers.put("11223", p2);
        allPlayers.put("14040", p3);

        // Get the actual list result
        leaderboard.sortLeaderboard(allPlayers);
        ArrayList<Player> result = leaderboard.getLeaderboardList();

        // Create the expected list
        ArrayList<Player> expected = new ArrayList<>();
        expected.add(p2); expected.add(p3); expected.add(p1);

        // Check that the result is in the correct order
        for (int i = 0; i < 3; i++) {
            Assertions.assertEquals(expected.get(i).getPlayerId(), result.get(i).getPlayerId());
        }
    }

    @Test
    void emptyLeaderboardSortTest() {
        // Setup
        Leaderboard leaderboard = Leaderboard.getInstance();
        HashMap<String, Player> emptyMap = new HashMap<>();

        // Get the result
        leaderboard.sortLeaderboard(emptyMap);
        int result = leaderboard.getLeaderboardList().size();
        int expected = 0;

        Assertions.assertSame(expected, result);
    }
}
