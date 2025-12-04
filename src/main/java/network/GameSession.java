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

    // Getters and setters
    public Player getPlayerOne() {
        return playerOne;
    }
    public Player getPlayerTwo() {
        return playerTwo;
    }

    public Game getCanonState() {
        return canonState;
    }
    // "UpdateState" method
    public void setCanonState(Game canonState) {
        this.canonState = canonState;
    }

    public Player getWinner() {
        return winner;
    }
    public void setWinner(Player winner) {
        this.winner = winner;
    }

    public int getSessionId() {
        return sessionId;
    }

    public Player getCurrentTurn() {
        return currentTurn;
    }
    public void setCurrentTurn(Player currentTurn) {
        this.currentTurn = currentTurn;
    }
}
