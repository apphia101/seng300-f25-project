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
        return null;
    }

    @Override
    public ArrayList<Move> getValidMoves(Board board, int row, int col, ArrayList<ChessPiece> alivePieces) {
        ArrayList<Move> moves = new ArrayList<>();
        // System.out.println(row + " " + col);

        int r = row;
        int c = col;

        //8 directions: N, NE, E, SE, S, SW, W, NW
        int[] dr = {-1, 0, 1, 0, -1, 1, 1, -1};
        int[] dc = {0, 1, 0, -1, 1, 1, -1, -1};

        for (int dir = 0; dir < 8; dir++) {
            int newRow = r;
            int newCol = c;

            //keep moving in the direction until edge of board or blocked
            while (true) {
                newRow += dr[dir];
                newCol += dc[dir];

                //check bounds
                if (newRow < 0 || newRow >= 8 || newCol < 0 || newCol >= 8) break; //break if gets out of bounds
                //new cell piece
                Position to = new Position(newRow, newCol);
                Piece p2 = board.getCell(to).getPiece();
                ChessPiece chessPiece1 = (ChessPiece) p2;

                //current cell piece
                Position from = new Position(r, c);
                Piece p1 = board.getCell(from).getPiece();
                ChessPiece chessPiece2 = (ChessPiece) p1;
                //if cell is empty: move.add and keep going (Continue;)
                if(board.getCell(to).isEmpty()){
                    moves.add(new Move(from, to));

                }else if(!board.getCell(to).isEmpty()){
                    if (chessPiece1.getColour() == chessPiece2.getColour()) { //if piece is same color (team)
                        break;
                    } else if (chessPiece1.getColour() != chessPiece2.getColour()) { //capturing opposing piece
                        moves.add(new Move(from, to));
                        //System.out.println("QUEEN");
                        break;
                    }
                }
            }
        }
        return moves;
    }

    @Override
    public ArrayList<Move> getAttackingMoves(Board board, int row, int col){
        ArrayList<Move> moves = new ArrayList<>();

        int r = row;
        int c = col;

        //8 directions: N, NE, E, SE, S, SW, W, NW
        int[] dr = {-1, 0, 1, 0, -1, 1, 1, -1};
        int[] dc = {0, 1, 0, -1, 1, 1, -1, -1};

        for (int dir = 0; dir < 8; dir++) {
            int newRow = r;
            int newCol = c;

            //keep moving in the direction until edge of board or blocked
            while (true) {
                newRow += dr[dir];
                newCol += dc[dir];

                //check bounds
                if (newRow < 0 || newRow >= 8 || newCol < 0 || newCol >= 8) break; //break if gets out of bounds
                //new cell piece
                Position to = new Position(newRow, newCol);
                Piece p2 = board.getCell(to).getPiece();
                ChessPiece chessPiece1 = (ChessPiece) p2;

                //current cell piece
                Position from = new Position(r, c);
                Piece p1 = board.getCell(from).getPiece();
                ChessPiece chessPiece2 = (ChessPiece) p1;
                //if cell is empty: move.add and keep going (Continue;)
                if (board.getCell(to).isEmpty()) {
                    moves.add(new Move(from, to));

                } else if (!board.getCell(to).isEmpty()) {
                    if (chessPiece1.getColour() == chessPiece2.getColour()) { //if piece is same color (team)
                        moves.add(new Move(from, to));
                        break;
                    } else if (chessPiece1.getColour() != chessPiece2.getColour()) { //capturing opposing piece
                        moves.add(new Move(from, to));
                        break;
                    }
                }
            }
        }
        return moves;
    }

    @Override
    public String getImage() {
        if(getColour() == PieceColour.WHITE) {
            return "/ChessPieces/white-queen.png";
        } else {
            return "/ChessPieces/black-queen.png";
        }
    }
}
