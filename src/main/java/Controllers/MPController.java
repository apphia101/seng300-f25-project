package Controllers;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
import network.Client;

import java.io.IOException;
import java.io.InputStream;
import java.util.Random;

public class MPController {

    @FXML
    private Button leaderboardButton;

    @FXML
    private MenuButton gamesMenuButton;

    @FXML
    private MenuItem chessMenuItem;

    @FXML
    private MenuItem ticTacToeMenuItem;

    @FXML
    private MenuItem goMenuItem;

    @FXML
    private Pane animationPane;

    private final Random rnd = new Random();
    private Timeline spawnTimeline;
    private final String[] iconPaths = new String[]{
            "/ChessPieces/black-bishop.png",
            "/ChessPieces/black-king.png",
            "/ChessPieces/black-knight.png",
            "/ChessPieces/black-pawn.png",
            "/ChessPieces/black-queen.png",
            "/ChessPieces/black-rook.png",
            "/ChessPieces/white-bishop.png",
            "/ChessPieces/white-king.png",
            "/ChessPieces/white-knight.png",
            "/ChessPieces/white-pawn.png",
            "/ChessPieces/white-queen.png",
            "/ChessPieces/white-rook.png",
            "/TicTacToePieces/x-icon.png",
            "/TicTacToePieces/o-icon.png",
            "/GoPieces/black-piece.jpg",
            "/GoPieces/white-piece.jpg"
    };


    // ==========================
    //  EVENT HANDLERS
    // ==========================
    @FXML
    private void handleHome(ActionEvent event) throws Exception {
        switchPage(event, "Main-page.fxml");
    }

    @FXML
    private void handleLeaderboard(ActionEvent event) throws Exception {
        switchPage(event, "Leaderboard.fxml");
        System.out.println("Leaderboard clicked!");

    }

    @FXML
    private void handleChess(ActionEvent event) throws Exception {
        // Change this filename if your chess page is named differently
        switchPage(event, "Chess.fxml");
    }

    @FXML
    private void handleTicTacToe(ActionEvent event) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("TicTacToe.fxml"));
        Parent newRoot = loader.load();

        // Get controller
        TicTacToeController controller = loader.getController();
        controller.setClient(UserSession.getClient()); // inject your client here

        // Set scene root
        Scene scene = resolveSceneFromEvent(event);
        scene.setRoot(newRoot);
    }

    @FXML
    private void handleGo(ActionEvent event) throws Exception {
        switchPage(event, "Go.fxml");
        // switchPage(event, "go.fxml");
    }

    @FXML
    private Label usernameLabel;

    @FXML
    private Button quitGame;

    @FXML
    public void initialize() {
        if (usernameLabel != null) {
            usernameLabel.setText(UserSession.getUsername());
        } else {
            usernameLabel = new Label("Guest");
        }

        if (quitGame != null) {
            quitGame.setVisible(false);
            quitGame.setManaged(false);
        }
    }

    // ==========================
    //  PAGE SWITCHING
    // ==========================

    private void switchPage(ActionEvent event, String fxmlFile) throws Exception {
        Parent newRoot = FXMLLoader.load(getClass().getResource(fxmlFile));

        Scene scene = resolveSceneFromEvent(event);
        scene.setRoot(newRoot);  // replaces only the root, same window
    }

    @FXML
    private void handleProfileClick(javafx.scene.input.MouseEvent event) throws Exception {
        Parent profileRoot = FXMLLoader.load(getClass().getResource("Profile.fxml"));

        // Get the current scene
        Scene scene = ((Node) event.getSource()).getScene();

        // Replace root (same window)
        scene.setRoot(profileRoot);

        System.out.println("Profile page opened!");
    }


    /**
     * Resolves the Scene from either a Node (e.g. Button) or a MenuItem.
     */
    private Scene resolveSceneFromEvent(ActionEvent event) {
        Object source = event.getSource();

        if (source instanceof Node node) {
            // Buttons, etc.
            return node.getScene();
        }

        if (source instanceof MenuItem item) {
            // MenuItems live in a popup; we get the owner window, then its scene
            Window window = item.getParentPopup().getOwnerWindow();
            if (window instanceof Stage stage) {
                return stage.getScene();
            }
        }


        throw new IllegalStateException("Unsupported event source: " + source);
    }
    @FXML
    private void handleLogout(ActionEvent event) throws IOException {
        Client client = UserSession.getClient();
        if (client != null) client.disconnectFromServer();
        Parent profileRoot = FXMLLoader.load(getClass().getResource("login-view.fxml"));

        // Get the current scene
        Scene scene = ((Node) event.getSource()).getScene();

        // Replace root (same window)
        scene.setRoot(profileRoot);

        // Return to login page
//        switchPage(event, "/Controllers/Login.fxml");
    }

}