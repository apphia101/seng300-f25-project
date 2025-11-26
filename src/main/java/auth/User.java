package auth;

// Superclass of Player

public class User {
    // Fields
    private String username;
    private String password;

    // Constructor
    public User (String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Methods
    public String getUsername() {
        return username;
    }
    public String getPassword() {
        return password;
    }

    public void setUsername(String newUsername) {
        username = newUsername;
    }
    public void setPassword(String newPassword) {
        password = newPassword;
    }
}
