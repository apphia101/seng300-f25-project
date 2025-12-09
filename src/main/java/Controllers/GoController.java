package Controllers;

import core_logic.*;
import games.go.CapturedPiecesCounter;
import games.go.GoScore;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import games.go.Go;
import games.PieceColour;
import games.go.GoPiece;
import javafx.util.Pair;

import java.awt.*;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;

public class GoController {

    // Board is now a GridPane of buttons
    @FXML
    private GridPane goBoardGrid;

    private static int SIZE = 19;      // 13 / 17 / 19
    private boolean blackTurn = true;  // black starts
    private Image blackStoneImg;
    private Image whiteStoneImg;


    // Queue buttons
    @FXML private Button queue13Button;
    @FXML private Button queue17Button;
    @FXML private Button queue19Button;

    // Game controls
    @FXML private Button passButton;
    @FXML private Label statusLabel;
    @FXML private TextArea scoreTextArea;
    @FXML private TableView<Pair<String, Integer>> capturesTable;
    @FXML private TableColumn<Pair<String, Integer>, String> playerColumn;
    @FXML private TableColumn<Pair<String, Integer>, Integer> capturesColumn;

    private final ObservableList<Pair<String, Integer>> scoreData = FXCollections.observableArrayList();

    @FXML private Label searchLabel;

    @FXML private VBox chatPanel;
    @FXML private Label opponentLabel;
    @FXML private Label userLabel;
    @FXML private VBox chatMessagesBox;
    @FXML private TextField chatInputField;

    private Timeline dotAnimation;

    private Board modelBoard;
    private Go game;

    // ---------------- QUEUE HANDLERS ----------------

    /**
     * handle queue button clicks for 13x13 board
     */
    @FXML
    private void handleQueue13() {
        updateStatusLabel("Queue selected: 13×13");
        startQueueProcess(13);
    }

    /**
     * handle queue button clicks for 17x17 board
     */
    @FXML
    private void handleQueue17() {
        updateStatusLabel("Queue selected: 17×17");
        startQueueProcess(17);
    }

    /**
     * handle queue button clicks for 19x19 board
     */
    @FXML
    private void handleQueue19() {
        updateStatusLabel("Queue selected: 19×19");
        startQueueProcess(19);
    }

    /**
     * Common queue logic: set grid size, play searching animation,
     * then reveal chat/names and build the button grid.
     */
    private void startQueueProcess(int size) {
        System.out.println("Queue for " + size + "×" + size + " selected");
        SIZE = Math.max(2, size);

        // lock the board while searching
        if (goBoardGrid != null) {
            goBoardGrid.setDisable(true);
        }

        // hide the queue buttons
        if (queue13Button != null) { queue13Button.setVisible(false); queue13Button.setManaged(false); }
        if (queue17Button != null) { queue17Button.setVisible(false); queue17Button.setManaged(false); }
        if (queue19Button != null) { queue19Button.setVisible(false); queue19Button.setManaged(false); }

        // show searching label with dot-dot-dot animation
        if (searchLabel != null) {
            String baseText = "Looking for " + size + "×" + size + " game";
            searchLabel.setText(baseText);
            searchLabel.setVisible(true);
            searchLabel.setManaged(true);

            dotAnimation = new Timeline(
                    new KeyFrame(Duration.ZERO,        e -> searchLabel.setText(baseText)),
                    new KeyFrame(Duration.millis(400), e -> searchLabel.setText(baseText + ".")),
                    new KeyFrame(Duration.millis(800), e -> searchLabel.setText(baseText + "..")),
                    new KeyFrame(Duration.millis(1200),e -> searchLabel.setText(baseText + "..."))
            );
            dotAnimation.setCycleCount(Timeline.INDEFINITE);
            dotAnimation.play();
        }

        // Simulated matchmaking delay
        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(e -> {
            if (dotAnimation != null) {
                dotAnimation.stop();
            }
            if (searchLabel != null) {
                searchLabel.setVisible(false);
                searchLabel.setManaged(false);
            }

            // show the chat panel
            if (chatPanel != null) {
                chatPanel.setVisible(true);
                chatPanel.setManaged(true);
            }

            // set names (after queue)
            if (userLabel != null) {
                userLabel.setText(UserSession.getUsername());
            }
            if (opponentLabel != null) {
                opponentLabel.setText("Opponent");
            }

            // (optional) show any other chat UI by lookup if you need it
            showChatUI();

            // unlock board and build button grid
            if (goBoardGrid != null) {
                goBoardGrid.setDisable(false);
            }
            Platform.runLater(() -> {
                buildGoBoard();
                syncBoardToUI();
            });

            System.out.println("Queued! Chat opened.");
        });
        pause.play();

        // show/enable the quitGame button after the scene is ready (optional)
        Platform.runLater(() -> {
            if (goBoardGrid == null || goBoardGrid.getScene() == null) return;
            Node n = goBoardGrid.getScene().lookup("#quitGame");
            if (n instanceof Button quitBtn) {
                quitBtn.setVisible(true);
                quitBtn.setManaged(true);
                quitBtn.setDisable(false);
            }
        });
    }

