package games.chess;

import core_logic.Board;
import core_logic.Move;
import games.PieceColour;

import java.util.ArrayList;

public class Bishop extends ChessPiece {
    public Bishop(PieceColour colour) {
        super(colour);
    }

    @Override
    public ArrayList<Move> getValidMoves(Board board, int row, int col) {
        return null;
    }

    @Override
    public ArrayList<Move> getValidMoves(Board board) {
        return null;
    }

//    @Override
//    public ArrayList<Move> getValidMoves(Board board) {
//        return null;
//    }

    @Override
    public String getImage() {
        if(getColour() == PieceColour.WHITE) {
            return "/ChessPieces/white-bishop.png";
        } else {
            return "/ChessPieces/black-bishop.png";
        }
    }
}
