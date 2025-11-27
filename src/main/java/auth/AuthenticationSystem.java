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

    /**
     * Checks if username and password match any user in database
     * @param username String
     * @param password String
     * @return true if user does exist in database, false if not
     */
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

    /**
     * Checks if username exists in list of users
     * @param users ArrayList<User>
     * @param username String
     * @return true if username does exist in list, false if not
     */
    public boolean checkExistingUsername(ArrayList<User> users, String username) {
       for (User user : users) {
           if (user.getUsername().equals(username)) {
               return true;
           }
       }
       return false;
    }
}
