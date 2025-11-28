package games.go;

import core_logic.*;
import network.GameSession;

import java.util.ArrayList;
import games.PieceColour;

public class Go implements Game {
    // Fields
    private final ArrayList<GoPiece> capturedPieces;
    private Board board;

    // Pass tracking (simple): if both players pass consecutively, the game ends
    private int consecutivePasses = 0;
    private Player lastPasser = null;

    // Constructor
    public Go(Board board) {
        this.board = board;
        this.capturedPieces = new ArrayList<>();
        this.consecutivePasses = 0;
        this.lastPasser = null;
    }

    // Interface Methods
    @Override
    public GameSession startGame() {
        return null;
    }
    @Override
    public void endGame() {
        //if no more space to move on the board or if both players pass their turn
        calculateTerritory();
        calculatePiecesCaught();
        calculatePiecesCaptured();
    }
    @Override
    public void displayBoard() {
        // Console/text representation of the board
        if (board == null) {
            System.out.println("Board not initialized.");
            return;
        }

        int rows = board.getRows();
        int cols = board.getColumns();
        BoardCell[][] grid = board.getBoard();

        // Column labels (A, B, C, ...)
        System.out.print("   ");
        for (int c = 0; c < cols; c++) {
            char label = (c < 26) ? (char)('A' + c) : '?';
            System.out.print(" " + label);
        }
        System.out.println();

        // Rows
        for (int r = 0; r < rows; r++) {
            System.out.printf("%2d ", r + 1);
            for (int c = 0; c < cols; c++) {
                BoardCell cell = null;
                if (grid != null && grid.length > r && grid[r] != null && grid[r].length > c) {
                    cell = grid[r][c];
                }

                Piece piece = (cell != null) ? cell.getPiece() : null;
                String symbol = "."; // empty
                if (piece instanceof GoPiece gp) {
                    if (gp.getColour() == PieceColour.BLACK) {
                        symbol = "●"; // black stone
                    } else if (gp.getColour() == PieceColour.WHITE) {
                        symbol = "○"; // white stone
                    }
                }
                System.out.print(" " + symbol);
            }
            System.out.println();
        }
    }
    @Override
    public void initializeBoard() {
        // use 13x13 board for now
        this.board = new Board(13, 13);
    }
    @Override
    public boolean updateBoard(Move move) {
        // Place a stone at move.to, detect captures, and prevent suicide.
        if (this.board == null || move == null) return false;

        Position to = move.getTo();
        if (to == null) return false;

        BoardCell target = board.getCell(to);
        if (target == null) return false; // out of bounds
        if (!target.isEmpty()) return false; // cannot place on occupied cell

        Piece pm = move.getPieceMoved();
        if (!(pm instanceof GoPiece)) {
            // Require the Move to carry a GoPiece to determine colour.
            return false;
        }
        PieceColour colour = ((GoPiece) pm).getColour();

        // Place the stone provisionally
        GoPiece placed = new GoPiece(colour);
        target.setPiece(placed);

        boolean anyCaptures = false;
        // Check four neighbors for opponent groups that have zero liberties
        int[][] deltas = {{-1,0},{1,0},{0,-1},{0,1}};
        for (int[] d : deltas) {
            int nr = to.getRow() + d[0];
            int nc = to.getColumn() + d[1];
            Position neighborPos = new Position(nr, nc);
            BoardCell neighborCell = board.getCell(neighborPos);
            if (neighborCell == null) continue;
            Piece neighborPiece = neighborCell.getPiece();
            if (neighborPiece instanceof GoPiece ngp) {
                if (ngp.getColour() != colour) {
                    ArrayList<Position> group = collectGroup(neighborPos);
                    int liberties = countLiberties(group);
                    if (liberties == 0) {
                        removeGroup(group);
                        anyCaptures = true;
                    }
                }
            }
        }

        // After removing opponent groups, check if our placed group has liberties
        ArrayList<Position> ourGroup = collectGroup(to);
        int ourLiberties = countLiberties(ourGroup);
        if (ourLiberties == 0 && !anyCaptures) {
            // Suicide move: revert placement and reject
            target.setPiece(null);
            return false;
        }

        // Move accepted; reset pass tracking
        this.consecutivePasses = 0;
        this.lastPasser = null;
        return true;
    }
    @Override
    public boolean isValidMove(Move move) {
        if (this.board == null || move == null) return false;
        Position to = move.getTo();
        if (to == null) return false;
        BoardCell target = board.getCell(to);
        if (target == null) return false;
        if (!target.isEmpty()) return false;
        Piece pm = move.getPieceMoved();
        if (!(pm instanceof GoPiece)) return false;
        // Additional rules (ko, superko) not implemented.
        return true;
    }
    @Override
    public Player checkWinner() {
        // Go scoring is performed after the game ends; leave as a stub for now.
        return null;
    }
    @Override
    public boolean validateMove(Move move) {
        return isValidMove(move);
    }

