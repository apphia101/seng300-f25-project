package Controllers;

import auth.AuthenticationSystem;
import auth.User;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.fxml.FXMLLoader;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import network.*;
import core_logic.*;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private void handleGuestLogin(ActionEvent event) throws Exception {

        Player guest = new Player(-1, "Guest", null);
        UserSession.setUsername("Guest");
        Client guestClient = new Client(guest);
        guestClient.connectToServer();

        UserSession.setClient(guestClient);

        Parent newRoot = FXMLLoader.load(
                getClass().getResource("/Controllers/Main-page.fxml")
        );

        Scene scene = ((Node) event.getSource()).getScene();
        scene.setRoot(newRoot);

//        // Set the session name
//        UserSession.setUsername("Guest");
//
//        // Switch to the main page
//        Parent newRoot = FXMLLoader.load(getClass().getResource("/Controllers/Main-page.fxml"));
//
//        Scene scene = ((Node) event.getSource()).getScene();
//        scene.setRoot(newRoot);
    }


    @FXML
    private void handleLogin(ActionEvent event) throws Exception {

        System.out.println("here");
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        UserSession.setUsername(username);

        // Authenticate via GameServer
        GameServer server = GameServer.getInstance();

        if (!server.authenticate(username, password)) {
            System.out.println("Invalid credentials.");
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Login Failed");
            alert.setHeaderText(null);
            alert.setContentText("Invalid username or password.");
            alert.showAndWait();
            return;
        }

        Database db = Database.getInstance();
        Player currentUser = null;
        for (Player p : db.getAllPlayers().values()) {
            if (username.equals(p.getUsername())) {
                currentUser = p;
                break;
            }
        }

        if (currentUser == null) {
            User registered = AuthenticationSystem.getInstance().registerUser(username, password);
            if (registered == null) {
                System.out.println("Registration/fetch failed.");
                return;
            }
            currentUser = (Player) registered;
            db.addPlayerData(currentUser);
        }

        Client currentClient = new Client(currentUser);
        currentClient.connectToServer();
        UserSession.setClient(currentClient);

        Parent newRoot = FXMLLoader.load(getClass().getResource("/Controllers/Main-page.fxml"));

        Scene scene = ((Node) event.getSource()).getScene();
        scene.setRoot(newRoot);
        ((Stage) scene.getWindow()).setMaximized(true);




        // Create Player & Client
//        Player currentUser = new Player(0, username, password); // fetch actual ID from DB
//        Client currentClient = new Client(currentUser);
//        currentClient.connectToServer();
//        UserSession.setClient(currentClient); // save globally for other controllers
//
//        // Switch scene
//        Parent newRoot = FXMLLoader.load(getClass().getResource("Main-page.fxml"));
//        Scene scene = ((Node) event.getSource()).getScene();
//        scene.setRoot(newRoot);
//        ((Stage) scene.getWindow()).setMaximized(true);
    }

    @FXML
    private void handleSignUp(ActionEvent event) throws Exception {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        // GameServer - check if username already exists
        GameServer server = GameServer.getInstance();

        if(AuthenticationSystem.getInstance().checkExistingUsername(username)) {
            System.out.println("Username: " + username + "already exists. Please choose another one.");
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Invalid Username");
            alert.setHeaderText(null);
            alert.setContentText("Username already exists. Please choose another one.");
            alert.showAndWait();
            return;
        }

        Database db = Database.getInstance();
        Player player = server.registerPlayer(username, password);
        Client client = new Client(player);
        if(server.registerClient(client)){
            if(db.addPlayerData(player)) {
                System.out.println("Successfully registered. Try logging in");

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Successfully registered.");
                alert.setHeaderText(null);
                alert.setContentText("You have successfully registered! Try logging in.");
                alert.showAndWait();
            }
        }else{
            System.out.println("Failed to register.");
        }
    }
    @FXML
    private void handleRegister(ActionEvent event) throws Exception {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("Username and password cannot be empty.");
            return;
        }

        // Check if username already exists in our player DB
        Database db = Database.getInstance();
        for (Player p : db.getAllPlayers().values()) {
            if (username.equals(p.getUsername())) {
                System.out.println("Username already taken.");
                return;
            }
        }

        // Register via AuthenticationSystem
        User registered = AuthenticationSystem.getInstance()
                .registerUser(username, password);
        if (registered == null) {
            System.out.println("Registration failed.");
            return;
        }

        // Convert to Player and store in DB
        Player newPlayer = (Player) registered;
        db.addPlayerData(newPlayer);

        // Save username globally
        UserSession.setUsername(username);

        // Create client for this player and connect
        Client currentClient = new Client(newPlayer);
        currentClient.connectToServer();
        UserSession.setClient(currentClient);

        // Switch to main page
        Parent newRoot = FXMLLoader.load(
                getClass().getResource("/Controllers/Main-page.fxml")
        );
        Scene scene = ((Node) event.getSource()).getScene();
        scene.setRoot(newRoot);
        ((Stage) scene.getWindow()).setMaximized(true);

        System.out.println("Registered and logged in as: " + username);
    }
}



