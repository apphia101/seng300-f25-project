package games.go;

import core_logic.*;
import network.GameSession;
import games.PieceColour;

import java.lang.reflect.Constructor;
import java.util.*;

public class Go implements Game {
    // Fields
    private final ArrayList<GoPiece> capturedPieces;
    private Board board;
    private Position lastMovePosition = null;
    private ArrayList<Position> lastCapturedPositions = new ArrayList<>();

    public interface BoardChangeListener {
        void onBoardChanged(Go game);
    }
    private final List<BoardChangeListener> listeners = new ArrayList<>();

    public Board getBoard() {
        return board;
    }

    //last-computed scoring values so when game ends/whole board is populated and scored :P
    private int lastBlackTerritory = 0;
    private int lastWhiteTerritory = 0;
    private int lastBlackCaptured = 0;
    private int lastWhiteCaptured = 0;
    private GoScore lastScore = null;

    //pass tracking (simple): if both players pass consecutively, the game ends
    private final PassTracker passTracker; //replaces manual consecutivePasses/lastPasser

    // Constructor
    public Go() {
        this.board = board;
        this.capturedPieces = new ArrayList<>();
        this.passTracker = new PassTracker();
    }

    // Interface Methods
    @Override
    public GameSession startGame() {
        //initialize basic game state and notify UI; attempt to create a GameSession if available.
        initializeBoard();

        Class<?> gsClass = GameSession.class;
        try {
            //try constructor(Game)
            try {
                Constructor<?> constructor = gsClass.getConstructor(Game.class);
                Object gsObj = constructor.newInstance(this);
                if (gsObj instanceof GameSession) return (GameSession) gsObj;
            } catch (NoSuchMethodException ignored) {}

            //try constructor(Board)
            try {
                Constructor<?> constructor = gsClass.getConstructor(Board.class);
                Object gsObj = constructor.newInstance(this.board);
                if (gsObj instanceof GameSession) return (GameSession) gsObj;
            } catch (NoSuchMethodException ignored) {}

            //try default constructor
            try {
                Constructor<?> constructor = gsClass.getConstructor();
                Object gsObj = constructor.newInstance();
                if (gsObj instanceof GameSession) return (GameSession) gsObj;
            } catch (NoSuchMethodException ignored) {}

            //if GameSession is an interface, return a no-op proxy to allow UI usage without a concrete implementation
            if (gsClass.isInterface()) {
                Object proxy = java.lang.reflect.Proxy.newProxyInstance(
                        gsClass.getClassLoader(),
                        new Class[]{gsClass},
                        (proxyObj, method, args) -> {
                            Class<?> ret = method.getReturnType();
                            if (ret == void.class) return null;
                            if (ret.isPrimitive()) {
                                if (ret == boolean.class) return false;
                                if (ret == byte.class || ret == short.class || ret == int.class || ret == long.class) return 0;
                                if (ret == float.class || ret == double.class) return 0.0;
                                if (ret == char.class) return '\0';
                            }
                            return null;
                        }
                );
                return (GameSession) proxy;
            }
        } catch (Exception e) {
            System.err.println("Warning: could not instantiate GameSession: " + e.getMessage());
        }

        return null;
    }

    /**
     * ends the game, computes final scoring, and displays the result
     */
    @Override
    public void endGame() {
        //compute final scoring when game ends
        markDeadGroups();
        for (Position p : deadGroups) {
            BoardCell cell = board.getCell(p);
            if (cell != null) cell.setPiece(null);
        }
        calculatePiecesCaptured();
        calculateTerritory();

        //count stones remaining on board
        int[] stones = countStonesOnBoard();
        int blackStones = stones[0];
        int whiteStones = stones[1];

        //build final score
        lastScore = new GoScore(lastBlackTerritory, lastWhiteTerritory, lastBlackCaptured, lastWhiteCaptured, blackStones, whiteStones);

        displayTerritory();

        //print a summary for now (UI/controller can query getLastScore())
        System.out.println("Game ended. Score: " + lastScore);
    }