    // Go Methods
    //creates a default game with a standard 13x13 go board to be used in GameLibrary
    public static Go createDefaultGame() {
        Board defaultBoard = new Board(13, 13);
        return new Go(defaultBoard);
    }
    public void passTurn(Player player) {
        if (player == null) return;
        if (player.equals(this.lastPasser)) {
            this.consecutivePasses++;
        } else {
            this.consecutivePasses = 1;
        }
        this.lastPasser = player;

        //if both players have passed consecutively, end the game
        if (this.consecutivePasses >= 2) {
            endGame();
        }
    }

    //simple accessor for captured pieces (may be populated by future logic)
    public ArrayList<GoPiece> getCapturedPieces() {
        return capturedPieces;
    }

    public void calculateTerritory() {
        //calculate territory logic for each player after game ends
        //if no more moves can be made, then the game will calculate territory
        //or should it be calculated when both players plays turns
    }
    public void calculatePiecesCaptured() {
        //calculate captured pieces for each player after game ends
        //if player surrounds opponent's pieces, those pieces are captured
    }

    //backwards-compatible helper used earlier -- kept for API parity with previous edit
    private void calculatePiecesCaught() {
        //no-op alias for now
    }

    // --- Helper methods for group/liberty capture detection ---
    private ArrayList<Position> collectGroup(Position start) {
        ArrayList<Position> group = new ArrayList<>();
        if (start == null) return group;
        BoardCell startCell = board.getCell(start);
        if (startCell == null) return group;
        Piece startPiece = startCell.getPiece();
        if (!(startPiece instanceof GoPiece)) return group;
        PieceColour colour = ((GoPiece) startPiece).getColour();

        int rows = board.getRows();
        int cols = board.getColumns();
        boolean[][] visited = new boolean[rows][cols];
        ArrayList<Position> stack = new ArrayList<>();
        stack.add(start);
        visited[start.getRow()][start.getColumn()] = true;

        while (!stack.isEmpty()) {
            Position p = stack.remove(stack.size()-1);
            group.add(p);
            int r = p.getRow();
            int c = p.getColumn();
            int[][] deltas = {{-1,0},{1,0},{0,-1},{0,1}};
            for (int[] d : deltas) {
                int nr = r + d[0];
                int nc = c + d[1];
                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;
                if (visited[nr][nc]) continue;
                Position np = new Position(nr, nc);
                BoardCell ncCell = board.getCell(np);
                if (ncCell == null) continue;
                Piece npiece = ncCell.getPiece();
                if (npiece instanceof GoPiece ngp && ngp.getColour() == colour) {
                    visited[nr][nc] = true;
                    stack.add(np);
                }
            }
        }
        return group;
    }

    private int countLiberties(ArrayList<Position> group) {
        if (group == null || group.isEmpty()) return 0;
        int rows = board.getRows();
        int cols = board.getColumns();
        boolean[][] counted = new boolean[rows][cols];
        int liberties = 0;
        int[][] deltas = {{-1,0},{1,0},{0,-1},{0,1}};
        for (Position p : group) {
            int r = p.getRow();
            int c = p.getColumn();
            for (int[] d : deltas) {
                int nr = r + d[0];
                int nc = c + d[1];
                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;
                if (counted[nr][nc]) continue;
                Position np = new Position(nr, nc);
                BoardCell ncCell = board.getCell(np);
                if (ncCell == null) continue;
                if (ncCell.isEmpty()) {
                    liberties++;
                    counted[nr][nc] = true;
                }
            }
        }
        return liberties;
    }

    private void removeGroup(ArrayList<Position> group) {
        for (Position p : group) {
            BoardCell cell = board.getCell(p);
            if (cell == null) continue;
            Piece piece = cell.getPiece();
            if (piece instanceof GoPiece gp) {
                capturedPieces.add(gp);
            }
            cell.setPiece(null);
        }
    }
}
