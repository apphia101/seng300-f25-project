package games;

import core_logic.Game;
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
    }

    // Return the unique instance
    public static synchronized GameLibrary getInstance() { return instance; }

    public ArrayList<Game> getGamesList() {
        return gamesList;
    }
}
