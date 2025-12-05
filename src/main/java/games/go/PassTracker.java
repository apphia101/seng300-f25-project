package games.go;

import core_logic.Player;

/**
 * helper to track consecutive passes between two players
 * recordPass(player) returns true when the game should end (two consecutive passes)
 */
public class PassTracker {
    private int consecutivePasses = 0;
    private Player lastPasser = null;

    public boolean recordPass(Player player) {
        if (player == null) return false;
        if (player.equals(lastPasser)) {
            consecutivePasses++;
        } else {
            consecutivePasses = 1;
        }
        lastPasser = player;
        return consecutivePasses >= 2;
    }

    public void reset() {
        consecutivePasses = 0;
        lastPasser = null;
    }

    public int getConsecutivePasses() { return consecutivePasses; }
    public Player getLastPasser() { return lastPasser; }
}

