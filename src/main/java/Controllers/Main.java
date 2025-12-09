package Controllers;

import core_logic.Player;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import network.Database;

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


            Parent root = FXMLLoader.load(getClass().getResource("login-view.fxml"));
            Scene scene = new Scene(root);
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
