// Client
// Edited by @zeel (Is it really necessary to add this?, like fr)
// -------------

package network;



import core_logic.Game;
import core_logic.Player;
public class Client {
    // Fields
    private Game localGameState;
    private final GameServer server = GameServer.getInstance();
    private Integer currentSessionId;
    // Changing this from String to Int so that I can do more operations with the session ID
    // Instead of converting str to int every time which increases dependencies on external libraries

    // -- private network fields ---
    private Player localPlayer; // The player this client represents


    // Constructor
    public Client(Player player) {
        this.localPlayer = player;
        this.localGameState = null;
        this.currentSessionId = null;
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
        }
    }
}

