package games.tictactoe;

import core_logic.Board;
import core_logic.Move;
import core_logic.Piece;

import java.util.ArrayList;

public class TicTacToePiece extends Piece {
    // Field
    private final TicTacToeSymbol symbol;

    // Constructor
    public TicTacToePiece(TicTacToeSymbol symbol) {
        this.symbol = symbol;
    }

    // Interface Method
    @Override
    public ArrayList<Move> getValidMoves(Board board) {
        return null;
    }

    // Getter
    public TicTacToeSymbol getSymbol() {
        return symbol;
    }

    @Override
    public String toString() {
        // enum TicTacToeSymbol.X / O -> "X" / "O"
        return symbol.toString();
    }
}
