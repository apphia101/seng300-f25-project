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

        //4 options for White: N, NN, NE, NW
        int[] drWhite = {-1, -2, -1, -1};
        int[] dcWhite = {0, 0, 1, -1};
        //4 options for White: S, SS, SE, SW
        int[] drBlack = {1, 2, 1, 1};
        int[] dcBlack = {0, 0, 1, -1};

        for (int dir = 0; dir < 4; dir++) {
            Position from = new Position(row, col);
            ChessPiece me = (ChessPiece) board.getCell(from).getPiece();

            int newRow = row;
            int newCol = col;

            if(me.getColour() == PieceColour.WHITE) {
                newRow += drWhite[dir];
                newCol += dcWhite[dir];
            } else if(me.getColour() == PieceColour.BLACK) {
                newRow += drBlack[dir];
                newCol += dcBlack[dir];
            }

            //check bounds
            if (newRow < 0 || newRow >= 8 || newCol < 0 || newCol >= 8) continue;

            Position to = new Position(newRow, newCol);
            BoardCell cell = board.getCell(to);
            Piece p = board.getCell(to).getPiece();
            ChessPiece chessPiece = (ChessPiece) p;

            //If the pawn was not in the starting position, don't allow it to move NN for White
            if(dir == 1 && row != 6 && me.getColour() == PieceColour.WHITE) {
                continue;
            }
            //If the pawn was not in the starting position, don't allow it to move SS for Black
            if(dir == 1 && row != 1 && me.getColour() == PieceColour.BLACK) {
                continue;
            }

            if (cell.isEmpty()) {//cell is empty
                if(dir == 0){
                    moves.add(new Move(from, to));
                } else if(dir == 1){
                    int inBetweenRow = 0;
                    if(me.getColour() == PieceColour.WHITE) {
                        inBetweenRow = row - 1;
                    }
                    if(me.getColour() == PieceColour.BLACK) {
                        inBetweenRow = row + 1;
                    }
                    Position inBetweenPos = new Position(inBetweenRow, newCol);
                    BoardCell inBetweenCell = board.getCell(inBetweenPos);
                    if(inBetweenCell.isEmpty()) {
                        moves.add(new Move(from, to));
                    }
                }
            } else if (!cell.isEmpty()){
                //capture logic:
                if ((dir == 2||dir == 3) && (me.getColour() != chessPiece.colour)) {
                    moves.add(new Move(from, to));
                    //TODO add this to captured pieces array^^^^^^
                }
                //dont add anything if blocked by same-colored piece
            }
        }
        return moves;
    }

    public ArrayList<Move> getAttackingMoves(Board board, int row, int col) {
        ArrayList<Move> moves = new ArrayList<>();

        // White: Attacking Directions
        int[] drWhite = {-1, -1};
        int[] dcWhite = {1, -1};

        // Black: Attacking Directions
        int[] drBlack = {1, 1};
        int[] dcBlack = {1, -1};

        for (int dir = 0; dir < 2; dir++) {
            Position from = new Position(row, col);
            ChessPiece me = (ChessPiece) board.getCell(from).getPiece();

            int newRow = row;
            int newCol = col;

            if(me.getColour() == PieceColour.WHITE) {
                newRow += drWhite[dir];
                newCol += dcWhite[dir];
            } else if(me.getColour() == PieceColour.BLACK) {
                newRow += drBlack[dir];
                newCol += dcBlack[dir];
            }

            //check bounds
            if (newRow < 0 || newRow >= 8 || newCol < 0 || newCol >= 8) continue;

            Position to = new Position(newRow, newCol);
            BoardCell cell = board.getCell(to);
            Piece p = board.getCell(to).getPiece();
            ChessPiece chessPiece = (ChessPiece) p;

            if (!cell.isEmpty()){
                if ((me.getColour() != chessPiece.colour)) {
                    moves.add(new Move(from, to));
                }
            }
        }
        return moves;
    }

    @Override
    public String getImage() {
        if(getColour() == PieceColour.WHITE) {
            return "/ChessPieces/white-pawn.png";
        } else {
            return "/ChessPieces/black-pawn.png";
        }
    }
}
