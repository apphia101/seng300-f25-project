package auth;

import java.util.ArrayList;

public final class AuthenticationSystem {
    // Private, unique instance
    private static final AuthenticationSystem instance = new AuthenticationSystem();

    // Private constructor
    private AuthenticationSystem() {}

    // Return the unique instance
    public static synchronized AuthenticationSystem getInstance() { return instance; }

    // Methods
    public boolean authenticate(String username, String password) {
        return true;
    }
    public boolean checkExistingUsername(ArrayList<User> users, String username) {
        return true;
    }
}
