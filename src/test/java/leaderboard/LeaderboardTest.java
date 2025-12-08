package leaderboard;

import core_logic.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.util.ArrayList;
import java.util.HashMap;

public class LeaderboardTest {
    HashMap<String, Player> allPlayers = new HashMap<>();
    Player p1 = new Player(12345, "", "");
    Player p2 = new Player(11223, "", "");
    Player p3 = new Player(14040, "", "");
    Player p4 = new Player(75737, "", "");
    Player p5 = new Player(41626, "", "");
    Player p6 = new Player(12820, "", "");
    Player p7 = new Player(66369, "", "");
    Player p8 = new Player(79415, "", "");
    Player p9 = new Player(78456, "", "");
    Player p10 = new Player(64828, "", "");
    Player p11 = new Player(88632, "", "");

    @BeforeEach
    void setup() {
        allPlayers = new HashMap<>();
        p1.setSkillRating(1000);
        p2.setSkillRating(2000);
        p3.setSkillRating(1500);
        p4.setSkillRating(7500);
        p5.setSkillRating(400);
        p6.setSkillRating(600);
        p7.setSkillRating(4000);
        p8.setSkillRating(3000);
        p9.setSkillRating(40);
        p10.setSkillRating(2500);
        p11.setSkillRating(150);
        // Ranking: p4, p7, p8, p10, p2, p3, p1, p6, p5, p11, p9
    }

    /**
     * Singleton Tests
     */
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

    /**
     * Sorting Tests
     */
    @Test
    void sortingTest() {
        // Set up the map of players
        Leaderboard leaderboard = Leaderboard.getInstance();

        allPlayers.put("12345", p1);
        allPlayers.put("11223", p2);
        allPlayers.put("14040", p3);

        // Get the actual list result
        leaderboard.sortLeaderboard(allPlayers);
        ArrayList<Player> result = leaderboard.getLeaderboardList();

        // Create the expected list
        ArrayList<Player> expected = new ArrayList<>();
        expected.add(p2); expected.add(p3); expected.add(p1);
        boolean allSame = true;

        // Check that the result is in the correct order
        for (int i = 0; i < 3; i++) {
            if (expected.get(i).getPlayerId() != result.get(i).getPlayerId()) {
                allSame = false;
                break;
            }
        }

        Assertions.assertTrue(allSame);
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

    /**
     * TopTen Tests
     */
    @Test
    void fillTop10() {
        // Create the map
        allPlayers.put("12345", p1);
        allPlayers.put("11223", p2);
        allPlayers.put("14040", p3);
        allPlayers.put("75737", p4);
        allPlayers.put("41626", p5);
        allPlayers.put("12820", p6);
        allPlayers.put("66369", p7);
        allPlayers.put("79415", p8);
        allPlayers.put("78456", p9);
        allPlayers.put("64828", p10);
        allPlayers.put("88632", p11);

        // Sort the leaderboard
        Leaderboard leaderboard = Leaderboard.getInstance();
        leaderboard.sortLeaderboard(allPlayers);

        // Call fillTopTen
        leaderboard.fillTopTen();
        Player[] resultArr = leaderboard.getTopTenPlayers();

        // Ranking: p4, p7, p8, p10, p2, p3, p1, p6, p5, p11, p9 (<-- should be excluded in the top ten)
        boolean inArr = false;

        // Check if p9 is in the array; p9 should not be in the array
        for (int i = 0; i < 10; i++) {
            if (resultArr[i].getPlayerId() == p9.getPlayerId()) {
                inArr = true;
                break;
            }
        }

        Assertions.assertFalse(inArr);
    }

    @Test
    void fillTopSix() {
        allPlayers.put("12345", p1);
        allPlayers.put("11223", p2);
        allPlayers.put("14040", p3);
        allPlayers.put("75737", p4);
        allPlayers.put("41626", p5);
        allPlayers.put("12820", p6);
        // Ranking: p4, p2, p3, p1, p6, p5

        Leaderboard leaderboard = Leaderboard.getInstance();
        leaderboard.sortLeaderboard(allPlayers);

        leaderboard.fillTopTen();

        boolean allSame = true;
        Player[] resultArr = leaderboard.getTopTenPlayers();
        Player[] expectedArr = {p4, p2, p3, p1, p6, p5, null, null, null, null};

        // Check that the contents of both arrays match
        for (int i = 0; i < 6; i++) {
            if (resultArr[i].getPlayerId() != expectedArr[i].getPlayerId()) {
                allSame = false;
                break;
            }
        }
        // Null elements
        for (int i = 6; i < 10; i++) {
            if (resultArr[i] != expectedArr[i]) {
                allSame = false;
                break;
            }
        }

        Assertions.assertTrue(allSame);
    }

    /**
     * GetPlayerRanking Tests
     */
    @Test
    void getExistingPlayerRanking() {
        allPlayers.put("12345", p1);
        allPlayers.put("11223", p2);
        allPlayers.put("14040", p3);
        allPlayers.put("75737", p4);
        allPlayers.put("41626", p5);
        allPlayers.put("12820", p6);
        allPlayers.put("66369", p7);
        allPlayers.put("79415", p8);
        allPlayers.put("78456", p9);
        allPlayers.put("64828", p10);
        allPlayers.put("88632", p11);

        Leaderboard leaderboard = Leaderboard.getInstance();
        leaderboard.sortLeaderboard(allPlayers);

        // Search for p9's ranking; 11th place
        int result = leaderboard.getPlayerLeaderboardRank(78456);
        int expected = 11;

        Assertions.assertEquals(expected, result);
    }

    @Test
    void getNonExistentPlayerRanking() {
        allPlayers.put("12345", p1);
        allPlayers.put("11223", p2);
        allPlayers.put("14040", p3);
        allPlayers.put("75737", p4);
        allPlayers.put("41626", p5);
        allPlayers.put("12820", p6);
        allPlayers.put("66369", p7);
        allPlayers.put("79415", p8);
        allPlayers.put("78456", p9);
        allPlayers.put("64828", p10);
        allPlayers.put("88632", p11);

        Leaderboard leaderboard = Leaderboard.getInstance();
        leaderboard.sortLeaderboard(allPlayers);

        int result = leaderboard.getPlayerLeaderboardRank(99999);
        int expected = -1;

        Assertions.assertEquals(expected, result);
    }
}
