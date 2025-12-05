package games.go;

import core_logic.Board;
import core_logic.BoardCell;
import core_logic.Piece;
import core_logic.Position;
import games.PieceColour;

import java.util.*;

public class TerritoryCalculator {

    /**
     * computes the territory counts for Black and White
     * @param board the current board state
     * @param deadPositions a set of positions containing stones marked as dead (should be treated as empty)
     * @return int[] where index 0 is Black's territory, index 1 is White's territory
     */
    public static int[] computeTerritory(Board board, Set<Position> deadPositions) {
        Map<Position, PieceColour> territoryMap = computeTerritoryMap(board, deadPositions);

        int blackTerritory = 0;
        int whiteTerritory = 0;

        for (PieceColour owner : territoryMap.values()) {
            if (owner == PieceColour.BLACK) {
                blackTerritory++;
            } else if (owner == PieceColour.WHITE) {
                whiteTerritory++;
            }
        }

        return new int[]{blackTerritory, whiteTerritory};
    }

    /**
     * flood-fill analysis to determine ownership of every empty point
     * useful for UI or Console display to show which "dots" belong to whom
     */
    public static Map<Position, PieceColour> computeTerritoryMap(Board board, Set<Position> deadPositions) {
        Map<Position, PieceColour> resultMap = new HashMap<>();

        if (board == null) return resultMap;

        int rows = board.getRows();
        int cols = board.getColumns();
        boolean[][] visited = new boolean[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (visited[r][c]) continue;

                Position p = new Position(r, c);

                // If the spot is effectively empty (is null, has no piece, or piece is marked dead)
                if (isEffectiveEmpty(board, p, deadPositions)) {
                    analyzeRegion(board, p, visited, deadPositions, resultMap);
                }
            }
        }
        return resultMap;
    }

    /**
     * flood-fill from the start position to analyze the entire empty region
     * @param board the game board
     * @param start the starting position of the empty region
     * @param visited tracks which positions have been processed
     * @param deadPositions positions marked as dead stones
     * @param resultMap the map to populate with territory ownership results
     */
    private static void analyzeRegion(Board board, Position start, boolean[][] visited,
                                      Set<Position> deadPositions,
                                      Map<Position, PieceColour> resultMap) {

        List<Position> regionPoints = new ArrayList<>();
        Set<PieceColour> borderingColors = new HashSet<>();
        Queue<Position> queue = new LinkedList<>();

        queue.add(start);
        visited[start.getRow()][start.getColumn()] = true;

        int rows = board.getRows();
        int cols = board.getColumns();
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        //breadth first search to explore the entire region
        while (!queue.isEmpty()) {
            Position current = queue.poll();
            regionPoints.add(current);

            int r = current.getRow();
            int c = current.getColumn();

            //check neighbors
            for (int[] d : directions) {
                int nr = r + d[0];
                int nc = c + d[1];

                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) {
                    Position neighborPos = new Position(nr, nc);

                    if (visited[nr][nc]) continue;

                    //if neighbor is effectively empty, include it in the region
                    if (isEffectiveEmpty(board, neighborPos, deadPositions)) {
                        //include this empty spot in the current region
                        visited[nr][nc] = true;
                        queue.add(neighborPos);
                    } else {
                        //it's a stone (that isn't dead). Check its color.
                        Piece p = board.getCell(neighborPos).getPiece();
                        if (p instanceof GoPiece gp) {
                            borderingColors.add(gp.getColour());
                        }
                    }
                }
            }
        }

        if (borderingColors.size() == 1) {
            PieceColour owner = borderingColors.iterator().next();
            for (Position p : regionPoints) {
                resultMap.put(p, owner);
            }
        }
    }

    /**
     * helper to check if a spot acts as "empty" for territory calculations
     * it is empty if the cell is null, the piece is null, OR the piece is in the deadPositions set
     */
    private static boolean isEffectiveEmpty(Board board, Position p, Set<Position> deadPositions) {
        //treat positions marked as 'dead' as empty space for territory calculation
        if (deadPositions != null && deadPositions.contains(p)) {
            return true;
        }

        BoardCell cell = board.getCell(p);
        return cell == null || cell.isEmpty();
    }
}