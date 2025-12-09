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
        this.rank = Rank.BRONZE;
        this.skillRating = 0;
        this.gameHistory = new ArrayList<>();
    }

    // Getters and setters
    // CAN I movd this method to DB? Or add similar one??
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
    public void addGameToHistory(GameSession game) {
        if (game == null){return;}
        this.gameHistory.add(game);
    }

    public void updateRating(GameSession previousGame) {
        if (previousGame == null) return;
        Player winner = previousGame.getWinner();
        Player loser  = previousGame.getLoser();  // TODO: implement a loser as well in GameSession
        if (winner == null && loser == null) {
            return; // could be draw or null game
        }
        if (this.equals(winner)) {
            this.skillRating += 20;
        } else if (this.equals(loser)) {
            this.skillRating -= 10;
        }
        if (skillRating < 0) {
            this.skillRating = 0; // don't let rating go negative'
        }
        updateRank(); // adjust tier based on the new rating
    }

    public void updateRank() {
        if (skillRating < 100) {
            this.rank = Rank.BRONZE;
        } else if (skillRating < 200) {
            this.rank = Rank.SILVER;
        } else {
            this.rank = Rank.GOLD;
        }
    }

    public void queueForGame(Game game) {
        if (game == null) return;
        this.selectedGame = game;
        // TODO: send this player + selectedGame to MatchmakingSystem when it exists
    }

    public void makeMove(Move move) {
        if (move == null) return;
        // TODO: implement when game logic is defined
    }
}
