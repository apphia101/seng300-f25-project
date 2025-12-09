package Controllers;

import core_logic.Player;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import leaderboard.Leaderboard;
import network.Database;

import java.util.HashMap;

public class LeaderboardController {

    @FXML private VBox worldRanks;

    private final Leaderboard leaderboard = Leaderboard.getInstance();
    private final Database database = Database.getInstance();

    @FXML
    public void initialize() {
        if (worldRanks == null) {
            System.out.println("ERROR: worldRanks VBox not linked to FXML.");
            return;
        }

        populateWorldRanks();
    }

    /** Fills the single leaderboard with Rank | Name | MMR */
    private void populateWorldRanks() {
        //worldRanks.getChildren().clear();

        HashMap<Integer, Player> allPlayers = database.getAllPlayers();

        leaderboard.sortLeaderboard(allPlayers);
        leaderboard.fillTopTen();
        Player[] topTen = leaderboard.getTopTenPlayers();

        // Header
        worldRanks.getChildren().add(buildRow("Rank", "Name", "MMR", true));

        // Top 10 players
        int rank = 1;
        for (Player p : topTen) {
            if (p == null) continue;

            Node row = buildRow(
                    String.valueOf(rank),
                    p.getUsername(),
                    String.valueOf(p.getSkillRating()),
                    false
            );
            worldRanks.getChildren().add(row);
            rank++;
        }

        Label spacer = new Label(" ");
        spacer.setMinHeight(15);   // adjust spacing as needed
        spacer.setMaxHeight(15);
        worldRanks.getChildren().add(spacer);
        Player p = UserSession.getClient().getLocalPlayer();
        Node row = buildRow(
                String.valueOf(leaderboard.getPlayerLeaderboardRank(p.getPlayerId())),
        p.getUsername(),
                String.valueOf(p.getSkillRating()),
                false
        );

        worldRanks.getChildren().add(row);

    }

    /** Builds a single row: Rank | Name | MMR */
    private HBox buildRow(String rank, String name, String mmr, boolean isHeader) {
        Label rankLabel = new Label(rank);
        Label nameLabel = new Label(name);
        Label mmrLabel = new Label(mmr);

        // Apply consistent column widths
        rankLabel.setMinWidth(80);
        nameLabel.setMinWidth(200);
        mmrLabel.setMinWidth(100);

        // Set font sizes
        if (isHeader) {
            rankLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold;");
            nameLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold;");
            mmrLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold;");
        } else {
            rankLabel.setStyle("-fx-font-size: 18px;");
            nameLabel.setStyle("-fx-font-size: 18px;");
            mmrLabel.setStyle("-fx-font-size: 18px;");
        }

        HBox row = new HBox(20, rankLabel, nameLabel, mmrLabel);
        row.setAlignment(Pos.CENTER);

        return row;
    }

}




