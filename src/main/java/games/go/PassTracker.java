package games.go;

import core_logic.Player;

/**
 * helper to track consecutive passes between two players
 * recordPass(player) returns true when the game should end (two consecutive passes)
 */
public class PassTracker {
    private Player lastPasser = null;
    private boolean lastWasPass = false;

    /**
     * record a pass by the given player
     * @param player the player who passed
     * @return true if both players have passed consecutively, false otherwise
     */
    public boolean recordPass(Player player) {
        if (lastWasPass && lastPasser != null && !lastPasser.equals(player)) {
            // both players passed consecutively
            lastWasPass = false;
            lastPasser = null;
            return true;
        } else {
            lastWasPass = true;
            lastPasser = player;
            return false; // first pass, game continues
        }
    }

    /**
     * reset the pass tracker (e.g., after a non-pass move)
     */
    public void reset() {
        lastWasPass = false;
        lastPasser = null;
    }
}

