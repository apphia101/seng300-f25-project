package network;

// A specific match between two players

import core_logic.Game;
import core_logic.Player;

import java.util.concurrent.ThreadLocalRandom;

public class GameSession {
    // Fields
    private final Player playerOne;
    private final Player playerTwo;

    private final int sessionId;

    private Game canonState;
    private Player winner;
    private Player currentTurn;
    private boolean finished;

    // Constructor
    public GameSession(Player p1, Player p2, Game startingState) {
        this.playerOne = p1;
        this.playerTwo = p2;
        this.sessionId = ThreadLocalRandom.current().nextInt(1_000_000, 9_999_999);
        this.canonState = startingState;
        this.winner = null;
        this.currentTurn = p1;
        this.finished = false;
    }

    // ------------------------------------------------------------
    // BASIC GETTERS
    // ------------------------------------------------------------
    public int getSessionId() {
        return sessionId;
    }

    public Player getPlayerOne() {
        return playerOne;
    }

    public Player getPlayerTwo() {
        return playerTwo;
    }

    public Game getCanonState() {
        return canonState;
    }

    public Player getCurrentTurn() {
        return currentTurn;
    }

    public Player getWinner() {
        return winner;
    }

    public boolean isFinished() {
        return finished;
    }



    // Getters and setters

    // "UpdateState" method
    public void setCanonState(Game newState) {
        this.canonState = newState;
    }

    public void setWinner(Player p) {
        this.winner = p;
        this.finished = true;
    }

    public void swapTurn() {
        currentTurn = (currentTurn == playerOne) ? playerTwo : playerOne;
    }

    public boolean containsPlayer(Player p) {
        return p == playerOne || p == playerTwo;
    }
}
