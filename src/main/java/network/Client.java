package network;



import core_logic.Game;
import core_logic.Player;
import core_logic.Move;
public class Client {
    // Fields
    private Game localGameState;
    private final GameServer server = GameServer.getInstance();
    private Integer currentSessionID;
    // Changing this from String to Int so that I can do more operations with the session ID
    // Instead of converting str to int every time which increases dependencies on external libraries

    // -- private network fields ---
    private Player localPlayer; // The player this client represents


    // Constructor
    public Client(Player player) {
        this.localPlayer = player;
        this.localGameState = null;
        this.currentSessionID = null;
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
    // -------------------------------
    // Connection management
    // -------------------------------
    public boolean connectToServer() {
        return server.registerClient(this);
    }
    public void disconnectFromServer() {
        server.unregisterClient(this);

    }

    // -------------------------------
    // Session management
    // -------------------------------

    public void joinSession(int sessionID, Game intitalState) {
        this.currentSessionID = sessionID;
        this.localGameState = intitalState;
    }

    public boolean updateLocalGameState() {
        return true;
    }
    public boolean sendLocalGameState() {
        return true;
    }
    // Retrieves the true game state from the server
    public boolean retrieveGameState(Game updatedState) {
        return true;
    }
}
