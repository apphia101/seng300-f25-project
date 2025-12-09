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

//    public static Player getPlayer() {
//        //we return a new Player object for demonstration purposes.
//        return new Player(0, username, "");
//    }

    public static void setClient(network.Client c) { client = c; }
    public static network.Client getClient() { return client; }

    public static void setSessionId(Integer id) { sessionId = id; }
    public static Integer getSessionId() { return sessionId; }

    public static void setCurrentGame(Game g) { currentGame = g; }
    public static Game getCurrentGame() { return currentGame; }
    public static Player getPlayer() {
        if (client != null) {
            return client.getLocalPlayer();
        }
        return null;
    }
}
