package games.chess;

import core_logic.*;
import games.PieceColour;
import java.util.ArrayList;

public class Rook extends ChessPiece {
    public Rook(PieceColour colour) {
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

        System.out.println(r);
        System.out.println(c);
        //8 directions: N, NE, E, SE, S, SW, W, NW
        int[] dr = {-1, 0, 1, 0};
        int[] dc = {0, 1, 0, -1};

        for (int dir = 0; dir < 4; dir++) {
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
                    moves.add(new Move(from, to,null));

                }else if(!board.getCell(to).isEmpty()){
                    if (chessPiece1.getColour() == chessPiece2.getColour()) { //if piece is same color (team)
                        break;
                    } else if (chessPiece1.getColour() != chessPiece2.getColour()) { //capturing opposing piece
                        moves.add(new Move(from, to,null));
                        System.out.println("ROOK");
                        break;
                    }
                }

                //if it's same color: don't add, go next direction (break;)
//
//                Position to = new Position(newRow, newCol);
//                BoardCell cell = board.getCell(to);
//                Piece p = board.getCell(to).getPiece();
//                if (p != null) {
//                    //chesspiece p in order to get getColour later
//                    ChessPiece chessPiece = (ChessPiece) p;
//
//                    if (cell.isEmpty()) {//cell is empty
//                        moves.add(new Move(this.position, to));
//                    } else if (!cell.isEmpty()){//piece is in cell that queen wants to move to -->capture
//                        //capture logic:
//
//                        if (chessPiece.getColour() != this.colour) { //capture piece
//                            moves.add(new Move(this.position, to));
//                            //TODO add this to captured pieces array^^^^^^
//                        } else if (chessPiece.getColour() == this.colour) {
//                            break; //don't add this moveset
//                        }
//                        //stop moving in this direction after hitting any piece
//
//                    }
//                }
            }


        }
//        Position position = new Position(0,0);
//        Position position2 = new Position(0,3);
//        Position position3 = new Position(6,5);
//        Position position4 = new Position(5,5);//hardcoded to test stuff
//        Position position1 = new Position(7,3);
//
//        moves.add(new Move(position1, position));
//        moves.add(new Move(position1, position2));
//        moves.add(new Move(position1, position3));
//        moves.add(new Move(position1, position4));

        return moves;

//        public int movePiece() {
//            //return this.position.getColumn();
//        }
    }
@Override
    public ArrayList<Move> getAttackingMoves(Board board, int row, int col) {
        ArrayList<Move> moves = new ArrayList<>();
        int r = row;
        int c = col;

        System.out.println(r);
        System.out.println(c);
        //8 directions: N, NE, E, SE, S, SW, W, NW
        int[] dr = {-1, 0, 1, 0};
        int[] dc = {0, 1, 0, -1};

        for (int dir = 0; dir < 4; dir++) {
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
                    moves.add(new Move(from, to,null));

                }else if(!board.getCell(to).isEmpty()){
                    if (chessPiece1.getColour() == chessPiece2.getColour()) { //if piece is same color (team)
                        moves.add(new Move(from, to,null));
                        break;
                    } else if (chessPiece1.getColour() != chessPiece2.getColour()) { //capturing opposing piece
                        moves.add(new Move(from, to,null));
                        System.out.println("ROOK");
                        break;
                    }
                }

                //if it's same color: don't add, go next direction (break;)
//
//                Position to = new Position(newRow, newCol);
//                BoardCell cell = board.getCell(to);
//                Piece p = board.getCell(to).getPiece();
//                if (p != null) {
//                    //chesspiece p in order to get getColour later
//                    ChessPiece chessPiece = (ChessPiece) p;
//
//                    if (cell.isEmpty()) {//cell is empty
//                        moves.add(new Move(this.position, to));
//                    } else if (!cell.isEmpty()){//piece is in cell that queen wants to move to -->capture
//                        //capture logic:
//
//                        if (chessPiece.getColour() != this.colour) { //capture piece
//                            moves.add(new Move(this.position, to));
//                            //TODO add this to captured pieces array^^^^^^
//                        } else if (chessPiece.getColour() == this.colour) {
//                            break; //don't add this moveset
//                        }
//                        //stop moving in this direction after hitting any piece
//
//                    }
//                }
            }


        }
        return moves;
    }
        @Override
    public String getImage() {
        if(getColour() == PieceColour.WHITE) {
            return "/ChessPieces/white-rook.png";
        } else {
            return "/ChessPieces/black-rook.png";
        }
    }
//    @Override
//    public ArrayList<Move> getValidMoves(Board board) {
//        return null;
//    }
}
