package core_logic;

import auth.AuthenticationSystem;
import games.PieceColour;
import games.chess.Chess;
import games.chess.ChessPiece;
import games.go.Go;
import games.go.GoPiece;
//import games.tictactoe.TicTacToe;
import games.tictactoe.TicTacToePiece;
import games.tictactoe.TicTacToeSymbol;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import leaderboard.Leaderboard;
import leaderboard.MatchmakingSystem;
import network.Client;
import network.ClientState;
import network.Database;
import network.GameServer;
import network.GameSession;
import Controllers.*;
import java.util.ArrayList;
import java.util.Scanner;

import static network.ClientState.RESULTS;
import static network.ClientState.WAITING;

public class Main extends Application {

    public void start(Stage primaryStage) throws Exception {
        GameServer.getInstance();
        Database.getInstance();
        AuthenticationSystem.getInstance();
        MatchmakingSystem.getInstance();
        Leaderboard.getInstance();

        Parent root = FXMLLoader.load(getClass().getResource("MainMenu.fxml")); //STUB HERE, @ADAM Please implement this

        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }

    public static void main(String[] args){
        launch(args);
    }


}






