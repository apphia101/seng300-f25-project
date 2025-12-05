package games.chess;

import core_logic.*;
import games.PieceColour;

import java.util.ArrayList;

public class Pawn extends ChessPiece {
    public Pawn(PieceColour colour) {
        super(colour);
    }

    @Override
    public ArrayList<Move> getValidMoves(Board board) {
        return null;
    }

    @Override
    public ArrayList<Move> getValidMoves(Board board, int row, int col, ArrayList<ChessPiece> alivePieces) {
        ArrayList<Move> moves = new ArrayList<>();

//        int row = this.position.getRow();
//        int c = this.position.getColumn();

        //8 directions: N, NN, NE, NW
        int[] dr = {-1, -2, -1, -1};
        int[] dc = {0, 0, 1, -1};

        for (int dir = 0; dir < 4; dir++) {
            int newRow = row;
            int newCol = col;

            //If the pawn was not in the starting position, don't allow it to move NN
            if(dir == 1 && row != 6){
                continue;
            }

            newRow += dr[dir];
            newCol += dc[dir];

            //check bounds
            if (newRow < 0 || newRow >= 8 || newCol < 0 || newCol >= 8) continue;

            Position to = new Position(newRow, newCol);
            BoardCell cell = board.getCell(to);
            Piece p = board.getCell(to).getPiece();
            //chesspiece p in order to get getColour later
            ChessPiece chessPiece = (ChessPiece) p;

            Position from = new Position(row, col);

            if (cell.isEmpty()) {//cell is empty
                System.out.println("cell is empty");
                if(dir == 0){
                    moves.add(new Move(from, to));
                } else if(dir == 1){
                    int inBetweenRow = row - 1;
                    Position inBetweenPos = new Position(inBetweenRow, newCol);
                    BoardCell inBetweenCell = board.getCell(inBetweenPos);
                    if(inBetweenCell.isEmpty()) {
                        moves.add(new Move(from, to));
                    }
                }
            } else if (!cell.isEmpty()){//piece is in cell that queen wants to move to -->capture
                //capture logic:
                ChessPiece me = (ChessPiece) board.getCell(from).getPiece();
                if ((dir == 2||dir == 3) && (me.getColour() != chessPiece.colour)) { //capture piece
                    moves.add(new Move(from, to));
                    //TODO add this to captured pieces array^^^^^^
                }
                //dont add anything if blocked by same-colored piece

            }

        }
        return moves;

//        public int movePiece() {
//            //return this.position.getColumn();
//        }
    }

//    @Override
//    public ArrayList<Move> getValidMoves(Board board) {
//        return null;
//    }


    @Override
    public String getImage() {
        if(getColour() == PieceColour.WHITE) {
            return "/ChessPieces/white-pawn.png";
        } else {
            return "/ChessPieces/black-pawn.png";
        }
    }
}
