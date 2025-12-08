package Controllers;

import core_logic.*;
import games.tictactoe.TicTacToe;
import games.tictactoe.TicTacToePiece;
import games.tictactoe.TicTacToeSymbol;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import network.Client;
import network.GameSession;
import network.GameServer;
import java.util.ArrayList;
import core_logic.*;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import network.Client;
import network.GameSession;
import network.GameServer;

public class TicTacToeController {

    @FXML private GridPane ticTacToeGrid;
    // NEW: queue + chat UI
    @FXML private Button queueButton;
    @FXML private Label searchLabel;

    @FXML private VBox chatPanel;
    @FXML private VBox chatMessagesBox;
    @FXML private TextField chatInputField;
    @FXML private Label userLabel;
    @FXML private Label opponentLabel;

    private Timeline dotAnimation;

    private Client client;
    private Image xImg;
    private Image oImg;


    public void setClient(Client c) {
        this.client = c;
        refreshUI();
    }

    @FXML
    public void initialize() {
        xImg = load("/TicTacToePieces/x-icon.png");
        oImg = load("/TicTacToePieces/o-icon.png");
    }

    @FXML
    private void handleSquareClick(ActionEvent e) {
        if (client == null) {
            System.out.println("client is null");
            return;
        }

        GameSession session = GameServer.getInstance()
                .findSessionById(client.getCurrentSessionId());
        if (session == null) return;
        if (session.isFinished()) return;


        Player me = client.getLocalPlayer();
        if (!session.getCurrentTurn().equals(me)) return;

        Button b = (Button) e.getSource();
        Integer rr = GridPane.getRowIndex(b);
        Integer cc = GridPane.getColumnIndex(b);
        if (rr == null || cc == null) return;

        BoardCell cell = client.getLocalGameState().getBoard().getCell(new Position(rr, cc));
        if (!cell.isEmpty()) return;

        // Determine symbol for current player
        TicTacToeSymbol symbol = (me == session.getPlayerOne()) ? TicTacToeSymbol.X : TicTacToeSymbol.O;

        // Create TicTacToePiece
        TicTacToePiece ttcPiece = new TicTacToePiece(symbol);

        // Construct move
        Move move = new Move(null, new Position(rr, cc), ttcPiece);

        // Apply move through session
        boolean success = session.applyMove(me, move);
        if (!success) return; // invalid move

        // Update client’s local game state
        client.updateLocalGameState();

        // Refresh the UI
        refreshUI();

        // Optional: simulate opponent
        simulateOpponent();
    }


    private void simulateOpponent() {
        GameSession session = GameServer.getInstance()
                .findSessionById(client.getCurrentSessionId());
        if (session == null || session.isFinished()) return;

        Player opponent = session.getPlayerOne().equals(client.getLocalPlayer()) ?
                session.getPlayerTwo() : session.getPlayerOne();

        BoardCell[][] grid = client.getLocalGameState().getBoard().getBoard();

        outer:
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                if (grid[r][c].isEmpty()) {
                    TicTacToeSymbol symbol = (opponent == session.getPlayerOne()) ?
                            TicTacToeSymbol.X : TicTacToeSymbol.O;
                    TicTacToePiece ttp = new TicTacToePiece(symbol);
                    Move move = new Move(null, new Position(r, c), ttp);
                    boolean success = session.applyMove(opponent, move);
                    if (success) break outer;
                }
            }
        }

        client.updateLocalGameState();
        refreshUI();
    }


    private void refreshUI() {
        if (client == null) return;

        Game g = client.getLocalGameState();
        if (g == null) return;

        BoardCell[][] grid = g.getBoard().getBoard();
        GameSession session = GameServer.getInstance().findSessionById(client.getCurrentSessionId());
        if (session == null) return;

        // Update buttons
        for (var node : ticTacToeGrid.getChildren()) {
            if (!(node instanceof Button b)) continue;
            Integer rr = GridPane.getRowIndex(b);
            Integer cc = GridPane.getColumnIndex(b);
            if (rr == null || cc == null) continue;

            BoardCell cell = grid[rr][cc];
            Image img = null;

            if (!cell.isEmpty() && cell.getPiece() instanceof TicTacToePiece ttp) {
                img = (ttp.getSymbol() == TicTacToeSymbol.X) ? xImg : oImg;
            }

            b.setGraphic(img == null ? null : new ImageView(img) {{
                setFitWidth(40);
                setFitHeight(40);
                setPreserveRatio(true);
            }});
        }

        // Handle end-of-game
        if (session.isFinished()) {
            ticTacToeGrid.setDisable(true);

            String winnerName = session.getWinner() != null ?
                    session.getWinner().getUsername() : "No one (Draw)";
            System.out.println("Game Over! Winner: " + winnerName);

            // Optional: show a label or dialog
            searchLabel.setText("Winner: " + winnerName);
            searchLabel.setVisible(true);
            searchLabel.setManaged(true);
        }
    }

    private Image load(String path) {
        return new Image(getClass().getResourceAsStream(path));
    }

    @FXML
    private void handleSendChat(javafx.event.ActionEvent e) {
        // chat disabled
    }
    @FXML
    private void handleQueue(javafx.event.ActionEvent event) {
        if (queueButton != null) {
            queueButton.setVisible(false);
            queueButton.setManaged(false);
        }

        if (searchLabel != null) {
            searchLabel.setText("Searching for game");
            searchLabel.setVisible(true);
            searchLabel.setManaged(true);
        }

        ticTacToeGrid.setDisable(true);

        // Dot animation
        dotAnimation = new Timeline(
                new KeyFrame(Duration.ZERO, ev -> searchLabel.setText("Searching for game")),
                new KeyFrame(Duration.millis(400), ev -> searchLabel.setText("Searching for game.")),
                new KeyFrame(Duration.millis(800), ev -> searchLabel.setText("Searching for game..")),
                new KeyFrame(Duration.millis(1200), ev -> searchLabel.setText("Searching for game..."))
        );
        dotAnimation.setCycleCount(Timeline.INDEFINITE);
        dotAnimation.play();

        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(ev -> {
            if (dotAnimation != null) dotAnimation.stop();
            if (searchLabel != null) {
                searchLabel.setVisible(false);
                searchLabel.setManaged(false);
            }
            if (chatPanel != null) {
                chatPanel.setVisible(true);
                chatPanel.setManaged(true);
            }

            // Setup session properly using GameServer
            Client client = UserSession.getClient();
            Player me = client.getLocalPlayer();
            Player opponent = new Player(2, "Bot", "");
            Game game = TicTacToe.createDefaultGame();

            // Use GameServer.createSession to properly register
            GameSession session = GameServer.getInstance().createSession(me, opponent, game);

            // Join session
            client.joinSession(session.getSessionId(), game);

            ticTacToeGrid.setDisable(false);
            System.out.println("Game found! You can play now.");
        });
        pause.play();
    }
}
