package core_logic;

// Player profile

import auth.User;
import network.Client;
import network.GameSession;
import java.util.ArrayList;

public class Player extends User {
    private final int playerId; // playerId does not change
    private Rank rank; // a rank is a range of ratings
    private int skillRating; // rating determines rank
    private ArrayList<GameSession> gameHistory;
    private Game selectedGame; // for GUI
    private GameSession currentGame;
    private Client currentClient;

    // Constructor
    public Player(int playerId, String username, String password) {
        super(username, password);
        this.playerId = playerId;
    }

    // Getters and setters
    public int getPlayerId() {
        return playerId;
    }

    public Rank getRank() {
        return rank;
    }
    public void setRank(Rank rank) {
        this.rank = rank;
    }

    public int getSkillRating() {
        return skillRating;
    }
    public void setSkillRating(int skillRating) {
        this.skillRating = skillRating;
    }

    public ArrayList<GameSession> getGameHistory() {
        return gameHistory;
    }
    public void addGameToHistory(GameSession game) {
        // todo: need to implement logic here, this is not a setter
    }

    public Game getSelectedGame() {
        return selectedGame;
    }
    public void setSelectedGame(Game selectedGame) {
        this.selectedGame = selectedGame;
    }

    public GameSession getCurrentGame() {
        return currentGame;
    }
    public void setCurrentGame(GameSession currentGame) {
        this.currentGame = currentGame;
    }

    // Methods
    public void updateRating(GameSession previousGame) {

    }
    public void updateRank() {
        // uses the rating field to update the rank
    }
    public void QueueForGame(Game game) {
        // maybe used in gui
    }
    public void makeMove(Move move) {

    }
}
