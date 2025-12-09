package Controllers;

import core_logic.*;
import games.tictactoe.TicTacToe;
import games.tictactoe.TicTacToePiece;
import games.tictactoe.TicTacToeSymbol;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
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

    @FXML private ImageView resultImageView;
    @FXML private Label resultLabel; // optional: text message

    private Timeline dotAnimation;

    private Client client;
    private Image xImg;
    private Image oImg;
    private Image winnerImg;
    private Image loserImg;




    public void setClient(Client c) {
        this.client = c;
        refreshUI();
    }

    @FXML
    public void initialize() {
        xImg = load("/TicTacToePieces/x-icon.png");
        oImg = load("/TicTacToePieces/o-icon.png");
        winnerImg = load("/winner.png");
        loserImg = load("/loser.png");
    }
    @FXML
    private void handleSquareClick(ActionEvent e) {
        if (client == null) return;

        GameSession session = GameServer.getInstance().findSessionById(client.getCurrentSessionId());
        if (session == null) return;

        TicTacToe ttc = (TicTacToe) client.getLocalGameState();
        if (ttc == null) return;

        Player me = client.getLocalPlayer();
        if (!session.getCurrentTurn().equals(me)) return;

        Button b = (Button) e.getSource();
        Integer rr = GridPane.getRowIndex(b);
        Integer cc = GridPane.getColumnIndex(b);
        if (rr == null || cc == null) return;

        BoardCell cell = ttc.getBoard().getCell(new Position(rr, cc));
        if (!cell.isEmpty()) return;

        TicTacToeSymbol symbol = (me == session.getPlayerOne()) ? TicTacToeSymbol.X : TicTacToeSymbol.O;
        TicTacToePiece ttcPiece = new TicTacToePiece(symbol);
        Move move = new Move(null, new Position(rr, cc), ttcPiece);

        boolean success = session.applyMove(me, move);
        if (!success) return;

        client.updateLocalGameState();
        Platform.runLater(this::refreshUI);

        // Immediately block further clicks if game finished after this move
        if (session.isFinished()) return;

        // Simulate opponent only if the game is not finished
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(ev -> {
            if (!session.isFinished()) {
                simulateOpponent();
            }
        });
        pause.play();
    }


    private void simulateOpponent() {
        GameSession session = GameServer.getInstance().findSessionById(client.getCurrentSessionId());
        if (session == null || session.isFinished()) return;

        Player opponent = session.getPlayerOne().equals(client.getLocalPlayer()) ?
                session.getPlayerTwo() : session.getPlayerOne();

        TicTacToe ttc = (TicTacToe) client.getLocalGameState();
        BoardCell[][] grid = ttc.getBoard().getBoard();

        outer:
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                if (grid[r][c].isEmpty()) {
                    TicTacToeSymbol symbol = (opponent == session.getPlayerOne()) ?
                            TicTacToeSymbol.X : TicTacToeSymbol.O;
                    TicTacToePiece ttp = new TicTacToePiece(symbol);
                    Move move = new Move(null, new Position(r, c), ttp);

                    boolean success = session.applyMove(opponent, move);

                    if (success) {
                        client.updateLocalGameState();

                        Platform.runLater(this::refreshUI);                        break outer;
                    }
                }
            }
        }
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

            Player winner = session.getWinner();
            Player me = client.getLocalPlayer();

            if (winner != null) {
                if (winner.equals(me)) {
                    resultImageView.setImage(winnerImg);
                    resultLabel.setText("You Won!");
                } else {
                    resultImageView.setImage(loserImg);
                    resultLabel.setText("You Lost!");
                }
            } else {
                resultLabel.setText("Draw!");
            }

            resultImageView.setVisible(true);
            resultImageView.setManaged(true);
            resultLabel.setVisible(true);
            resultLabel.setManaged(true);

            // Return to home after delay
            PauseTransition delay = new PauseTransition(Duration.seconds(3));
            delay.setOnFinished(ev -> returnToHome());
            delay.play();
        }
    }

    private void returnToHome() {
        // Hide result images
        resultImageView.setVisible(false);
        resultImageView.setManaged(false);
        resultLabel.setVisible(false);
        resultLabel.setManaged(false);

        // Clear grid
        for (var node : ticTacToeGrid.getChildren()) {
            if (node instanceof Button b) b.setGraphic(null);
        }

        // Reset game UI
        ticTacToeGrid.setDisable(false);
        if (queueButton != null) {
            queueButton.setVisible(true);
            queueButton.setManaged(true);
        }
        searchLabel.setVisible(false);
        searchLabel.setManaged(false);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Main-page.fxml"));
            Parent mainRoot = loader.load();
            Scene scene = ticTacToeGrid.getScene();
            scene.setRoot(mainRoot);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Image load(String path) {
        var stream = getClass().getResourceAsStream(path);
        if (stream == null) {
            throw new RuntimeException("Image not found: " + path);
        }
        return new Image(stream);
    }

    /**
     * Checks the current GameSession state. If finished, it refreshes the UI
     * to show the winner and initiates the return to the main menu.
     * @return boolean True if the game is finished (click should be blocked), false otherwise.
     */
    private boolean checkWinState() {
        GameSession session = GameServer.getInstance().findSessionById(client.getCurrentSessionId());
        if (session == null) return false;

        // Check if the session state is finished
        if (session.isFinished()) {
            // Run the refresh logic on the main thread to show the winner/draw
            Platform.runLater(this::refreshUI);
            return true; // Game is over, block the click
        }

        return false; // Game is ongoing, allow the click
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
            Player me = this.client.getLocalPlayer();
            Player opponent = new Player(2, "Bot", "");

            // Create TicTacToe game with players assigned
            Game game = TicTacToe.createDefaultGame(me, opponent);

            // Use GameServer.createSession to properly register
            GameSession session = GameServer.getInstance().createSession(me, opponent, game);

            // Join session
            this.client.joinSession(session.getSessionId(), game);

            ticTacToeGrid.setDisable(false);
            System.out.println("Game found! You can play now.");
        });
        pause.play();
    }
    }

