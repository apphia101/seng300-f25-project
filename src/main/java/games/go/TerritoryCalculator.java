package games.go;

import core_logic.*;
import games.PieceColour;

import java.util.*;

public class TerritoryCalculator {

    /**
     * Compute territory for a Go board.
     * @param board the Go board
     * @param deadStones positions of dead stones (to be treated as captured)
     * @return int[2] where index 0 = black territory points, 1 = white territory points
     */
    public static int[] computeTerritory(Board board, Set<Position> deadStones) {
        if (board == null) return new int[]{0, 0};
        if (deadStones == null) deadStones = Collections.emptySet();

        int rows = board.getRows();
        int cols = board.getColumns();
        boolean[][] visited = new boolean[rows][cols];

        int black = 0;
        int white = 0;

        int[][] deltas = {{-1,0},{1,0},{0,-1},{0,1}};

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Position pos = new Position(r, c);
                BoardCell cell = board.getCell(pos);
                if (cell == null || !cell.isEmpty() || visited[r][c] || deadStones.contains(pos)) {
                    visited[r][c] = true;
                    continue;
                }

                // Flood-fill empty region
                Queue<Position> queue = new LinkedList<>();
                List<Position> region = new ArrayList<>();
                EnumSet<PieceColour> bordering = EnumSet.noneOf(PieceColour.class);
                boolean touchesEdge = false;

                queue.add(pos);
                visited[r][c] = true;

                while (!queue.isEmpty()) {
                    Position p = queue.poll();
                    region.add(p);
                    int pr = p.getRow();
                    int pc = p.getColumn();

                    for (int[] d : deltas) {
                        int nr = pr + d[0];
                        int nc = pc + d[1];

                        if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) {
                            touchesEdge = true; // region touches the board edge
                            continue;
                        }
                        if (visited[nr][nc]) continue;

                        Position np = new Position(nr, nc);
                        BoardCell neighbor = board.getCell(np);
                        if (neighbor == null) {
                            visited[nr][nc] = true;
                            continue;
                        }

                        if (neighbor.isEmpty() && !deadStones.contains(np)) {
                            visited[nr][nc] = true;
                            queue.add(np);
                        } else {
                            Piece pce = neighbor.getPiece();
                            PieceColour col = null;

                            // Handle dead stones
                            if (deadStones.contains(np) && pce instanceof GoPiece dgp) {
                                col = flip(dgp.getColour()); // flipped for scoring
                            } else if (pce instanceof GoPiece gp) {
                                col = gp.getColour();
                            }

                            if (col != null) bordering.add(col);
                        }
                    }
                }

                // Award territory only if fully enclosed by a single color and not touching edge
                if (!touchesEdge && bordering.size() == 1) {
                    PieceColour owner = bordering.iterator().next();
                    if (owner == PieceColour.BLACK) black += region.size();
                    else white += region.size();
                }
            }
        }

        return new int[]{black, white};
    }

    /**
     * Compute a map of empty positions that are awarded as territory to a single colour.
     */
    public static Map<Position, PieceColour> computeTerritoryMap(Board board, Set<Position> deadStones) {
        Map<Position, PieceColour> territory = new HashMap<>();
        if (board == null) return territory;
        if (deadStones == null) deadStones = Collections.emptySet();

        int rows = board.getRows();
        int cols = board.getColumns();
        boolean[][] visited = new boolean[rows][cols];
        int[][] deltas = {{-1,0},{1,0},{0,-1},{0,1}};

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Position pos = new Position(r, c);
                BoardCell cell = board.getCell(pos);
                if (cell == null || !cell.isEmpty() || visited[r][c] || deadStones.contains(pos)) {
                    visited[r][c] = true;
                    continue;
                }

                Queue<Position> queue = new LinkedList<>();
                List<Position> region = new ArrayList<>();
                EnumSet<PieceColour> bordering = EnumSet.noneOf(PieceColour.class);
                boolean touchesEdge = false;

                queue.add(pos);
                visited[r][c] = true;

                while (!queue.isEmpty()) {
                    Position p = queue.poll();
                    region.add(p);
                    int pr = p.getRow();
                    int pc = p.getColumn();

                    for (int[] d : deltas) {
                        int nr = pr + d[0];
                        int nc = pc + d[1];

                        if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) {
                            touchesEdge = true;
                            continue;
                        }
                        if (visited[nr][nc]) continue;

                        Position np = new Position(nr, nc);
                        BoardCell neighbor = board.getCell(np);
                        if (neighbor == null) {
                            visited[nr][nc] = true;
                            continue;
                        }

                        if (neighbor.isEmpty() && !deadStones.contains(np)) {
                            visited[nr][nc] = true;
                            queue.add(np);
                        } else {
                            Piece pce = neighbor.getPiece();
                            PieceColour col = null;

                            if (deadStones.contains(np) && pce instanceof GoPiece dgp) {
                                col = flip(dgp.getColour());
                            } else if (pce instanceof GoPiece gp) {
                                col = gp.getColour();
                            }

                            if (col != null) bordering.add(col);
                        }
                    }
                }

                if (!touchesEdge && bordering.size() == 1) {
                    PieceColour owner = bordering.iterator().next();
                    for (Position p : region) {
                        territory.put(p, owner);
                    }
                }
            }
        }

        return territory;
    }

    private static PieceColour flip(PieceColour c) {
        if (c == PieceColour.BLACK) return PieceColour.WHITE;
        if (c == PieceColour.WHITE) return PieceColour.BLACK;
        return null;
    }
}