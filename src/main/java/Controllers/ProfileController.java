package Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import network.GameSession;

import java.util.ArrayList;

public class ProfileController {

    @FXML
    private Text usernameTitle;
    @FXML private Label Rank;
    @FXML private Label ID;
    @FXML private Label Rating;
    @FXML private Label Games;
    @FXML private VBox historyList;


    @FXML
    private Label playerRankLabel;
    @FXML
    private Label playerRatingLabel;
    @FXML
    private Label playerIdLabel;
    @FXML
    private Label gameHistoryLabel;

    // TODO: Can remove these below

    // TODO: Can remove these above

    @FXML
    public void initialize() {
        // Optional: show username in title if you have UserSession
        if (usernameTitle != null) {
            usernameTitle.setText(UserSession.getClient().getLocalPlayer().getUsername() + "'s Profile");
        }

        // Add player info to the labels
        playerRankLabel.setText(UserSession.getClient().getLocalPlayer().getRank().name());
        playerRatingLabel.setText(Integer.toString(UserSession.getClient().getLocalPlayer().getSkillRating()));
        playerIdLabel.setText(Integer.toString(UserSession.getClient().getLocalPlayer().getPlayerId()));

        // TODO: replace these placeholders with real values from your data



        loadMatchHistory();
    }
    private void loadMatchHistory() {
        ArrayList<GameSession> matchHistory = UserSession.getClient().getLocalPlayer().getGameHistory();

        for (GameSession entry : matchHistory) {

            String gameName =  entry.getCanonState().getClass().getName().split("\\.")[2] + "    Winner: " + entry.getWinner().getUsername();

            Label item = new Label(gameName);
            item.setStyle("-fx-font-size: 14px;");
            historyList.getChildren().add(item);
        }
    }

}

