package games;

import core_logic.Game;
import games.chess.Chess;
import games.go.Go;
//import games.tictactoe.TicTacToe;
import java.util.ArrayList;

// Singleton class, used in gui

public class GameLibrary {
    // Fields
    private final ArrayList<Game> gamesList;

    // Private, unique instance
    private static final GameLibrary instance = new GameLibrary();

    // Private constructor
    private GameLibrary() {
        gamesList = new ArrayList<>();
        gamesList.add(Chess.createDefaultGame());
        gamesList.add(Go.createDefaultGame());
//        gamesList.add(TicTacToe.createDefaultGame());
    }

    // Return the unique instance
    public static synchronized GameLibrary getInstance() {
        return instance;
    }

    public ArrayList<Game> getGamesList() {
        return gamesList;
    }
}
