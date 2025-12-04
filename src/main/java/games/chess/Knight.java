package games.chess;

import core_logic.Board;
import core_logic.Move;
import core_logic.Position;
import games.PieceColour;

import java.util.ArrayList;

public class Knight extends ChessPiece {
    public Knight(PieceColour colour) {
        super(colour);
    }

    @Override
    public ArrayList<Move> getValidMoves(Board board) {
        return null;
    }
//
//    @Override
//    public ArrayList<Move> getValidMoves(Board board) {
//        ArrayList<Move> validMoves = new ArrayList<>();
//        Position f = new Position(5,5);
//        Position t = new Position(3,6);
//
//        //validMoves.add(new Move(f, t));
//        return validMoves;
//    }
    @Override
    public String getImage() {
        if(getColour() == PieceColour.WHITE) {
            return "/ChessPieces/white-knight.png";
        } else {
            return "/ChessPieces/black-knight.png";
        }
    }
}