    /**
     * displays the board with territory markings
     */
    public void displayTerritory() {
        if (board == null) {
            System.out.println("Board not initialized.");
            return;
        }

        Set<Position> deadPositions = new HashSet<>(deadGroups);
        Map<Position, PieceColour> territoryMap = TerritoryCalculator.computeTerritoryMap(board, deadPositions);

        int rows = board.getRows();
        int cols = board.getColumns();
        BoardCell[][] grid = board.getBoard();

        // column labels
        System.out.print("   ");
        for (int c = 0; c < cols; c++) {
            char label = (c < 26) ? (char)('A' + c) : '?';
            System.out.print(" " + label);
        }
        System.out.println();
        for (int r = 0; r < rows; r++) {
            System.out.printf("%2d ", r + 1);
            for (int c = 0; c < cols; c++) {
                Position pos = new Position(r, c);
                BoardCell cell = (grid != null && grid.length > r && grid[r] != null && grid[r].length > c) ? grid[r][c] : null;
                Piece piece = (cell != null) ? cell.getPiece() : null;

                String symbol = "."; // default neutral empty

                if (deadGroups.contains(pos)) {
                    symbol = "x";
                } else if (piece instanceof GoPiece gp) {
                    symbol = (gp.getColour() == PieceColour.WHITE) ? "●" : "○";
                } else if (territoryMap.containsKey(pos)) {
                    PieceColour owner = territoryMap.get(pos);
                    symbol = (owner == PieceColour.WHITE) ? "●" : "○";
                }

                System.out.print(" " + symbol);
            }
            System.out.println();
        }

        // summary line for territories (use last computed values)
        System.out.println("Territory - BLACK: " + lastBlackTerritory + " WHITE: " + lastWhiteTerritory);
    }

    /**
     * displays the current board state in the console
     */
    @Override
    public void displayBoard() {
        if (board == null) {
            System.out.println("Board not initialized.");
            return;
        }

        int rows = board.getRows();
        int cols = board.getColumns();
        BoardCell[][] grid = board.getBoard();

        //column labels
        System.out.print("   ");
        for (int c = 0; c < cols; c++) {
            char label = (c < 26) ? (char)('A' + c) : '?';
            System.out.print(" " + label);
        }
        System.out.println();

        //rows
        for (int r = 0; r < rows; r++) {
            System.out.printf("%2d ", r + 1);
            for (int c = 0; c < cols; c++) {
                BoardCell cell = (grid != null && grid.length > r && grid[r] != null && grid[r].length > c) ? grid[r][c] : null;
                Piece piece = (cell != null) ? cell.getPiece() : null;
                Position pos = new Position(r, c);

                String symbol = "."; // empty by default

                if (deadGroups.contains(pos)) {
                    symbol = "x"; // dead stone
                } else if (piece instanceof GoPiece gp) {
                    // NOTE: white should be displayed as "●" and black as "○" (swapped from previous mapping)
                    symbol = (gp.getColour() == PieceColour.WHITE) ? "●" : "○";
                }

                System.out.print(" " + symbol);
            }
            System.out.println();
        }
    }

    /**
     * initializes the board to a standard starting position for Go
     */
    @Override
    public void initializeBoard() {
        //use 19x19 board for now
        this.board = new Board(19, 19);
        this.capturedPieces.clear();
        this.passTracker.reset();
        this.lastScore = null;
    }

    //ko rule tracking
    private Position koBanPosition = null;

