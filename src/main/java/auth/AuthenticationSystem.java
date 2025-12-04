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


    public boolean checkExistingUsername(String username) {
       Database database = Database.getInstance();
       return database.getAllPlayers().containsKey(username); //check
    }

    // Register user
    public User registerUser(String username, String password) {
        Database database = Database.getInstance();
        //username and password cannot be null or empty
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {return null;}
        if (checkExistingUsername(username)) {return null;} //check if username already used

        // Randomly generate a playerid of 5 digits
        int playerId = (int)(Math.random() * 90000) + 10000;
        // Create a new player
        Player newPlayer = new Player(playerId, username, password);

        // Return player
        return newPlayer;
    }
}
