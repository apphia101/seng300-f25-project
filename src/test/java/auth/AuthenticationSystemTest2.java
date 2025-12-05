package auth;


import core_logic.Player;
import network.Database;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AuthenticationSystemTest2 {
    AuthenticationSystem authSystem = AuthenticationSystem.getInstance();
    Database db = Database.getInstance();
    Player p1 = new Player(11111, "hanish", "pw123");
    Player p2 = new Player(22222, "tom", "pw123");

    @BeforeEach
    void setup() {
        db.getAllPlayers().clear();
    }

    // Correct username and password
    @Test
    void testAuthenticate_CorrectCredentials() {
        db.getAllPlayers().put(11111, p1);

        Assertions.assertTrue(authSystem.authenticate("hanish", "pw123"));
    }

    @Test
    void testAuthenticate_WrongPassword() {
        db.getAllPlayers().put(11111, p2);

        // Call authenticate() with the wrong password
        Assertions.assertFalse(authSystem.authenticate("tom", "wrong"));
    }

    @Test
    void testAuthenticate_UserDoesNotExist() {
        Assertions.assertFalse(authSystem.authenticate("nobody", "pw"));
    }

    // Either username or password is null
    @Test
    void testAuthenticate_NullUsername() {
        Assertions.assertFalse(authSystem.authenticate(null, "pw"));
    }

    @Test
    void testAuthenticate_NullPassword() {
        db.getAllPlayers().put(11111, p1);
        Assertions.assertFalse(authSystem.authenticate("hanish", null));
    }

    @Test
    void testAuthenticate_BothNull() {
        Assertions.assertFalse(authSystem.authenticate(null, null));
    }

    // Check if username exists
    @Test
    void testCheckExistingUsername_True() {
        db.getAllPlayers().put(22222, new Player(22222, "angeli", "pw"));
        Assertions.assertTrue(authSystem.checkExistingUsername("angeli"));
    }

    // Check if username exists that doesn't exist'
    @Test
    void testCheckExistingUsername_False() {
        Assertions.assertFalse(authSystem.checkExistingUsername("random"));
    }

    // Check if username is null
    @Test
    void testCheckExistingUsername_Null() {
        Assertions.assertFalse(authSystem.checkExistingUsername(null));
    }

    // Register user
    @Test
    void testRegisterUser_InvalidInputs() {
        Assertions.assertNull(authSystem.registerUser(null, "pw"));
        Assertions.assertNull(authSystem.registerUser("user", null));
        Assertions.assertNull(authSystem.registerUser("", "pw"));
        Assertions.assertNull(authSystem.registerUser("user", ""));
    }

    // Register user but username already exists
    @Test
    void testRegisterUser_UsernameAlreadyExists() {
        db.getAllPlayers().put(11111, p1);
        Assertions.assertNull(authSystem.registerUser("hanish", "newpw"));
    }

    // Register user successfully
    @Test
    void testRegisterUser_SuccessfulCreation() {
        User u = authSystem.registerUser("newuser", "mypw");
        Assertions.assertNotNull(u);

        Assertions.assertEquals("newuser", u.getUsername());
        Assertions.assertEquals("mypw", u.getPassword());
    }

    // Check if generated player id is within the correct range
    @Test
    void testRegisterUser_GeneratedPlayerIdIsFiveDigits() {
        User u = authSystem.registerUser("idtest", "pw123");
        Player p = (Player) u;

        Assertions.assertTrue(p.getPlayerId() >= 10000 && p.getPlayerId() <= 99999);
    }

}
