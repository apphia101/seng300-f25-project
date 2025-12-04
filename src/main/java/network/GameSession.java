package network;

// A specific match between two players

import core_logic.Game;
import core_logic.Player;

public class GameSession {
    // Fields
    private final Player playerOne;
    private final Player playerTwo;
    private final int sessionId;
    private Game canonState;
    private Player winner;
    private Player currentTurn;

    // Constructor
    public GameSession(Player p1, Player p2, Game startingState) {
        playerOne = p1;
        playerTwo = p2;
        sessionId = 0; //TODO: change to a random number, 0 is just a placeholder for now
        canonState = startingState;
        winner = null;
        currentTurn = p1;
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

    public Player getLoser() {
        return null;
    }
}