    /**
     * Optional helper that uses scene lookups for extra chat UI if you have them.
     */
    private void showChatUI() {
        if (chatPanel == null || chatPanel.getScene() == null) return;

        var scene = chatPanel.getScene();

        Node chatPaneNode = scene.lookup("#chatPane");
        if (chatPaneNode != null) {
            chatPaneNode.setVisible(true);
            chatPaneNode.setManaged(true);
        }

        Node chatList = scene.lookup("#chatList");
        if (chatList != null) {
            chatList.setVisible(true);
            chatList.setManaged(true);
        }

        Node chatInput = scene.lookup("#chatInput");
        if (chatInput != null) {
            chatInput.setVisible(true);
            chatInput.setManaged(true);
            chatInput.setDisable(false);
        }

        Node sendBtn = scene.lookup("#sendButton");
        if (sendBtn instanceof Button sb) {
            sb.setVisible(true);
            sb.setManaged(true);
            sb.setDisable(false);
        }
    }

    // ---------------- CHAT ----------------

    /**
     * handle send chat button click
     * @param e the ActionEvent
     */
    @FXML
    private void handleSendChat(ActionEvent e) {
        if (chatInputField == null || chatMessagesBox == null) return;

        String msg = chatInputField.getText();
        if (msg == null || msg.trim().isEmpty()) return;

        Label line = new Label("You: " + msg.trim());
        line.setWrapText(true);
        chatMessagesBox.getChildren().add(line);

        chatInputField.clear();
    }

    // ---------------- BOARD (BUTTON GRID) ----------------

