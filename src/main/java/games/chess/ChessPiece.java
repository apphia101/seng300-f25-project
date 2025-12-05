package games.chess;

import core_logic.Board;
import core_logic.Move;
import core_logic.Piece;
import core_logic.Position;
import games.PieceColour;

import java.util.ArrayList;

public abstract class ChessPiece extends Piece {
    // Field
    protected PieceColour colour;

    // Constructor
    protected ChessPiece(PieceColour colour) {
        this.colour = colour;
    }

    // Method
    //public abstract ArrayList<Move> getValidMoves(Board board, int row, int col);

    public PieceColour getColour() {
        return colour;
    }

    public abstract ArrayList<Move> getValidMoves(Board board, int row, int col, ArrayList<ChessPiece> alivePieces);

    public abstract ArrayList<Move> getAttackingMoves(Board board, int row, int col);

    public Position getPosition() {return position;}

    public abstract String getImage();

    public void callMoveTo(Position newPosition){
        moveTo(newPosition);
    }
}
