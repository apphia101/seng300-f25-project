package Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.text.Text;

public class ProfileController {

    @FXML
    private Text usernameTitle;

    @FXML
    private Label playerRankLabel;
    @FXML
    private Label playerRatingLabel;
    @FXML
    private Label playerIdLabel;
    @FXML
    private Label gameHistoryLabel;

    // TODO: Can remove these below
    @FXML
    private Label chessPlayedLabel;
    @FXML
    private Label chessWonLabel;
    @FXML
    private Label chessMmrLabel;

    @FXML
    private Label tttPlayedLabel;
    @FXML
    private Label tttWonLabel;
    @FXML
    private Label tttMmrLabel;

    @FXML
    private Label goPlayedLabel;
    @FXML
    private Label goWonLabel;
    @FXML
    private Label goMmrLabel;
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
        chessPlayedLabel.setText("12");
        chessWonLabel.setText("7");
        chessMmrLabel.setText("1420");

        tttPlayedLabel.setText("20");
        tttWonLabel.setText("11");
        tttMmrLabel.setText("1675");

        goPlayedLabel.setText("5");
        goWonLabel.setText("2");
        goMmrLabel.setText("1300");
    }
}