    /**
     * initialize method called by JavaFX after FXML loading
     */
    @FXML
    public void initialize() {
        // board starts locked (no interaction before queue)
        if (goBoardGrid != null) {
            goBoardGrid.setDisable(true);
        }

        // chat hidden initially
        if (chatPanel != null) {
            chatPanel.setVisible(false);
            chatPanel.setManaged(false);
        }

        // searching label hidden initially
        if (searchLabel != null) {
            searchLabel.setVisible(false);
            searchLabel.setManaged(false);
        }

        // names empty initially
        if (userLabel != null) userLabel.setText("");
        if (opponentLabel != null) opponentLabel.setText("");

        // load Go stone images
        blackStoneImg = new Image(getClass().getResourceAsStream("/GoPieces/b.png"));
        whiteStoneImg = new Image(getClass().getResourceAsStream("/GoPieces/w.png"));

        playerColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getKey())
        );

        capturesColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().getValue())
        );

        capturesTable.setItems(scoreData);

        scoreData.add(new Pair<>("Black", 0));
        scoreData.add(new Pair<>("White", 0));

        capturesTable.setFixedCellSize(25);
    }

    // ---------------- GO GAME LOGIC ----------------
    private Player localPlayer;
    private Player opponentPlayer;

    /**
     * initialize the model board and game logic
     * @param size the board size (e.g., 19 for 19x19)
     */
    private void initModelBoard(int size) {
        // create the board and Go model
        modelBoard = new Board(size, size);
        game = new Go();
        game.setBoard(modelBoard);

        //create dummy Player objects for the two sides
        localPlayer = new Player(1, UserSession.getUsername(), ""); // local user
        opponentPlayer = new Player(2, "Opponent", "");             // remote player

        blackTurn = true; //black starts
    }

    /**
     * build the Go board as a GridPane of buttons
     */
    private void buildGoBoard() {
        initModelBoard(SIZE);

        goBoardGrid.getChildren().clear();
        goBoardGrid.getColumnConstraints().clear();
        goBoardGrid.getRowConstraints().clear();

        //set columns and rows to evenly divide the grid
        for (int i = 0; i < SIZE; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / SIZE);
            cc.setHgrow(Priority.ALWAYS);
            goBoardGrid.getColumnConstraints().add(cc);

            RowConstraints rc = new RowConstraints();
            rc.setPercentHeight(100.0 / SIZE);
            rc.setVgrow(Priority.ALWAYS);
            goBoardGrid.getRowConstraints().add(rc);
        }

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {

                Button btn = new Button();
                btn.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                btn.setStyle("-fx-background-radius: 0; -fx-padding: 0;");

                //store coordinates on the button
                btn.setUserData(row + "," + col);

                //click event
                btn.setOnAction(e -> {
                    String[] parts = ((String) btn.getUserData()).split(",");
                    int r = Integer.parseInt(parts[0]);
                    int c = Integer.parseInt(parts[1]);
                    handleGridClick(new Position(r, c));
                });

                //ensure the button grows with the cell
                GridPane.setHgrow(btn, Priority.ALWAYS);
                GridPane.setVgrow(btn, Priority.ALWAYS);

                goBoardGrid.add(btn, col, row);
            }
        }
    }

    /**
     * handle clicks on the Go board grid
     * @param clickedPos the Position clicked
     */
    @FXML
    public void handleGridClick(Position clickedPos) {
        if (game == null || modelBoard == null) return;

        // Determine current player
        PieceColour currentColour = blackTurn ? PieceColour.BLACK : PieceColour.WHITE;
        GoPiece pieceToPlace = new GoPiece(currentColour);
        Move move = new Move(clickedPos, pieceToPlace);

        // Attempt to place the stone
        boolean valid = game.updateBoard(move);
        if (!valid) {
            updateStatusLabel("Invalid move!");
            return;
        }

        // 1. Update the Board UI
        syncBoardToUI();

        // 2. Update the TableView with new capture counts
        updateCapturesTable();

        // 3. Update the TextArea (Move History ONLY)
        String currentPlayer = blackTurn ? "Black" : "White";

        // Log only the move coordinates
        String logEntry = String.format("Placed %s at (%d, %d)\n",
                currentPlayer,
                clickedPos.getRow(),
                clickedPos.getColumn());

        scoreTextArea.appendText(logEntry);
        scoreTextArea.setScrollTop(Double.MAX_VALUE); // Auto-scroll to bottom

        // Update Status Label (Optional summary)
        updateStatusLabel(currentPlayer + " moved.");

        // Check if game ended
        GoScore score = game.getLastScore();
        if (score != null) {
            setBoardEnabled(false);
            scoreTextArea.appendText("\n" + formatScore(score));
            updateStatusLabel("Game over!");
            handleEndGame();
            return;
        }

        // Switch turn
        blackTurn = !blackTurn;
        updateStatusLabel((blackTurn ? "Black" : "White") + "'s turn");
    }

    /**
     * handle pass button click
     */
    @FXML
    public void handlePassAction() {
        if (game == null || modelBoard == null) return;

        Platform.runLater(() -> {
            Player currentPlayer = blackTurn ? localPlayer : opponentPlayer;

            game.passTurn(currentPlayer);

            GoScore score = game.getLastScore();

            if (score != null) {
                setBoardEnabled(false);
                scoreTextArea.setText(formatScore(score));
                updateStatusLabel("Game Over (Two Consecutive Passes)");
                handleEndGame();
            } else {

                //update UI
                String playerColor = blackTurn ? "Black" : "White";
                updateStatusLabel(playerColor + " passed");

                syncBoardToUI();

                //just flip the turn and let the game continue.
                blackTurn = !blackTurn;
            }
        });
    }

    /**
     * handle end game logic
     */
    private void handleEndGame() {
        if (game == null) return;

        //end game in model
        game.endGame();  //this marks dead stones and calculates territory

        //update board UI
        syncBoardToUI();

        //show final score in TextArea
        GoScore score = game.getLastScore();
        if (score != null) {
            String finalScore = "Game ended!\n" +
                    "Black = stones(" + score.getBlackStones() + ") + territory(" + score.getBlackTerritory() +
                    ") + captured(" + score.getBlackCaptured() + ")\n" +
                    "White = stones(" + score.getWhiteStones() + ") + territory(" + score.getWhiteTerritory() +
                    ") + captured(" + score.getWhiteCaptured() + ")\n" +
                    "Winner: " + score.getWinner();
            scoreTextArea.appendText(finalScore + "\n");
            updateStatusLabel("Game ended");
            Platform.runLater(() -> showWinPage(score)); //open the win page
        }

        //disable board
        setBoardEnabled(false);
    }

    /**
     * sync the model board state to the UI buttons
     */
    private void syncBoardToUI() {
        if (modelBoard == null || goBoardGrid == null) return;

        for (Node n : goBoardGrid.getChildren()) {
            if (!(n instanceof Button btn)) continue;
            String ud = (String) btn.getUserData();
            String[] parts = ud.split(",");
            int row = Integer.parseInt(parts[0]);
            int col = Integer.parseInt(parts[1]);

            Position p = new Position(row, col);
            try {
                Object cell = modelBoard.getCell(p); // adjust if API differs
                Object piece = cell.getClass().getMethod("getPiece").invoke(cell);
                if (piece != null) {
                    PieceColour colour = (PieceColour) piece.getClass().getMethod("getColour").invoke(piece);
                    Image stoneImage = (colour == PieceColour.BLACK) ? blackStoneImg : whiteStoneImg;
                    ImageView iv = new ImageView(stoneImage);
                    iv.setPreserveRatio(true);
                    iv.fitWidthProperty().bind(btn.widthProperty().multiply(0.8));
                    iv.fitHeightProperty().bind(btn.heightProperty().multiply(0.8));
                    btn.setGraphic(iv);
                } else {
                    btn.setGraphic(null);
                }
            } catch (Exception ignored) {
                //reflection or API mismatch - skip
            }
        }
    }

    /**
     * Builds and shows the Win Page Popup
     */
    private void showWinPage(GoScore score) {
        Stage winStage = new Stage();
        winStage.initModality(Modality.APPLICATION_MODAL);
        winStage.setTitle("Game Results");

        // Center on parent window
        if (goBoardGrid.getScene() != null) {
            winStage.initOwner(goBoardGrid.getScene().getWindow());
        }

        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #2b2b2b; -fx-border-color: #444; -fx-border-width: 2;");

        // --- 1. DETERMINE WINNER (FIXED LOGIC) ---
        String winnerText;
        String colorStyle;

        // Calculate totals manually to be safe
        int blackTotal = score.getBlackStones() + score.getBlackTerritory() + score.getBlackCaptured();
        int whiteTotal = score.getWhiteStones() + score.getWhiteTerritory() + score.getWhiteCaptured();

        // Check Enum directly first
        if (score.getWinner() == PieceColour.BLACK) {
            winnerText = "Black Wins!";
            colorStyle = "-fx-text-fill: #4db8ff;";
        } else if (score.getWinner() == PieceColour.WHITE) {
            winnerText = "White Wins!";
            colorStyle = "-fx-text-fill: #ff6666;";
        } else {
            // If enum is NONE or totals are equal
            if (blackTotal > whiteTotal) {
                winnerText = "Black Wins!";
                colorStyle = "-fx-text-fill: #4db8ff;";
            } else if (whiteTotal > blackTotal) {
                winnerText = "White Wins!";
                colorStyle = "-fx-text-fill: #ff6666;";
            } else {
                winnerText = "It's a Draw!";
                colorStyle = "-fx-text-fill: #e1e1e1;";
            }
        }

        Label titleLabel = new Label(winnerText);
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 32));
        titleLabel.setStyle(colorStyle);

        Label subLabel = new Label("Match Ended");
        subLabel.setStyle("-fx-text-fill: #aaaaaa; -fx-font-size: 14px;");

        // --- 2. DISPLAY STATS ---
        HBox scoreBox = new HBox(40);
        scoreBox.setAlignment(Pos.CENTER);

        VBox blackStats = createPlayerStats("BLACK", "#4db8ff",
                score.getBlackStones(), score.getBlackTerritory(), score.getBlackCaptured());

        VBox whiteStats = createPlayerStats("WHITE", "#ff6666",
                score.getWhiteStones(), score.getWhiteTerritory(), score.getWhiteCaptured());

        scoreBox.getChildren().addAll(blackStats, new Separator(javafx.geometry.Orientation.VERTICAL), whiteStats);

        // --- 3. BUTTONS ---
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button menuBtn = new Button("Return to Menu");
        menuBtn.setStyle("-fx-background-color: #666; -fx-text-fill: white; -fx-cursor: hand; -fx-font-size: 14px;");
        menuBtn.setPadding(new Insets(10, 20, 10, 20));
        menuBtn.setOnAction(e -> {
            winStage.close();
            goToMainMenu();
        });

        Button closeBtn = new Button("View Board");
        closeBtn.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-font-size: 14px;");
        closeBtn.setPadding(new Insets(10, 20, 10, 20));
        closeBtn.setOnAction(e -> winStage.close());

        buttonBox.getChildren().addAll(menuBtn, closeBtn);

        root.getChildren().addAll(titleLabel, subLabel, new Separator(), scoreBox, new Separator(), buttonBox);

        Scene scene = new Scene(root, 500, 450);
        winStage.setScene(scene);
        winStage.show();
    }

    // -- Helpers --

    /**
     * Helper to create stat columns
     */
    private VBox createPlayerStats(String name, String color, int stones, int territory, int captured) {
        VBox box = new VBox(8);
        box.setAlignment(Pos.TOP_CENTER);

        Label header = new Label(name);
        header.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-underline: true; -fx-font-size: 16px;");

        Label l1 = new Label("Stones: " + stones);
        l1.setStyle("-fx-text-fill: white;");
        Label l2 = new Label("Territory: " + territory);
        l2.setStyle("-fx-text-fill: white;");
        Label l3 = new Label("Captures: " + captured);
        l3.setStyle("-fx-text-fill: white;");

        int total = stones + territory + captured;
        Label lTotal = new Label("Total: " + total);
        lTotal.setFont(Font.font("System", FontWeight.BOLD, 18));
        lTotal.setStyle("-fx-text-fill: " + color + ";");

        box.getChildren().addAll(header, l1, l2, l3, lTotal);
        return box;
    }


    /**
     * Navigation Helper
     */
    private void goToMainMenu() {
        try {
            // Load the Main Menu
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Controllers/Main-page.fxml"));
            Parent root = loader.load();

            if (goBoardGrid.getScene() != null) {
                Stage primaryStage = (Stage) goBoardGrid.getScene().getWindow();

                // Get the size of the user's screen
                Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();

                // Create the scene matching the screen size
                Scene scene = new Scene(root, screenBounds.getWidth(), screenBounds.getHeight());

                primaryStage.setScene(scene);

                // Force the window to be maximized
                primaryStage.setMaximized(true);

                // OPTIONAL: If you want true "Full Screen" (hides taskbar), uncomment the line below:
                // primaryStage.setFullScreen(true);

                primaryStage.show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Could not load Main-page.fxml");
        }
    }

    /**
     * enable or disable the Go board UI
     * @param enabled true to enable, false to disable
     */
    public void setBoardEnabled(boolean enabled) {
        if (goBoardGrid == null) return;
        Platform.runLater(() -> goBoardGrid.setDisable(!enabled));
    }

    /**
     * helper to convert Position to string
     * @param pos the Position
     * @return string representation
     */
    private String positionToString(Position pos) {
        if (pos == null) return "(?,?)";
        try {
            Method getRow = null;
            Method getCol = null;
            try { getRow = pos.getClass().getMethod("getRow"); } catch (NoSuchMethodException ignored) { }
            try { getCol = pos.getClass().getMethod("getCol"); } catch (NoSuchMethodException ignored) { }

            if (getRow != null && getCol != null) {
                Object r = getRow.invoke(pos);
                Object c = getCol.invoke(pos);
                return "(" + r + "," + c + ")";
            }

            // fallback to try common alternative names
            try { getRow = pos.getClass().getMethod("row"); getCol = pos.getClass().getMethod("col"); } catch (NoSuchMethodException ignored) { }

            if (getRow != null && getCol != null) {
                Object r = getRow.invoke(pos);
                Object c = getCol.invoke(pos);
                return "(" + r + "," + c + ")";
            }
        } catch (Exception ignored) { }
        return pos.toString();
    }

    /**
     * helper to update the status label text
     * @param text the new text
     */
    private void updateStatusLabel(String text) {
        if (statusLabel == null) return;
        Platform.runLater(() -> statusLabel.setText(text));
    }

    /**
     * helper to format the GoScore for display
     * @param score the GoScore
     * @return formatted string
     */
    private String formatScore(games.go.GoScore score) {
        return "Black = stones(" + score.getBlackStones() + ") + territory(" + score.getBlackTerritory() +
                ") + captured(" + score.getBlackCaptured() + ")\n" +
                "White = stones(" + score.getWhiteStones() + ") + territory(" + score.getWhiteTerritory() +
                ") + captured(" + score.getWhiteCaptured() + ")\n" +
                "Winner: " + score.getWinner();
    }

    /**
     * helper to update the ObservableList backing the TableView.
     * since Pair is immutable, we replace the entry with a new Pair.
     */
    private void updateCapturesTable() {
        if (game == null) return;

        ArrayList<GoPiece> captured = game.getCapturedPieces();
        int[] counts = CapturedPiecesCounter.countCaptured(captured);
        // counts[0] = Black stones in graveyard (Captured by White)
        // counts[1] = White stones in graveyard (Captured by Black)

        // Row 0: Black Player (shows White stones captured)
        scoreData.set(0, new Pair<>("Black", counts[1]));

        // Row 1: White Player (shows Black stones captured)
        scoreData.set(1, new Pair<>("White", counts[0]));
    }
}




