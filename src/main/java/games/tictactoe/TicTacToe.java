package games.tictactoe;

import core_logic.Game;
import core_logic.Move;
import core_logic.Player;
import network.GameSession;

public class TicTacToe implements Game {
    // Interface Methods
    @Override
    public GameSession startGame() {
        return null;
    }
    @Override
    public void endGame() {

    }
    @Override
    public void displayBoard() {

    }
    @Override
    public void initializeBoard() {

    }
    @Override
    public boolean updateBoard(Move move) {
        return false;
    }
    @Override
    public boolean isValidMove(Move move) {
        return false;
    }
    @Override
    public Player checkWinner() {
        return null;
    }
    @Override
    public boolean validateMove(Move move) {
        return false;
    }

    // TicTacToe Methods
    public boolean checkLineWin() {
        return false;
    }
    public boolean checkDiagonalWin() {
        return false;
    }
}
