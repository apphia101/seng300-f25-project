package network;

public interface Listeners {
    void onGameStateUpdated(int sessionId);
    void onClientConnected(Client client);
    void onClientDisconnected(Client client);
}
