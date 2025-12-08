package Controllers;

import core_logic.*;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import network.Client;
import network.GameSession;
import network.GameServer;

public class TicTacToeController {

    @FXML private GridPane ticTacToeGrid;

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
    private void handleSquareClick(javafx.event.ActionEvent e) {
        if (client == null) return;

        GameSession session = GameServer.getInstance()
                .findSessionById(client.getCurrentSessionId());
        if (session == null) return;

        Player me = client.getLocalPlayer();
        if (!session.getCurrentTurn().equals(me)) return;

        Button b = (Button) e.getSource();
        Integer rr = GridPane.getRowIndex(b);
        Integer cc = GridPane.getColumnIndex(b);
        if (rr == null || cc == null) return;

        Position from = new Position(-1, -1);
        Position to   = new Position(rr, cc);
        Move move     = new Move(from, to, null); // piece can be null for Tic-Tac-Toe

        client.sendMove(move);
        client.updateLocalGameState();

        refreshUI();
    }

    private void refreshUI() {
        if (client == null) return;

        Game g = client.getLocalGameState();
        if (g == null) return;

        Board board = g.getBoard();
        BoardCell[][] grid = board.getBoard(); // get 2D array of cells

        GameSession session = GameServer.getInstance()
                .findSessionById(client.getCurrentSessionId());
        if (session == null) return;

        Player playerOne = session.getPlayerOne();
        Player playerTwo = session.getPlayerTwo();

        for (var node : ticTacToeGrid.getChildren()) {
            if (!(node instanceof Button b)) continue;

            Integer rr = GridPane.getRowIndex(b);
            Integer cc = GridPane.getColumnIndex(b);
            if (rr == null || cc == null) continue;

            BoardCell cell = grid[rr][cc];
            Image img = null;

            if (!cell.isEmpty()) {
                // infer ownership: first move = playerOne, second = playerTwo
                // simple approach: use turn index in the session's canonical board
                int pieceValue = cell.getPiece() == null ? 0 : (cell.getPiece() == null ? 1 : 2);
                img = pieceValue == 1 ? xImg : oImg;
            }

            if (img == null) {
                b.setGraphic(null);
            } else {
                ImageView iv = new ImageView(img);
                iv.setFitWidth(40);
                iv.setFitHeight(40);
                iv.setPreserveRatio(true);
                b.setGraphic(iv);
            }
        }

        if (session.isFinished()) {
            ticTacToeGrid.setDisable(true);
        }
    }

    private Image load(String p) {
        return new Image(getClass().getResourceAsStream(p));
    }
    @FXML
    private void handleSendChat(javafx.event.ActionEvent e) {
        // Chat disabled for now, do nothing
        return;
    }

}
