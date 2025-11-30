package Controllers;

public class UserSession {
    private static String username = "pp";

    public static void setUsername(String name) {
        username = name;
    }

    public static String getUsername() {
        return username;
    }
}
