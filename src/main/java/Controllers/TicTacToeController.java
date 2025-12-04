package Controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.event.ActionEvent;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

import java.io.InputStream;


public class TicTacToeController {

    private boolean xTurn = true; // true = X's turn, false = O's turn
    private Timeline dotAnimation;       // for the ... animation

    @FXML private GridPane ticTacToeGrid;
    @FXML private Label searchLabel;

    @FXML private VBox chatPanel;
    @FXML private Button queueButton;
    @FXML private Label opponentLabel;
    @FXML private Label userLabel;
    @FXML private VBox chatMessagesBox;
    @FXML private TextField chatInputField;

    private static final int SIZE = 1;
    private final ImageView[][] cells = new ImageView[SIZE][SIZE];
    private final int[][] board = new int[SIZE][SIZE]; // 0 empty, 1 X, 2 O
    private Image xImage;
    private Image oImage;


    @FXML
    public void initialize() {
        // load icons from /TicTacToePieces/
        xImage = loadImage("/TicTacToePieces/x-icon.png");
        oImage = loadImage("/TicTacToePieces/o-icon.png");

        // board should not be interactable at the start
        if (ticTacToeGrid != null) {
            ticTacToeGrid.setDisable(true);
        }

        // chat hidden initially
        chatPanel.setVisible(false);
        chatPanel.setManaged(false);

        // labels
        userLabel.setText(UserSession.getUsername()); // or "Guest"
        opponentLabel.setText("Opponent");

        // ensure search label is hidden
        if (searchLabel != null) {
            searchLabel.setVisible(false);
            searchLabel.setManaged(false);
        }
    }

    @FXML
    private void handleQueue(ActionEvent e) {
        // hide queue button
        queueButton.setVisible(false);
        queueButton.setManaged(false);

        // show "Searching for game" label
        searchLabel.setText("Searching for game");
        searchLabel.setVisible(true);
        searchLabel.setManaged(true);

        // keep board disabled while searching
        ticTacToeGrid.setDisable(true);

        // DOT DOT DOT animation
        dotAnimation = new Timeline(
                new KeyFrame(Duration.ZERO,          ev -> searchLabel.setText("Searching for game")),
                new KeyFrame(Duration.millis(400),   ev -> searchLabel.setText("Searching for game.")),
                new KeyFrame(Duration.millis(800),   ev -> searchLabel.setText("Searching for game..")),
                new KeyFrame(Duration.millis(1200),  ev -> searchLabel.setText("Searching for game..."))
        );
        dotAnimation.setCycleCount(Timeline.INDEFINITE);
        dotAnimation.play();

        // 2-second wait
        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(ev -> {
            // stop animation
            dotAnimation.stop();

            // hide searching label
            searchLabel.setVisible(false);
            searchLabel.setManaged(false);

            // show chat panel
            chatPanel.setVisible(true);
            chatPanel.setManaged(true);

            // now allow board interaction
            ticTacToeGrid.setDisable(false);

            System.out.println("Game found! You can play now.");
        });

        pause.play();
        // safely show/enable the quitGame button after the scene is ready
        Platform.runLater(() -> {
            if (ticTacToeGrid == null || ticTacToeGrid.getScene() == null) return;
            Node n = ticTacToeGrid.getScene().lookup("#quitGame");
            if (n instanceof Button quitBtn) {
                // make it visible and managed so layout and hit-testing work
                quitBtn.setVisible(true);
                quitBtn.setManaged(true);
                // ensure it's enabled (not disabled by a parent or previous code)
                quitBtn.setDisable(false);
            }
        });
    }

    @FXML
    private void handleSendChat(ActionEvent e) {
        String msg = chatInputField.getText();
        if (msg == null || msg.trim().isEmpty()) return;
        Label l = new Label("You: " + msg.trim());
        l.setWrapText(true);
        chatMessagesBox.getChildren().add(l);
        chatInputField.clear();
    }

    @FXML
    private void handleSquareClick(ActionEvent event) {
        Button clicked = (Button) event.getSource();
        if (clicked.getGraphic() != null) return;

        Integer rowIdx = GridPane.getRowIndex(clicked);
        Integer colIdx = GridPane.getColumnIndex(clicked);
        int row = (rowIdx != null) ? rowIdx : -1;
        int col = (colIdx != null) ? colIdx : -1;

        // try id fallback but do not return if we can't resolve coordinates
        if (row == -1 || col == -1) {
            String id = clicked.getId();
            if (id != null && id.length() >= 3) {
                try {
                    row = Character.getNumericValue(id.charAt(1));
                    col = Character.getNumericValue(id.charAt(2));
                } catch (Exception ex) {
                    System.out.println("DEBUG: couldn't parse row/col from id " + id + " — will still apply graphic");
                }
            } else {
                System.out.println("DEBUG: row/col unknown for clicked button (no GridPane constraints or id) — will still apply graphic");
            }
        }

        Image img = xTurn ? xImage : oImage;
        if (img == null) {
            System.out.println("DEBUG: image missing for current turn");
            return;
        }

        ImageView iv = new ImageView(img);
        iv.setPreserveRatio(true);
        iv.setMouseTransparent(true);

        java.util.function.Consumer<Double> applyGraphic = size -> {
            double bw = Math.max(1, clicked.getWidth());
            double bh = Math.max(1, clicked.getHeight());
            // only lock sizes if button already has a real size to prevent layout thrash
            if (bw > 1 && bh > 1) {
                clicked.setMinWidth(bw);
                clicked.setPrefWidth(bw);
                clicked.setMaxWidth(bw);
                clicked.setMinHeight(bh);
                clicked.setPrefHeight(bh);
                clicked.setMaxHeight(bh);
            }

            iv.setFitWidth(size);
            iv.setFitHeight(size);

            javafx.scene.layout.StackPane container = new javafx.scene.layout.StackPane(iv);
            container.setPrefSize(size, size);
            container.setMinSize(size, size);
            container.setMaxSize(size, size);
            container.setMouseTransparent(true);
            container.setManaged(true); // allow it to be visible
            clicked.setGraphic(container);
            clicked.setContentDisplay(javafx.scene.control.ContentDisplay.GRAPHIC_ONLY);
        };

        double w = clicked.getWidth();
        double h = clicked.getHeight();
        double base = (w > 1 && h > 1) ? Math.min(w, h) : Math.max(w, h);
        double targetSize = Math.max(24, Math.min(120, base * 0.75));

        if (base > 1) {
            applyGraphic.accept(targetSize);
        } else {
            Platform.runLater(() -> {
                double bw = Math.max(1, clicked.getWidth());
                double bh = Math.max(1, clicked.getHeight());
                double size = Math.max(24, Math.min(120, Math.min(bw, bh) * 0.75));
                applyGraphic.accept(size);
            });
        }

        xTurn = !xTurn;

        try {
            if (row >= 0 && col >= 0 && row < cells.length && col < cells[row].length) {
                cells[row][col] = iv;
            }
        } catch (Exception ignored) {}

        System.out.println("Clicked square: (" + row + ", " + col + ")");
        if (winCheck(event, row, col)) {
            System.out.println("someone won!");
        }
    }

    private Image loadImage(String path) {
        InputStream is = getClass().getResourceAsStream(path);
        if (is == null) {
            System.out.println("DEBUG: TicTacToe image not found: " + path);
            return null;
        }
        return new Image(is);
    }

    //TODO make it check for win
    public Boolean winCheck(ActionEvent event, int row, int col) {
        return Boolean.FALSE;
    }


}

