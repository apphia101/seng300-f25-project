package Controllers;

import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.util.Duration;

import java.awt.*;

public class GoController {

    @FXML
    private Pane goBoardPane;

    private static int SIZE = 19;
    // UI elements for queue/chat (optional in FXML; tolerant if missing)
    @FXML
    private Button queue13Button;
    @FXML
    private Button queue17Button;
    @FXML
    private Button queue19Button;

    @FXML
    private javafx.scene.control.Label searchLabel;

    @FXML
    private VBox chatPanel;

    @FXML
    private javafx.scene.control.Label opponentLabel;
    @FXML
    private javafx.scene.control.Label userLabel;

    @FXML
    private VBox chatMessagesBox;
    @FXML
    private TextField chatInputField;

    private Timeline dotAnimation;

    @FXML
    private void handleQueue13() {
        System.out.println("Queue for 13×13 selected");
        startQueueProcess(13);
    }

    @FXML
    private void handleQueue17() {
        System.out.println("Queue for 17×17 selected");
        startQueueProcess(17);
        // Add matchmaking logic here
    }

    @FXML
    private void handleQueue19() {
        System.out.println("Queue for 19×19 selected");
        startQueueProcess(19);
        // Add matchmaking logic here
    }
    //TODO add what the other boards have
    /**
     * Common queue logic: set grid size, play searching animation, then reveal chat/quit and redraw board.
     */
    private void startQueueProcess(int size) {
        System.out.println("Queue for " + size + "×" + size + " selected");
        SIZE = Math.max(2, size);

        // hide the queue buttons if present
        if (queue13Button != null) { queue13Button.setVisible(false); queue13Button.setManaged(false); }
        if (queue17Button != null) { queue17Button.setVisible(false); queue17Button.setManaged(false); }
        if (queue19Button != null) { queue19Button.setVisible(false); queue19Button.setManaged(false); }

        // show searching label
        if (searchLabel != null) {
            searchLabel.setText("Looking for game...");
            searchLabel.setVisible(true);
            searchLabel.setManaged(true);
            dotAnimation = new Timeline(
                    new KeyFrame(Duration.ZERO, e -> searchLabel.setText("Looking for game")),
                    new KeyFrame(Duration.millis(400), e -> searchLabel.setText("Looking for game.")),
                    new KeyFrame(Duration.millis(800), e -> searchLabel.setText("Looking for game..")),
                    new KeyFrame(Duration.millis(1200), e -> searchLabel.setText("Looking for game..."))
            );
            dotAnimation.setCycleCount(Timeline.INDEFINITE);
            dotAnimation.play();
        }
        // Simulated matchmaking delay (copy pattern from ChessPageController)
        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(e -> {
            if (searchLabel != null) {
                searchLabel.setVisible(false);
                searchLabel.setManaged(false);
            }
            if (dotAnimation != null) {
                dotAnimation.stop();
            }
            // show the chat panel
            if (chatPanel != null) {
                chatPanel.setVisible(true);
                chatPanel.setManaged(true);
            }

            // set names (UserSession usage kept consistent with ChessPageController)
            if (userLabel != null) {
                userLabel.setText(UserSession.getUsername());
            }
            if (opponentLabel != null) {
                opponentLabel.setText("Opponent");
            }

            // reveal chat UI elements (if present)
            showChatUI();

            // redraw board with new size
            Platform.runLater(this::drawGoBoard);

            System.out.println("Queued! Chat opened.");
        });
        pause.play();

        // safely show/enable the quitGame button after the scene is ready
        Platform.runLater(() -> {
            if (goBoardPane == null || goBoardPane.getScene() == null) return;
            Node n = goBoardPane.getScene().lookup("#quitGame");
            if (n instanceof Button quitBtn) {
                quitBtn.setVisible(true);
                quitBtn.setManaged(true);
                quitBtn.setDisable(false);
            }
        });
    }

    /**
     * Reveal/enable chat UI elements. Matches common IDs used by ChessPageController-style pages.
     * This method tolerates missing nodes (non-fatal).
     */
    private void showChatUI() {
        if (goBoardPane == null || goBoardPane.getScene() == null) return;

        Node chatPane = goBoardPane.getScene().lookup("#chatPane");
        if (chatPane != null) {
            chatPane.setVisible(true);
            chatPane.setManaged(true);
        }

        Node chatList = goBoardPane.getScene().lookup("#chatList");
        if (chatList != null) {
            chatList.setVisible(true);
            chatList.setManaged(true);
        }

        Node chatInput = goBoardPane.getScene().lookup("#chatInput");
        if (chatInput != null) {
            chatInput.setVisible(true);
            chatInput.setManaged(true);
            chatInput.setDisable(false);
        }

        Node sendBtn = goBoardPane.getScene().lookup("#sendButton");
        if (sendBtn instanceof Button sb) {
            sb.setVisible(true);
            sb.setManaged(true);
            sb.setDisable(false);
        }
    }

    @FXML
    public void initialize() {
        // Redraw whenever the pane changes size
        goBoardPane.widthProperty().addListener((obs, oldVal, newVal) -> drawGoBoard());
        goBoardPane.heightProperty().addListener((obs, oldVal, newVal) -> drawGoBoard());

        drawGoBoard();
    }

    private void drawGoBoard() {
        goBoardPane.getChildren().clear();

        double width = goBoardPane.getWidth();
        double height = goBoardPane.getHeight();

        double boardSize = Math.min(width, height) * 0.9; // use 90% of space
        double marginX = (width - boardSize) / 2;
        double marginY = (height - boardSize) / 2;

        double cellSize = boardSize / (SIZE - 1);

        // Vertical lines
        for (int col = 0; col < SIZE; col++) {
            double x = marginX + col * cellSize;
            Line line = new Line(x, marginY, x, marginY + boardSize);
            line.setStroke(Color.BLACK);
            line.setStrokeWidth(1.5);
            goBoardPane.getChildren().add(line);
        }

        // Horizontal lines
        for (int row = 0; row < SIZE; row++) {
            double y = marginY + row * cellSize;
            Line line = new Line(marginX, y, marginX + boardSize, y);
            line.setStroke(Color.BLACK);
            line.setStrokeWidth(1.5);
            goBoardPane.getChildren().add(line);
        }

    }
}


