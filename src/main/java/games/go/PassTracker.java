package games.go;

import core_logic.Player;

/**
 * helper to track consecutive passes between two players
 * recordPass(player) returns true when the game should end (two consecutive passes)
 */
public class PassTracker {
    private Player lastPasser = null;
    private boolean lastWasPass = false;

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

    public void reset() {
        lastWasPass = false;
        lastPasser = null;
    }
}

