package network;

import core_logic.Game;
import core_logic.Player;

public class Client {
    // Fields
    private Game localGameState;
    private final GameServer server = GameServer.getInstance();

    // Constructor
    public Client() {
        localGameState = null;
    }

    // Getters and setters
    public Game getLocalGameState() {
        return localGameState;
    }
    public void setLocalGameState(Game localGameState) {
        this.localGameState = localGameState;
    }

    // Methods
    public boolean connectToServer() {
        return true;
    }
    public void disconnectFromServer() {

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
