package games.go;

import core_logic.Board;
import core_logic.BoardCell;
import core_logic.Position;
import core_logic.Piece;
import games.PieceColour;

import java.util.*;
/**
 * handles:
 *  1. counting captured pieces (existing functionality)
 *  2. detecting dead groups (0 liberties)
 *  3. detecting which stones should be captured after a move
 */
public class CapturedPiecesCounter {
    public static int[] countCaptured(ArrayList<GoPiece> captured) {
        int black = 0;
        int white = 0;
        if (captured == null) return new int[]{0,0};
        for (GoPiece gp : captured) {
            if (gp == null) continue;
            if (gp.getColour() == PieceColour.BLACK) black++;
            else if (gp.getColour() == PieceColour.WHITE) white++;
        }
        return new int[]{black, white};
    }

    /**
     * returns a set of all stones in the group if it has 0 liberties
     * returns empty set if the group is alive
     */
    public static Set<Position> findDeadGroup(Board board, Position start) {
        BoardCell startCell = board.getCell(start);
        if (startCell == null || startCell.isEmpty()) return Collections.emptySet();

        Piece piece = startCell.getPiece();
        if (!(piece instanceof GoPiece gp)) return Collections.emptySet();
        PieceColour colour = gp.getColour();

        Set<Position> group = new HashSet<>();
        Set<Position> liberties = new HashSet<>();
        Queue<Position> q = new LinkedList<>();

        q.add(start);
        group.add(start);

        int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}}; //four directions of allowed liberties
        int rows = board.getRows();
        int cols = board.getColumns();

        //breadth-first search to find all connected stones of the same colour
        while (!q.isEmpty()) {
            Position p = q.poll();
            int r = p.getRow();
            int c = p.getColumn();

            for (int[] d : dirs) {
                int nr = r + d[0];
                int nc = c + d[1];
                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;

                Position np = new Position(nr, nc);
                BoardCell neighbor = board.getCell(np);

                if (neighbor.isEmpty()) {
                    liberties.add(np);
                } else {
                    Piece neighborPiece = neighbor.getPiece();
                    if (neighborPiece instanceof GoPiece ngp &&
                            ngp.getColour() == colour &&
                            !group.contains(np)) {

                        group.add(np);
                        q.add(np);
                    }
                }
            }
        }

        // Dead if no liberties
        if (liberties.isEmpty()) return group;
        return Collections.emptySet();
    }

    /**
     * after placing a stone at movePos, determine which opposing groups have 0 liberties
     * NOTE: The move must already be on the board when this is called.
     */
    public static Set<Position> detectCapturedAfterMove(Board board, Position movePos) {
        BoardCell moveCell = board.getCell(movePos);
        if (moveCell == null || moveCell.isEmpty()) return Collections.emptySet();

        Piece piece = moveCell.getPiece();
        PieceColour currentColour = ((GoPiece) piece).getColour();
        PieceColour opponent = (currentColour == PieceColour.BLACK ? PieceColour.WHITE : PieceColour.BLACK);

        Set<Position> captured = new HashSet<>();

        int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
        int rows = board.getRows();
        int cols = board.getColumns();

        int r0 = movePos.getRow();
        int c0 = movePos.getColumn();

        for (int[] d : dirs) {
            int nr = r0 + d[0];
            int nc = c0 + d[1];
            if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;

            Position np = new Position(nr, nc);
            BoardCell neighbor = board.getCell(np);
            if (neighbor.isEmpty()) continue;

            Piece npiece = neighbor.getPiece();
            if (!(npiece instanceof GoPiece ngp)) continue;

            if (ngp.getColour() == opponent) {
                Set<Position> dead = findDeadGroup(board, np);
                captured.addAll(dead);
            }
        }
        return captured;
    }

}