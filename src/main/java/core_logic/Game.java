package core_logic;

// Interface for now but the board and pieceType fields are not included as a result

import network.GameSession;

public interface Game {
    // Methods
    GameSession startGame();
    void endGame();
    void displayBoard();
    void initializeBoard();
    boolean updateBoard(Move move);
    boolean isValidMove(Move move);
    Player checkWinner();
    boolean validateMove(Move move);

    Board getBoard();
    Move parseMove(String move, Player player);
}
