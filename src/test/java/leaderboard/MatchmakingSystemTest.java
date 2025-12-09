package leaderboard;


import core_logic.Board;
import core_logic.Player;
import core_logic.Rank;
import games.chess.Chess;
import games.go.Go;
import games.tictactoe.TicTacToe;
import network.GameSession;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MatchmakingSystemTest {
    MatchmakingSystem matchmakingSystem = MatchmakingSystem.getInstance();
    Player p1 = new Player(12345, "", "");
    Player p2 = new Player(12233, "", "");
    Player p3 = new Player(34612, "", "");
    Player p4 = new Player(78340, "", "");
    Board board = new Board(8, 8);
    Board board2 = new Board(3, 3);
    Chess chess = new Chess(board);
    TicTacToe ttt = new TicTacToe(board2, p1, p2);
    Go go = new Go();

    @BeforeEach
    void setup() {
        matchmakingSystem.getChessQueue().clear();
        matchmakingSystem.getGoQueue().clear();
        matchmakingSystem.getTTTQueue().clear();
    }

    /**
     * Singleton Tests
     */
    @Test
    void sameTwoInstancesTest() {
        MatchmakingSystem m2 = MatchmakingSystem.getInstance();

        Assertions.assertSame(matchmakingSystem, m2);
    }

    @Test
    void sameFieldTest() {
        MatchmakingSystem m2 = MatchmakingSystem.getInstance();
        p2.setRank(Rank.BRONZE);

        // Add a player to the "second" instance
        m2.addToQueue(p2, chess);

        Assertions.assertSame(matchmakingSystem.getChessQueue().peek(), m2.getChessQueue().peek());
    }

    /**
     * Add players to queue Tests
     */
    @Test
    void addPlayersSameQueue() {
        // Setup
        p1.setRank(Rank.BRONZE);
        p2.setRank(Rank.BRONZE);

        // Add them to queue
        matchmakingSystem.addToQueue(p1, chess);
        matchmakingSystem.addToQueue(p2, chess);

        // Check queue size
        int actual = matchmakingSystem.getChessQueue().size();
        int expected = 2;

        Assertions.assertEquals(expected, actual);
    }

    @Test
    void addPlayersDifferentQueue() {
        // Setup
        p1.setRank(Rank.BRONZE);
        p2.setRank(Rank.GOLD);

        // Add them to queue
        matchmakingSystem.addToQueue(p1, chess);
        matchmakingSystem.addToQueue(p2, ttt);

        // Check queue size
        int actual = matchmakingSystem.getChessQueue().size();
        int expected = 1;

        Assertions.assertEquals(expected, actual);
    }

    /**
     * Remove player from queue Tests
     */
    @Test
    void removeOnePlayer() {
        p1.setRank(Rank.GOLD);

        // Add then remove player from queue
        matchmakingSystem.addToQueue(p1, go);
        int before = matchmakingSystem.getGoQueue().size();

        matchmakingSystem.removeFromQueue(p1);
        int after = matchmakingSystem.getGoQueue().size();

        // The two should not be equal because the player was removed
        //System.out.printf("Before: %d, After: %d\n", before, after);
        Assertions.assertNotEquals(before, after);
    }

    @Test
    void removePlayerDifferentQueue() {
        // This test case verifies that removing a player from one queue will leave the other queues unaffected
        p1.setRank(Rank.SILVER);
        p2.setRank(Rank.GOLD);

        // Add players to different queues
        matchmakingSystem.addToQueue(p1, ttt);
        matchmakingSystem.addToQueue(p2, chess);
        int before = matchmakingSystem.getChessQueue().size();

        // Remove the player from the ttt queue
        matchmakingSystem.removeFromQueue(p1);
        int after = matchmakingSystem.getChessQueue().size();

        // Check that the chess queue remains unchanged
        //System.out.printf("Before: %d, After: %d\n", before, after);
        Assertions.assertEquals(before, after);
    }

    /**
     * Create match Tests
     */
    @Test
    void createMatch() {
        p1.setRank(Rank.BRONZE);
        p2.setRank(Rank.GOLD);
        p3.setRank(Rank.BRONZE);
        p4.setRank(Rank.BRONZE);

        matchmakingSystem.addToQueue(p1, chess);
        matchmakingSystem.addToQueue(p2, chess);
        matchmakingSystem.addToQueue(p3, chess);
        matchmakingSystem.addToQueue(p4, chess);

        GameSession match = matchmakingSystem.createMatch(matchmakingSystem.getChessQueue());

        int expected = 2;
        int actual = matchmakingSystem.getChessQueue().size();

        // Check that two players have been removed from the queue
        Assertions.assertEquals(expected, actual);

        // Check that the two players are the first two bronze players
        Assertions.assertSame(p1, match.getPlayerOne());
        Assertions.assertSame(p3, match.getPlayerTwo());
    }

    // This test case ensures that the queue will check the second player in the queue
    // if it fails to find an opponent for the first player
    @Test
    void createMatchSecondPlayer() {
        p1.setRank(Rank.BRONZE);
        p2.setRank(Rank.GOLD);
        p3.setRank(Rank.GOLD);
        p4.setRank(Rank.SILVER);

        matchmakingSystem.addToQueue(p1, chess);
        matchmakingSystem.addToQueue(p2, chess);
        matchmakingSystem.addToQueue(p3, chess);
        matchmakingSystem.addToQueue(p4, chess);

        GameSession match = matchmakingSystem.createMatch(matchmakingSystem.getChessQueue());

        int expectedSize = 2;
        int actualSize = matchmakingSystem.getChessQueue().size();

        // Check that two players have been removed from the queue
        Assertions.assertEquals(expectedSize, actualSize);

        // Check that the two players in the match are the first two GOLD players
        Assertions.assertSame(p2, match.getPlayerOne());
        Assertions.assertSame(p3, match.getPlayerTwo());
    }

    @Test
    void createMatchNotEnoughPlayers() {
        // Setup
        p1.setRank(Rank.SILVER);
        matchmakingSystem.addToQueue(p1, chess);

        // Call createMatch with only one player in the queue
        GameSession match = matchmakingSystem.createMatch(matchmakingSystem.getChessQueue());

        Assertions.assertNull(match);
    }

    @Test
    void noPlayersOfSameRank() {
        // Setup
        p1.setRank(Rank.GOLD);
        p2.setRank(Rank.SILVER);
        p3.setRank(Rank.BRONZE);

        // Add all players to the queue
        matchmakingSystem.addToQueue(p1, chess);
        matchmakingSystem.addToQueue(p2, chess);
        matchmakingSystem.addToQueue(p3, chess);

        // Attempt to create a match
        GameSession match = matchmakingSystem.createMatch(matchmakingSystem.getChessQueue());

        // No match should be created because none are the same rank
        Assertions.assertNull(match);
    }
}
