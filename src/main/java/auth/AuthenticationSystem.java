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
        HashMap <Integer, Player> players = database.getAllPlayers();

        for (Map.Entry<Integer, Player> entry : players.entrySet()) {
            if (entry.getValue().getUsername().equals(username)) {
                if (entry.getValue().getPassword().equals(password)) {
                    return true;
                }
            }
        }
        return false;
    }


    public boolean checkExistingUsername(String username) {
        Database database = Database.getInstance();
        HashMap <Integer, Player> players = database.getAllPlayers();

        // Check all existing players for a matching username
        for (Map.Entry<Integer, Player> entry : players.entrySet()) {
            if (entry.getValue().getUsername().equals(username)) {
                return true; // username already exists
            }
        }

        return false; // username doesn't already exist
    }

    // Register user
    public User registerUser(String username, String password) {
        Database database = Database.getInstance();

        // Username and password cannot be null or empty
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {return null;}

        // Check if username already used
        if (checkExistingUsername(username)) {return null;}

        // Randomly generate a playerId of 5 digits
        int playerId = (int)(Math.random() * 90000) + 10000;

        // Return a pointer to the new player
        return new Player(playerId, username, password);
    }
}
