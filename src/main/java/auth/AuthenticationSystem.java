package auth;
import network.Database;
import core_logic.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public final class AuthenticationSystem {
    // Private, unique instance
    private static final AuthenticationSystem instance = new AuthenticationSystem();

    // Private constructor
    private AuthenticationSystem() {}

    // Return the unique instance
    public static synchronized AuthenticationSystem getInstance() { return instance; }

    // Methods
    public boolean authenticate(String username, String password) {
        Database database = Database.getInstance();
        HashMap <String, Player> players = database.getAllPlayers();
        for (Map.Entry<String, Player> player : players.entrySet()) {
            if (player.getKey().equals(username)) {
                if (player.getValue().getPassword().equals(password)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean checkExistingUsername(ArrayList<User> users, String username) {
       for (User user : users) {
           if (user.getUsername().equals(username)) {
               return true;
           }
       }
       return false;
    }
}
