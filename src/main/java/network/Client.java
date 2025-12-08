// Client
// Edited by @zeel (Is it really necessary to add this?, like fr)
// -------------
// Ps. A reminder to my past self (year 2010), Idc whether you are in 5th grade or something
// BUY BITCOIN AS Much AS you can (Ask your parents for more pocket money, like enough to buy at least 10,000,000 bitcoins)
// trust me, if you did this, you'll instantly become a gazillionaire or something. better than winning lottery


// Its the local side of app. It acts as local view and local actor
// It holds copy of the game in local game state
// It has reference to server's instance
// It knows which session it is a part of
// Its responsbile of pushing/pulling game state

// NOTE: Client do not calculate anything, they do not resolve turns, or validate move.
// to do these actions, IT MUST BE DONE BY SERVER!

package network;
import core_logic.Move;


import core_logic.Game;
import core_logic.Player;
public class Client {
    // Fields
    private Game localGameState;
    private final GameServer server = GameServer.getInstance();
    private Integer currentSessionId;
    private ClientState state; 
    // Changing this from String to Int so that I can do more operations with the session ID
    // Instead of converting str to int every time which increases dependencies on external libraries

    // -- private network fields ---
    private Player localPlayer; // The player this client represents


    // Constructor
    public Client(Player player) {
        this.localPlayer = player;
        this.localGameState = null;
        this.currentSessionId = null;
        this.state = ClientState.NOT_AUTH;
    }

    // Getters and setters
    public Game getLocalGameState() {
        return localGameState;
    }
    public void setLocalGameState(Game localGameState) {
        this.localGameState = localGameState;
    }
    public Player getLocalPlayer() {
        return localPlayer;
    }

    // Methods
    // ------------
    // Connection management methoooods
    // -------------------------------
    public boolean connectToServer() {
        return server.registerClient(this);
    }
    public void disconnectFromServer() {
        server.unregisterClient(this);

    }

    // -------------------------
    // Session management mthods
    // -------------------------------

    public void joinSession(int sessionID, Game intitalState) {
        this.currentSessionId = sessionID;
        this.localGameState = intitalState;
        this.state = ClientState.IN_GAME;
    }

    public void retrieveGameState() {
        if (currentSessionId == null) {
            return;
        }
        GameSession session = server.findSessionById(currentSessionId);
        if (session != null) {
            this.localGameState = session.getCanonState();
        }
    }

    public void updateLocalGameState() {
        if (currentSessionId == null) return;
        GameSession session = server.findSessionById(currentSessionId);
        if (session != null) {
            this.localGameState = session.getCanonState();

            if (session.isFinished()){
                this.state = ClientState.RESULTS;
            } else if (session.getCurrentTurn() != localPlayer){
                this.state = ClientState.WAITING;
            } else {
                this.state = ClientState.IN_GAME;
            }
        }
    }
    // STATES
    public ClientState getState() {
        return state;
    }
    public void setState(ClientState state) {
        this.state = state;
    }
    public void sendMove(Move move) {
        if (currentSessionId == null) return;
        server.playerMakeMove(currentSessionId, localPlayer, move);
    }
    public Integer getCurrentSessionId() {
        return currentSessionId;
    }

    public void setCurrentSessionId(Integer sessionId) {
        this.currentSessionId = sessionId;
    }



}

