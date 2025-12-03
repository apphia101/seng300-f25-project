package Controllers;

import javafx.fxml.FXML;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

public class GoController {

    @FXML
    private Pane goBoardPane;

    private static final int SIZE = 19;

    @FXML
    private void handleQueue13() {
        System.out.println("Queue for 13×13 selected");
        // Add matchmaking logic here
    }

    @FXML
    private void handleQueue17() {
        System.out.println("Queue for 17×17 selected");
        // Add matchmaking logic here
    }

    @FXML
    private void handleQueue19() {
        System.out.println("Queue for 19×19 selected");
        // Add matchmaking logic here
    }
    //TODO add what the other boards have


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


