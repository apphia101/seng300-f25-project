package Controllers;

import core_logic.Game;
import core_logic.Player;
import games.chess.Chess;
import games.go.Go;
import games.tictactoe.TicTacToe;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import network.Database;
import network.GameSession;

import java.util.HashMap;

public class Main extends Application {
    public void start(Stage stage) throws Exception {
        try {
            int[] playerId = {59975, 23703, 33402, 27930, 52948, 74319, 33415, 83770, 65317, 93245, 41754, 12273};
            String[] name = {"Adam", "Apphia", "Eric", "Hanish", "Van", "Raph", "Ryan", "Stella", "Zeel", "Maryam", "Mahmoud", "Alfadel"};
            Database db = Database.getInstance();

            //Create 12 unique players
            for(int i = 0; i < playerId.length; i++){
                db.addPlayerData(new Player(playerId[i], name[i], "pass123"));
            }

            HashMap<Integer, Player> map = db.getAllPlayers();
            //Set a random rating and its corresponding rank to the 12 players
            for (Player player : map.values()) {
                player.setSkillRating((int)(Math.random() * 350 + 1)); // 1 <= x < 350
                player.updateRank();
            }

            //
            for (int i = 0; i < playerId.length - 1; i = i+2) {
                int rand = (int) (Math.random() * 3);
                Game g = new Chess();
                if (rand == 0) {
                    g = new Chess();
                } else if (rand == 1) {
                    g = new TicTacToe();
                } else if (rand == 2) {
                    g = new Go();
                }

                GameSession gs = new GameSession(map.get(playerId[i]), map.get(playerId[i+1]), g);
                gs.setWinner(map.get(playerId[i]));
                map.get(playerId[i]).addGameToHistory(gs);

                GameSession gs2 = new GameSession(map.get(playerId[i]), map.get(playerId[i+1]), g);
                gs2.setWinner(map.get(playerId[i]));
                map.get(playerId[i+1]).addGameToHistory(gs2);
            }


            Parent root = FXMLLoader.load(getClass().getResource("login-view.fxml"));
            Scene scene = new Scene(root);
            stage.getIcons().add(new Image(getClass().getResourceAsStream("/img.png")));
            stage.setMaximized(true);
            stage.setScene(scene);
            stage.show();

//            db.clearDataBase();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void main(String[] args) {
        launch(args);
    }
}
