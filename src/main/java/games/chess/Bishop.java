package games.chess;

import core_logic.*;
import games.PieceColour;

import java.util.ArrayList;

public class Bishop extends ChessPiece {
    public Bishop(PieceColour colour) {
        super(colour);
    }

    @Override
    public ArrayList<Move> getValidMoves(Board board, int row, int col, ArrayList<ChessPiece> alivePieces) {
        ArrayList<Move> moves = new ArrayList<>();
        // Get current position


        // 4 directions (NE, NW, SW, SE)
        int[] drow = {1, -1, -1, 1};
        int[] dcol = {1, 1, -1, -1};

        for (int dir = 0; dir < 4; dir++) {
            // Back to initial position for each direction
            int newRow = row;
            int newColumn = col;

            while(true){
                newRow += drow[dir];
                newColumn += dcol[dir];

                if(newRow >= 0 && newRow < 8 && newColumn >= 0 && newColumn < 8){
                    break;
                }

                Position to = new Position(newRow, newColumn);
                BoardCell cell = board.getCell(to);
                Piece p = cell.getPiece();
                if (p != null) {
                    ChessPiece chessPiece = (ChessPiece) p;

                    if (cell.isEmpty()){
                        moves.add(new Move(this.position, to, this));
                    }

                    if (chessPiece.getColour() == colour) {
                        break;
                    }
                    else{
                        moves.add(new Move(this.position, to, this));
                        break;
                    }
                }
            }
        }
        return moves;
    }

    @Override
    public ArrayList<Move> getValidMoves(Board board) {
        return null;
    }

    @Override
    public String getImage() {
        if(getColour() == PieceColour.WHITE) {
            return "/ChessPieces/white-bishop.png";
        } else {
            return "/ChessPieces/black-bishop.png";
        }
    }
}
