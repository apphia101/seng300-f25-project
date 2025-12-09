// Game Session
// Last edited by @ZEEL on 5:30 AM, 4th Dec :(
// Pizzas?


// Each session contains
// Canon State (true board/game state)
// Player (p1, p2)
// current turn
// finished/winner
// apply move
// Every client connected to this match would be reading from same shared object

package network;
import core_logic.Game;
import core_logic.Player;
import core_logic.Move;


import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class GameSession {

    // Core players
    private final Player playerOne;
    private final Player playerTwo;

    // Random session identifier
    private final int sessionId;

    // Canonical shared state
    public Game canonState;

    // Current turn and lifecycle flags
    private Player currentTurn;
    private Player winner;
    private boolean finished;

    // Server observers
    private final List<SessionListener> listeners = new ArrayList<>();


    // ---------------
    // Constructor
    // ----------------
    public GameSession(Player p1, Player p2, Game startingState) {
        this.playerOne = p1;
        this.playerTwo = p2;
        this.sessionId = ThreadLocalRandom.current().nextInt(1_000_000, 9_999_999);
        this.canonState = startingState;
        this.currentTurn = p1;
        this.winner = null;
        this.finished = false;
    }



    // Listener support (for tests)
    public void addListener(SessionListener l) {
        listeners.add(l);
    }

    // ------------------------------
    // Basic queries
    // -------------------------------------------------
    public int getSessionId()       { return sessionId; }
    public Player getPlayerOne()    { return playerOne; }
    public Player getPlayerTwo()    { return playerTwo; }
    public Game getCanonState()     { return canonState; }
    public Player getCurrentTurn()  { return currentTurn; }
    public Player getWinner()       { return winner; }
    public boolean isFinished()     { return finished; }
    private void swapTurn() {
        currentTurn = (currentTurn == playerOne) ? playerTwo : playerOne;
    }


    public boolean containsPlayer(Player p) {
        return p == playerOne || p == playerTwo;
    }

    //-  ----------
    // STATE for the Game
    //---------
    public synchronized boolean applyMove(Player actor, Move move) {
        if (finished) return false;                  // session already finished
        if (actor != currentTurn) return false;     // not this player's turn
        if (!canonState.isValidMove(move)) return false; // invalid move

        boolean success = canonState.updateBoard(move); // apply move
        if (!success) return false;

        // check if game is over
        Player winnerCheck = canonState.checkWinner();
        if (winnerCheck != null) {
            this.winner = winnerCheck;
            this.finished = true;
        } else if (canonState.getBoard().isFull()) {
            this.winner= null;
            this.finished = true;
        } else {
            swapTurn(); // next player's turn
        }

        // notify clients
        broadcastState();

        if (finished) broadcastEnd();

        return true;
    }
    public void setWinner(Player winner) {
        this.winner = winner;
    }
    public void setFinished(boolean finished) {
        this.finished = finished;
    }


    // Ideally for testing, but can be expanded later for a real "Server" lol
    private void broadcastState() {
        System.out.println("Session " + sessionId + " - Turn: " + currentTurn.getPlayerId());
    }

    private void broadcastEnd() {
        if (winner != null) {
            System.out.println("Session " + sessionId + " finished. Winner: " + winner.getPlayerId());
        } else {
            System.out.println("Session " + sessionId + " finished. Result: DRAW");
        }

        //System.out.println("Session " + sessionId + " finished. Winner: " + winner.getPlayerId());
    }



    // ~~~~~~~~~~~~
    // Listener interfaces for testing
    // ~~~~~~~~~~~~
    public interface SessionListener {

        void onStateUpdated(GameSession session,
                            Game updatedState,
                            Player currentTurn,
                            boolean finished);

        void onSessionFinished(GameSession session,
                               Player winner);
    }

    public Player getLoser() {
        // No loser if game is not finished or winner is not set (e.g., draw)
        if (!finished || winner == null) {
            return null;
        }

        // Return the player who is NOT the winner
        return (winner == playerOne) ? playerTwo : playerOne;
    }
}

