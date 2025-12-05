package Controllers;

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
import javafx.scene.layout.*;
import javafx.util.Duration;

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

    @FXML private Label searchLabel;

    @FXML private VBox chatPanel;
    @FXML private Label opponentLabel;
    @FXML private Label userLabel;
    @FXML private VBox chatMessagesBox;
    @FXML private TextField chatInputField;

    private Timeline dotAnimation;

    // ---------------- QUEUE HANDLERS ----------------

    @FXML
    private void handleQueue13() {
        startQueueProcess(13);
    }

    @FXML
    private void handleQueue17() {
        startQueueProcess(17);
    }

    @FXML
    private void handleQueue19() {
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
            Platform.runLater(this::buildGoBoard);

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

        // If you want an initial board shown but disabled, you could:
        // buildGoBoard();
    }


    //
    private void buildGoBoard() {
        goBoardGrid.getChildren().clear();
        goBoardGrid.getColumnConstraints().clear();
        goBoardGrid.getRowConstraints().clear();

        // Set columns and rows to evenly divide the grid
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

                // Store coordinates on the button
                btn.setUserData(row + "," + col);

                // Click event
                btn.setOnAction(e -> handleGridClick(btn));

                // Ensure the button grows with the cell
                GridPane.setHgrow(btn, Priority.ALWAYS);
                GridPane.setVgrow(btn, Priority.ALWAYS);

                goBoardGrid.add(btn, col, row);
            }
        }
    }

    //handles click on any square
    private void handleGridClick(Button btn) {
        String coords = (String) btn.getUserData();
        System.out.println("Clicked intersection: (" + coords + ")");

        // Don't overwrite an existing stone
        if (btn.getGraphic() != null) return;

        Image stoneImage = blackTurn ? blackStoneImg : whiteStoneImg;
        ImageView iv = new ImageView(stoneImage);
        iv.setPreserveRatio(true);

        // Scale image to fit the button nicely
        iv.fitWidthProperty().bind(btn.widthProperty().multiply(0.8));
        iv.fitHeightProperty().bind(btn.heightProperty().multiply(0.8));

        btn.setGraphic(iv);

        blackTurn = !blackTurn;
    }
}




