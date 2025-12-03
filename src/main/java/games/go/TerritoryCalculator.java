package games.go;

import core_logic.Board;
import core_logic.BoardCell;
import core_logic.Position;
import core_logic.Piece;
import games.PieceColour;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

/**
 * to compute territory on a Go board
 * returns an int[2] where index 0 = black territory points, index 1 = white territory points
 */
public class TerritoryCalculator {
    public static int[] computeTerritory(Board board) {
        int black = 0;
        int white = 0;
        if (board == null) return new int[]{0,0};
        int rows = board.getRows();
        int cols = board.getColumns();
        boolean[][] visited = new boolean[rows][cols];
        int[][] deltas = {{-1,0},{1,0},{0,-1},{0,1}};

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (visited[r][c]) continue;
                Position pos = new Position(r, c);
                BoardCell cell = board.getCell(pos);
                if (cell == null) continue;
                if (!cell.isEmpty()) {
                    visited[r][c] = true;
                    continue;
                }

                // BFS for empty region
                Queue<Position> q = new LinkedList<>();
                ArrayList<Position> region = new ArrayList<>();
                Set<PieceColour> bordering = new HashSet<>();
                boolean touchesEdge = false;

                q.add(pos);
                visited[r][c] = true;

                while (!q.isEmpty()) {
                    Position p = q.poll();
                    region.add(p);
                    int pr = p.getRow();
                    int pc = p.getColumn();

                    // mark if this region touches the board edge
                    if (pr == 0 || pr == rows - 1 || pc == 0 || pc == cols - 1) {
                        touchesEdge = true;
                    }

                    for (int[] d : deltas) {
                        int nr = pr + d[0];
                        int nc = pc + d[1];
                        if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;
                        if (visited[nr][nc]) continue;
                        Position np = new Position(nr, nc);
                        BoardCell ncCell = board.getCell(np);
                        if (ncCell == null) continue;
                        if (ncCell.isEmpty()) {
                            visited[nr][nc] = true;
                            q.add(np);
                        } else {
                            Piece npiece = ncCell.getPiece();
                            if (npiece instanceof GoPiece gp) {
                                bordering.add(gp.getColour());
                            }
                        }
                    }
                }

                // only award territory if region is bordered by exactly one colour and does not touch the board edge
                if (!touchesEdge && bordering.size() == 1) {
                    PieceColour owner = bordering.iterator().next();
                    if (owner == PieceColour.BLACK) black += region.size();
                    else if (owner == PieceColour.WHITE) white += region.size();
                }
            }
        }
        return new int[]{black, white};
    }
}