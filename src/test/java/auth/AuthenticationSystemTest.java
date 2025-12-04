package auth;

import core_logic.Player;
import network.Database;
import network.FakeDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationSystemTest {

    private AuthenticationSystem auth;
    private FakeDatabase fakeDb;

    @BeforeEach
    void setup() {
        auth = AuthenticationSystem.getInstance();

        fakeDb = new FakeDatabase();
        fakeDb.clear();

        // Replace the real database with the fake one
        Database.setInstance(fakeDb);
    }

    // Both username and password are correct
    @Test
    void testAuthenticate_CorrectCredentials() {
        Player p = new Player(11111, "hanish", "pw123");
        fakeDb.getAllPlayers().put("hanish", p);

        assertTrue(auth.authenticate("hanish", "pw123"));
    }

    // Wrong password
    @Test
    void testAuthenticate_WrongPassword() {
        Player p = new Player(11111, "tom", "pw123");
        fakeDb.getAllPlayers().put("tom", p);

        assertFalse(auth.authenticate("tom", "wrong"));
    }

    // User does not exist
    @Test
    void testAuthenticate_UserDoesNotExist() {
        assertFalse(auth.authenticate("nobody", "pw"));
    }

    // Either username or password is null
    @Test
    void testAuthenticate_NullUsername() {
        assertFalse(auth.authenticate(null, "pw"));
    }

    @Test
    void testAuthenticate_NullPassword() {
        fakeDb.getAllPlayers().put("hanish", new Player(11111, "hanish", "pw123"));
        assertFalse(auth.authenticate("hanish", null));
    }

    @Test
    void testAuthenticate_BothNull() {
        assertFalse(auth.authenticate(null, null));
    }

    // Check if username exists
    @Test
    void testCheckExistingUsername_True() {
        fakeDb.getAllPlayers().put("angel", new Player(22222, "angeli", "pw"));
        assertTrue(auth.checkExistingUsername("angel"));
    }

    // Check if username exists that doesn't exist'
    @Test
    void testCheckExistingUsername_False() {
        assertFalse(auth.checkExistingUsername("random"));
    }

    // Check if username is null
    @Test
    void testCheckExistingUsername_Null() {
        assertFalse(auth.checkExistingUsername(null));
    }

    // Register user
    @Test
    void testRegisterUser_InvalidInputs() {
        assertNull(auth.registerUser(null, "pw"));
        assertNull(auth.registerUser("user", null));
        assertNull(auth.registerUser("", "pw"));
        assertNull(auth.registerUser("user", ""));
    }

    // Register user but username already exists
    @Test
    void testRegisterUser_UsernameAlreadyExists() {
        fakeDb.getAllPlayers().put("tom", new Player(11111, "hanish", "pw"));
        assertNull(auth.registerUser("tom", "newpw"));
    }

    // Register user successfully
    @Test
    void testRegisterUser_SuccessfulCreation() {
        User u = auth.registerUser("newuser", "mypw");
        assertNotNull(u);

        assertEquals("newuser", u.getUsername());
        assertEquals("mypw", u.getPassword());
    }

    // Check if generated player id is within the correct range
    @Test
    void testRegisterUser_GeneratedPlayerIdIsFiveDigits() {
        User u = auth.registerUser("idtest", "pw123");
        Player p = (Player) u;

        assertTrue(p.getPlayerId() >= 10000 && p.getPlayerId() <= 99999);
    }
}
