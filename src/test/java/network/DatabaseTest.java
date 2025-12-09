package network;

import core_logic.Board;
import core_logic.Game;
import core_logic.Player;
import games.chess.Chess;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseTest {

    private Database db;

    @BeforeEach
    void setUp() {
        db = Database.getInstance();
        db.clearDataBase();
    }

    /**
     * Helper to build a simple Player with a given id.
     */
    private Player createDummyPlayer(int id) {
        return new Player(id, "user", "password");
    }

    /**
     * Helper to build a simple GameSession with a given session id. Will use Chess for test cases
     */
    private GameSession createDummyMatch() {
        Player p1 = createDummyPlayer(1);
        Player p2 = createDummyPlayer(2);
        Board board = new Board(8, 8);
        Game dummyGame = new Chess(board);
        return new GameSession(p1, p2, dummyGame);
    }

    // ----------------------------------------------------------------------
    // Singleton behaviour
    // ----------------------------------------------------------------------

    /**
     * Verifies that getInstance() always returns the same Database object.
     */
    @Test
    void getInstance_returnsSameSingleton() {
        Database d1 = Database.getInstance();
        Database d2 = Database.getInstance();
        assertSame(d1, d2);
    }

    // ----------------------------------------------------------------------
    // addPlayerData / getAllPlayers
    // ----------------------------------------------------------------------

    /**
     * Ensures addPlayerData() stores the player in the underlying players map.
     */
    @Test
    void addPlayerData_storesPlayer() {
        Player p = createDummyPlayer(12345);

        boolean result = db.addPlayerData(p);

        assertTrue(result);
        assertEquals(p, db.getAllPlayers().get(p.getPlayerId()));
    }

    // ----------------------------------------------------------------------
    // addMatchData / getAllMatches
    // ----------------------------------------------------------------------

    /**
     * Ensures addMatchData() stores the match in the underlying matches map.
     */
    @Test
    void addMatchData_storesMatch() {
        GameSession match = createDummyMatch();

        boolean result = db.addMatchData(match);

        assertTrue(result);
        assertEquals(match, db.getAllMatches().get(match.getSessionId()));
    }



    // ----------------------------------------------------------------------
    // getMatchData
    // ----------------------------------------------------------------------

    /**
     * Ensures getMatchData() returns the match when the session id exists.
     */
    @Test
    void getMatchData_existingIdReturnsMatch() {
        GameSession match = createDummyMatch();
        int id = match.getSessionId();

        db.addMatchData(match);

        GameSession fetched = db.getMatchData(id);
        assertSame(match, fetched);
    }


    /**
     * Ensures getMatchData() returns null when the session id is unknown.
     */
    @Test
    void getMatchData_nonExistingIdReturnsNull() {
        GameSession fetched = db.getMatchData(9999);
        assertNull(fetched);
    }

    // ----------------------------------------------------------------------
    // getPlayerData
    // ----------------------------------------------------------------------

    /**
     * Ensures getPlayerData() returns the player when the player id exists.
     */
    @Test
    void getPlayerData_existingIdReturnsPlayer() {
        Player p = createDummyPlayer(12345);
        db.addPlayerData(p);

        Player fetched = db.getPlayerData(12345);

        assertSame(p, fetched);
    }

    /**
     * Ensures getPlayerData() returns null when the player id is unknown.
     */
    @Test
    void getPlayerData_nonExistingIdReturnsNull() {
        Player fetched = db.getPlayerData(12345);
        assertNull(fetched);
    }

    // ----------------------------------------------------------------------
    // clearDataBase
    // ----------------------------------------------------------------------

    /**
     * Verifies that clearDataBase() empties both players and matches maps.
     */
    @Test
    void clearDataBase_emptiesAllMaps() {
        Player p = createDummyPlayer(12345);
        GameSession match = createDummyMatch();
        db.addPlayerData(p);
        db.addMatchData(match);

        assertFalse(db.getAllPlayers().isEmpty());
        assertFalse(db.getAllMatches().isEmpty());

        db.clearDataBase();

        assertTrue(db.getAllPlayers().isEmpty());
        assertTrue(db.getAllMatches().isEmpty());
    }
}
