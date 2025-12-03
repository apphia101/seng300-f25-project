package games.go;

import core_logic.*;
import games.PieceColour;

import java.util.*;

public class TerritoryCalculator {
    /**
     * Computes territory for a Go board.
     * @param board the Go board
     * @param deadStones positions of dead stones (to be treated as captured)
     * @return int[2] where index 0 = black territory points, 1 = white territory points
     */
    public static int[] computeTerritory(Board board, Set<Position> deadStones) {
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

                // Treat dead stones as occupied by opponent
                if (!cell.isEmpty() || deadStones.contains(pos)) {
                    visited[r][c] = true;
                    continue;
                }

                // BFS for empty region
                Queue<Position> q = new LinkedList<>();
                ArrayList<Position> region = new ArrayList<>();
                Set<PieceColour> bordering = new HashSet<>();

                q.add(pos);
                visited[r][c] = true;

                while (!q.isEmpty()) {
                    Position p = q.poll();
                    region.add(p);
                    int pr = p.getRow();
                    int pc = p.getColumn();

                    for (int[] d : deltas) {
                        int nr = pr + d[0];
                        int nc = pc + d[1];
                        if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;
                        if (visited[nr][nc]) continue;

                        Position np = new Position(nr, nc);
                        BoardCell neighbor = board.getCell(np);
                        if (neighbor == null) continue;

                        if (neighbor.isEmpty() && !deadStones.contains(np)) {
                            visited[nr][nc] = true;
                            q.add(np);
                        } else {
                            Piece piece = neighbor.getPiece();
                            if (piece instanceof GoPiece gp) {
                                bordering.add(gp.getColour());
                            } else if (deadStones.contains(np)) {
                                // treat dead stone as opponent
                                BoardCell deadCell = board.getCell(np);
                                if (deadCell != null) {
                                    Piece deadPiece = deadCell.getPiece();
                                    if (deadPiece instanceof GoPiece dgp) {
                                        bordering.add(dgp.getColour() == PieceColour.BLACK ? PieceColour.WHITE : PieceColour.BLACK);
                                    }
                                }
                            }
                        }
                    }
                }

                if (bordering.size() == 1) {
                    PieceColour owner = bordering.iterator().next();
                    if (owner == PieceColour.BLACK) black += region.size();
                    else if (owner == PieceColour.WHITE) white += region.size();
                }
            }
        }

        return new int[]{black, white};
    }
}