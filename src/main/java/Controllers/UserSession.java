package Controllers;

import core_logic.Game;
import core_logic.Player;

public class UserSession {
    private static String username;
    private static network.Client client;
    private static Integer sessionId;
    private static Game currentGame;

    public static void setUsername(String name) { username = name; }
    public static String getUsername() { return username; }


    public static void setClient(network.Client c) { client = c; }
    public static network.Client getClient() { return client; }


    public static Player getPlayer() {
        if (client != null) {
            return client.getLocalPlayer();
        }
        return null;
    }
}
