package Controllers;

import core_logic.Player;

public class UserSession {
    private static String username = "Guest";

    public static void setUsername(String name) {
        username = name;
    }

    public static String getUsername() {
        return username;
    }

    public static Player getPlayer() {
        //we return a new Player object for demonstration purposes.
        return new Player(0, username, "");
    }
}
