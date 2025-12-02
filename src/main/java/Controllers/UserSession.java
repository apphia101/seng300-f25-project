package Controllers;

public class UserSession {
    private static String username = "Guest";

    public static void setUsername(String name) {
        username = name;
    }

    public static String getUsername() {
        return username;
    }
}