    /**
     * updates the board state based on the provided move, applying Go rules including captures and Ko
     * @param move what move the player is going to make
     * @return true if the move was successful, false otherwise
     */
    @Override
    public boolean updateBoard(Move move) {
        if (!isValidMove(move)) return false;

        Position to = move.getTo();

        //if this spot is currently banned due to Ko, reject the move
        if (koBanPosition != null && to.equals(koBanPosition)) {
            return false;
        }

        BoardCell target = board.getCell(to);
        GoPiece pm = (GoPiece) move.getPieceMoved();
        PieceColour colour = pm.getColour();

        //place stone provisionally
        GoPiece placed = new GoPiece(colour);
        target.setPiece(placed);

        boolean anyCaptures = false;
        ArrayList<Position> capturedThisMove = new ArrayList<>();
        int[][] deltas = {{-1,0},{1,0},{0,-1},{0,1}};

        //check neighbors for opponent captures
        for (int[] d : deltas) {
            int nr = to.getRow() + d[0];
            int nc = to.getColumn() + d[1];
            Position neighborPos = new Position(nr, nc);
            BoardCell neighborCell = board.getCell(neighborPos);
            if (neighborCell == null) continue;

            Piece neighborPiece = neighborCell.getPiece();
            if (neighborPiece instanceof GoPiece ngp && ngp.getColour() != colour) {
                ArrayList<Position> group = collectGroup(neighborPos);
                int liberties = countLiberties(group);
                if (liberties == 0) {
                    removeGroup(group);
                    capturedThisMove.addAll(group);
                    anyCaptures = true;
                }
            }
        }

        //check if own group is dead (Suicide Rule)
        ArrayList<Position> ourGroup = collectGroup(to);
        int ourLiberties = countLiberties(ourGroup);
        if (ourLiberties == 0 && !anyCaptures) {
            target.setPiece(null); // Revert move
            return false;
        }

        // a Ko ban happens if:
        // 1. Exactly one stone was captured
        // 2. The capturing stone (the one we just placed) has exactly 0 liberties *ignoring the capture* (wait, no)
        // Standard Simple Ko: If we captured 1 stone, and our stone ends up with 1 liberty (the spot we just made empty),
        // then the opponent cannot play back in that empty spot immediately.

        koBanPosition = null; //reset by default
        if (capturedThisMove.size() == 1 && ourGroup.size() == 1 && ourLiberties == 1) {
            //this is a Ko situation. The spot we just captured is banned for the next turn.
            koBanPosition = capturedThisMove.get(0);
        }

        //automatic dead group detection (cleanup)
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getColumns(); c++) {
                Position pos = new Position(r,c);
                BoardCell cell = board.getCell(pos);
                if (cell == null || cell.isEmpty()) continue;
                Piece piece = cell.getPiece();
                if (!(piece instanceof GoPiece)) continue;

                ArrayList<Position> group = collectGroup(pos);
                if (countLiberties(group) == 0) {
                    removeGroup(group);
                    if (!capturedThisMove.containsAll(group)) {
                        capturedThisMove.addAll(group);
                    }
                }
            }
        }

        //finalize
        calculatePiecesCaptured();
        calculateTerritory();
        markDeadGroups();
        this.passTracker.reset();

        //update generic history
        lastMovePosition = to;
        lastCapturedPositions = capturedThisMove;

        return true;
    }

    /**
     * validates whether the provided move is legal according to Go rules
     * @param move the move to validate
     * @return true if the move is valid, false otherwise
     */
    @Override
    public boolean isValidMove(Move move) {
        if (this.board == null || move == null) return false;
        Position to = move.getTo();
        if (to == null) return false;
        BoardCell target = board.getCell(to);
        if (target == null) return false;
        if (!target.isEmpty()) return false;
        Piece pm = move.getPieceMoved();
        return pm instanceof GoPiece;
        //additional rules (ko, superko) not implemented.
    }

    /**
     * checks for a winner based on the last computed score
     * @return the winning player, or null if no winner yet
     */
    @Override
    public Player checkWinner() {
        //return winner by lastScore if available
        if (lastScore == null) return null;
        PieceColour winner = lastScore.getWinner();
        return null; //for now, player objects are not mapped to colours here
    }
    @Override
    public boolean validateMove(Move move) {
        return isValidMove(move);
    }

    // --- GO Methods ---

    /**
     * creates a default game with a standard 19x19 go board to be used in GameLibrary
     */
    public static Go createDefaultGame() {
        Go g = new Go();
        g.setBoard(new Board(19, 19));
        return g;
    }

    /**
     * handles a player passing their turn; if both players pass consecutively, the game ends
     * @param player the player who is passing their turn
     */
    public void passTurn(Player player) {
        if (player == null) return;
        boolean shouldEnd = this.passTracker.recordPass(player);
        if (shouldEnd) endGame();
    }

    /**
     * gets the list of captured pieces so far in the game
     * @return the list of captured Go pieces
     */
    public ArrayList<GoPiece> getCapturedPieces() {
        return capturedPieces;
    }

    /**
     * gets the last computed score after the game ends
     * @return the last computed Go score
     */
    public GoScore getLastScore() { return lastScore; }


    /**
     * calculates the territory controlled by each player, excluding dead groups
     */
    public void calculateTerritory() {
        Set<Position> deadPositions = new HashSet<>(deadGroups);
        int[] t = TerritoryCalculator.computeTerritory(this.board, deadPositions);
        this.lastBlackTerritory = t[0];
        this.lastWhiteTerritory = t[1];
    }

    /**
     * calculates the number of pieces captured by each player, including dead stones
     */
    public void calculatePiecesCaptured() {
        int[] c = CapturedPiecesCounter.countCaptured(this.capturedPieces);
        int black = c[0];
        int white = c[1];

        //count actual captured stones stored in capturedPieces
        for (GoPiece gp : this.capturedPieces) {
            if (gp == null) continue;
            if (gp.getColour() == PieceColour.BLACK) white++;
            else if (gp.getColour() == PieceColour.WHITE) black++;
        }
        //add dead stones as captured
        for (PieceColour colour : deadGroupColours) {
            if (colour == PieceColour.BLACK) white++;
            else if (colour == PieceColour.WHITE) black++;
        }

        this.lastBlackCaptured = black;
        this.lastWhiteCaptured = white;
    }

    // --- Helper methods for group/liberty capture detection ---

    /**
     * collects all connected stones of the same colour starting from the given position
     * @param start the starting position
     * @return a list of positions representing the connected group
     */
    private ArrayList<Position> collectGroup(Position start) {
        //breadth-first search to collect all connected stones of the same colour
        ArrayList<Position> group = new ArrayList<>();
        if (start == null) return group;
        BoardCell startCell = board.getCell(start);
        if (startCell == null) return group;
        Piece startPiece = startCell.getPiece();
        if (!(startPiece instanceof GoPiece)) return group;
        PieceColour colour = ((GoPiece) startPiece).getColour();

        //uses BFS
        int rows = board.getRows();
        int cols = board.getColumns();
        boolean[][] visited = new boolean[rows][cols];
        ArrayList<Position> stack = new ArrayList<>();
        stack.add(start);
        visited[start.getRow()][start.getColumn()] = true;

        //explore the group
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

    /**
     * counts the number of liberties, which are the empty adjacent points, for a given group of stones.
     * @param group the group of positions representing the stones
     * @return the count of liberties
     */
    private int countLiberties(ArrayList<Position> group) {
        if (group == null || group.isEmpty()) return 0;
        int rows = board.getRows();
        int cols = board.getColumns();
        boolean[][] counted = new boolean[rows][cols];
        int liberties = 0;
        int[][] deltas = {{-1,0},{1,0},{0,-1},{0,1}};
        for (Position p : group) { //for each stone in the group, check neighbors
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

    /**
     * removes a group of stones from the board and adds them to the captured pieces list
     * @param group the group of positions representing the stones to remove
     */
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

    /**
     * count existing stones on board: black, white
     * @return an array [blackCount, whiteCount]
     */
    private int[] countStonesOnBoard() {
        int black = 0;
        int white = 0;
        if (board == null) return new int[]{0,0};
        BoardCell[][] grid = board.getBoard();
        int rows = board.getRows();
        int cols = board.getColumns();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                BoardCell cell = grid[r][c];
                if (cell == null) continue;
                Piece piece = cell.getPiece();
                if (piece instanceof GoPiece gp) {
                    if (gp.getColour() == PieceColour.BLACK) black++;
                    else if (gp.getColour() == PieceColour.WHITE) white++;
                }
            }
        }
        return new int[]{black, white};
    }

    // --- Dead group detection ---

    private final ArrayList<Position> deadGroups = new ArrayList<>();
    private final ArrayList<PieceColour> deadGroupColours = new ArrayList<>();

    /**
     * marks dead groups on the board by scanning all stones and checking for groups with zero liberties
     */
    private void markDeadGroups() {
        deadGroups.clear();
        deadGroupColours.clear();

        //scan entire board for dead groups
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getColumns(); c++) {
                Position pos = new Position(r, c);
                BoardCell cell = board.getCell(pos);
                if (cell == null || cell.isEmpty()) continue;

                Piece piece = cell.getPiece();
                if (!(piece instanceof GoPiece)) continue;

                ArrayList<Position> group = collectGroup(pos);
                if (countLiberties(group) == 0) {
                    for (Position p : group) {
                        if (!deadGroups.contains(p)) {
                            deadGroups.add(p);
                            deadGroupColours.add(((GoPiece) board.getCell(p).getPiece()).getColour());
                        }
                    }
                }
            }
        }
    }

    // --- Setters ---
    public void setBoard(Board board) {
        this.board = board;
    }

    // --- Getters ---
    public int getLastBlackTerritory() {
        return lastBlackTerritory;
    }

    public int getLastWhiteTerritory() {
        return lastWhiteTerritory;
    }

}
