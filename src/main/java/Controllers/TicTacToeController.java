package Controllers;

import core_logic.*;
import games.tictactoe.TicTacToe;
import games.tictactoe.TicTacToePiece;
import games.tictactoe.TicTacToeSymbol;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;
import network.Client;
import network.ClientState;
import network.GameSession;
import network.GameServer;

import java.io.IOException;

public class TicTacToeController {

    @FXML private GridPane ticTacToeGrid;

    // Queue & Chat UI
    @FXML private Button queueButton;
    @FXML private Label searchLabel;
    @FXML private VBox chatPanel;
    @FXML private VBox chatMessagesBox;
    @FXML private TextField chatInputField;
    @FXML private Label userLabel;
    @FXML private Label opponentLabel;

    // These are from your original code (left unused if not in FXML, but kept to avoid breaking)
    @FXML private ImageView resultImageView;
    @FXML private Label resultLabel;

    private Timeline dotAnimation;
    private Client client;

    // Images
    private Image xImg;
    private Image oImg;
    private Image winnerImg;
    private Image loserImg;

    private boolean resultShown = false;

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
        if (session == null || session.isFinished()) return;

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

        if (session.isFinished()) return;

        // Simulate opponent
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
                        Platform.runLater(this::refreshUI);
                        break outer;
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

        // --- UPDATED END GAME LOGIC ---
        if (session.isFinished()) {
            ticTacToeGrid.setDisable(true);

            // Only show the popup if we haven't shown it yet for this specific game
            if (!resultShown) {
                resultShown = true;
                Platform.runLater(() -> showWinPage(session));
            }
        }
    }

    private Image load(String path) {
        var stream = getClass().getResourceAsStream(path);
        if (stream == null) {
            System.err.println("Image not found: " + path);
            return null;
        }
        return new Image(stream);
    }

    @FXML
    private void handleSendChat(javafx.event.ActionEvent e) {
        if (chatInputField == null || chatMessagesBox == null) return;

        String msg = chatInputField.getText();
        if (msg == null || msg.trim().isEmpty()) return;

        Label line = new Label("You: " + msg.trim());
        line.setWrapText(true);
        chatMessagesBox.getChildren().add(line);

        chatInputField.clear();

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

        // NEW: Clean the board visually when queueing
        for (var node : ticTacToeGrid.getChildren()) {
            if (node instanceof Button b) b.setGraphic(null);
        }

        ticTacToeGrid.setDisable(true);

        // NEW: Reset result flag so the next game triggers the popup again
        resultShown = false;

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
            refreshUI(); // Ensure UI syncs
            System.out.println("Game found! You can play now.");
        });
        pause.play();
    }

    // ---------------------------------------------------------
    // WIN PAGE & NAVIGATION METHODS
    // ---------------------------------------------------------

    private void showWinPage(GameSession session) {
        Stage winStage = new Stage();
        winStage.initModality(Modality.APPLICATION_MODAL);
        winStage.setTitle("Game Results");

        // Prevent closing via 'X' (force user to use Menu button)
        winStage.setOnCloseRequest(e -> {
            e.consume();
            winStage.close();
            goToMainMenu();
        });

        if (ticTacToeGrid.getScene() != null) {
            winStage.initOwner(ticTacToeGrid.getScene().getWindow());
        }

        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #2b2b2b; -fx-nborder-color: #444; -fx-border-width: 2;");

        // 1. Determine Winner & Image
        Player winner = session.getWinner();
        Player me = client.getLocalPlayer();

        String titleText;
        String colorStyle;
        Image resultImage = null;

        if (winner == null) {
            titleText = "It's a Draw!";
            colorStyle = "-fx-text-fill: #e1e1e1;";
        } else if (winner.equals(me)) {
            titleText = "You Won!";
            colorStyle = "-fx-text-fill: #4db8ff;";
            resultImage = winnerImg;
        } else {
            titleText = "You Lost!";
            colorStyle = "-fx-text-fill: #ff6666;";
            resultImage = loserImg;
        }

        // 2. Add Image
        if (resultImage != null) {
            ImageView resultIcon = new ImageView(resultImage);
            resultIcon.setFitWidth(120);
            resultIcon.setFitHeight(120);
            resultIcon.setPreserveRatio(true);
            root.getChildren().add(resultIcon);
        }

        // 3. Labels
        Label titleLabel = new Label(titleText);
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 36));
        titleLabel.setStyle(colorStyle);

        Label subLabel = new Label("Tic-Tac-Toe");
        subLabel.setStyle("-fx-text-fill: #aaaaaa; -fx-font-size: 14px;");

        // 4. Menu Button (No View Board button as requested)
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button menuBtn = new Button("Return to Menu");
        menuBtn.setStyle("-fx-background-color: #555; -fx-text-fill: white; -fx-cursor: hand; -fx-font-size: 14px;");
        menuBtn.setPadding(new Insets(10, 40, 10, 40));
        menuBtn.setOnAction(e -> {
            winStage.close();
            goToMainMenu();
        });

        buttonBox.getChildren().add(menuBtn);

        root.getChildren().addAll(titleLabel, subLabel, new Separator(), buttonBox);

        int height = (resultImage != null) ? 400 : 250;
        Scene scene = new Scene(root, 400, height);
        winStage.setScene(scene);
        winStage.show();
    }

    private void goToMainMenu() {
        try {
            if (client != null) {
                client.setCurrentSessionId(null);
                client.setLocalGameState(null);
                client.setState(ClientState.NOT_AUTH);
            }
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Controllers/Main-page.fxml"));
            Parent root = loader.load();

            if (ticTacToeGrid.getScene() != null) {
                Stage primaryStage = (Stage) ticTacToeGrid.getScene().getWindow();

                // Set to Maximize
                Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
                Scene scene = new Scene(root, screenBounds.getWidth(), screenBounds.getHeight());

                primaryStage.setScene(scene);
                primaryStage.setMaximized(true);
                primaryStage.show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Could not load Main-page.fxml");
        }
    }
}