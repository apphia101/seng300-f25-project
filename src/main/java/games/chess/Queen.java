package games.chess;

import core_logic.*;
import games.PieceColour;

import java.util.ArrayList;

public class Queen extends ChessPiece {
    public Queen(PieceColour colour) {
        super(colour);
    }

    @Override
    public ArrayList<Move> getValidMoves(Board board) {
        ArrayList<Move> moves = new ArrayList<>();

        int r = this.position.getRow();
        int c = this.position.getColumn();

        //8 directions: N, NE, E, SE, S, SW, W, NW
        int[] dr = {-1, -1, 0, 1, 1, 1, 0, -1};
        int[] dc = {0, 1, 1, 1, 0, -1, -1, -1};

        for (int dir = 0; dir < 8; dir++) {
            int newRow = r;
            int newCol = c;

            //keep moving in the direction until edge of board or blocked
            while (true) {
                newRow += dr[dir];
                newCol += dc[dir];

                //check bounds
                if (newRow < 0 || newRow >= 8 || newCol < 0 || newCol >= 8) break;

                Position to = new Position(newRow, newCol);
                BoardCell cell = board.getCell(to);
                Piece p = board.getCell(to).getPiece();
                if (p != null) {
                    //chesspiece p in order to get getColour later
                    ChessPiece chessPiece = (ChessPiece) p;

                    if (cell.isEmpty()) {//cell is empty
                        moves.add(new Move(this.position, to, this));

                    } else {//piece is in cell that queen wants to move to
                        //TODO will edit this capture logic later

//                    if (chessPiece.getColour() != this.colour) {
//                        moves.add(new Move(this.position, to, this));
//                    }
                        //stop moving in this direction after hitting any piece
                        break;
                    }
                }
            }


        }
        return moves;

//        public int movePiece() {
//            //return this.position.getColumn();
//        }
    }
}
