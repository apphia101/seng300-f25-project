package core_logic;

import auth.AuthenticationSystem;
import games.PieceColour;
import games.chess.Chess;
import games.chess.ChessPiece;
import games.go.Go;
import games.go.GoPiece;
//import games.tictactoe.TicTacToe;
import games.tictactoe.TicTacToePiece;
import games.tictactoe.TicTacToeSymbol;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import leaderboard.Leaderboard;
import leaderboard.MatchmakingSystem;
import network.Client;
import network.ClientState;
import network.Database;
import network.GameServer;
import network.GameSession;
import Controllers.*;
import java.util.ArrayList;
import java.util.Scanner;

import static network.ClientState.RESULTS;
import static network.ClientState.WAITING;

public class Main extends Application {

    public void start(Stage primaryStage) throws Exception {
        GameServer.getInstance();
        Database.getInstance();
        AuthenticationSystem.getInstance();
        MatchmakingSystem.getInstance();
        Leaderboard.getInstance();

        Parent root = FXMLLoader.load(getClass().getResource("MainMenu.fxml")); //STUB HERE, @ADAM Please implement this

        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }

    public static void main(String[] args){
        launch(args);
    }


}








//public class Main {
//
//    // ---- simple opponent-move generators for each game ----
//
//    private static boolean opponentMoveChess(GameSession session, Player opponent) {
//        Game g = session.getCanonState();
//        if (!(g instanceof Chess c)) return false;
//        Board board = c.getBoard();
//        // brute-force: try every (from -> to) until a legal move is found and applied
//        for (int r = 0; r < 8; r++) {
//            for (int cCol = 0; cCol < 8; cCol++) {
//                Position from = new Position(r, cCol);
//                BoardCell fromCell = board.getCell(from);
//                if (fromCell == null || fromCell.isEmpty()) continue;
//                Piece p = fromCell.getPiece();
//                if (!(p instanceof ChessPiece cp)) continue;
//                // assume opponent controls BLACK; skip WHITE pieces
//                if (cp.getColour() != PieceColour.BLACK) continue;
//                for (int tr = 0; tr < 8; tr++) {
//                    for (int tc = 0; tc < 8; tc++) {
//                        Position to = new Position(tr, tc);
//                        Move m = new Move(from, to, null);
//                        if (session.applyMove(opponent, m)) {
//                            System.out.printf("Opponent moved from (%d,%d) to (%d,%d)%n", r, cCol, tr, tc);
//                            return true;
//                        }
//                    }
//                }
//            }
//        }
//        return false;
//    }
//
//    private static boolean opponentMoveGo(GameSession session, Player opponent) {
//        Game g = session.getCanonState();
//        if (!(g instanceof Go go)) return false;
//        Board board = go.getBoard();
//        // place WHITE on first empty intersection found
//        for (int r = 0; r < board.getRows(); r++) {
//            for (int c = 0; c < board.getColumns(); c++) {
//                Position to = new Position(r, c);
//                BoardCell cell = board.getCell(to);
//                if (cell != null && cell.isEmpty()) {
//                    Move m = new Move(null, to, new GoPiece(PieceColour.WHITE));
//                    if (session.applyMove(opponent, m)) {
//                        System.out.printf("Opponent placed WHITE at (%d,%d)%n", r, c);
//                        return true;
//                    }
//                }
//            }
//        }
//        return false;
//    }
//
//    // ---- CLI helpers ----
//
//    private static int readInt(Scanner sc, String prompt, int min, int max) {
//        while (true) {
//            System.out.print(prompt);
//            String s = sc.nextLine().trim();
//            try {
//                int v = Integer.parseInt(s);
//                if (v < min || v > max) {
//                    System.out.printf("Enter a number in [%d..%d].%n", min, max);
//                    continue;
//                }
//                return v;
//            } catch (Exception e) {
//                System.out.println("Enter a valid integer.");
//            }
//        }
//    }
//
//    public static void main(String[] args) {
//        Scanner sc = new Scanner(System.in);
//        GameServer server = GameServer.getInstance();
//        Database db = Database.getInstance();
//
//        // ----- AUTH LOOP -----
//        Player currentUser = null;
//        Client currentClient = null;
//        while (true) {
//            System.out.println("Welcome! Type 'login' or 'register':");
//            String action = sc.nextLine().trim().toLowerCase();
//
//            if ("register".equals(action)) {
//                System.out.print("Enter new username: ");
//                String username = sc.nextLine().trim();
//                System.out.print("Enter new password: ");
//                String password = sc.nextLine().trim();
//
//                // Use AuthenticationSystem directly (GameServer.registerPlayer has a recursion bug)
//                Player registered = (Player) AuthenticationSystem.getInstance().registerUser(username, password);
//                if (registered == null) {
//                    System.out.println("Registration failed.");
//                    continue;
//                }
//                db.addPlayerData(registered);
//                System.out.println("Registration successful. Proceeding to login.");
//                action = "login";
//            }
//
//            if ("login".equals(action)) {
//                System.out.print("Username: ");
//                String username = sc.nextLine().trim();
//                System.out.print("Password: ");
//                String password = sc.nextLine().trim();
//
//                if (!server.authenticate(username, password)) {
//                    System.out.println("Invalid credentials. Try again.");
//                    continue;
//                }
//
//                // Create Player with a random id, persist, and connect client
//                int playerId = (int) (Math.random() * 90000) + 10000;
//                currentUser = new Player(playerId, username, password);
//                db.addPlayerData(currentUser);
//
//                currentClient = new Client(currentUser);
//                currentClient.connectToServer();
//                currentClient.setState(ClientState.HOME);
//
//                System.out.println("Login successful. Welcome, " + username + ".");
//                break;
//            }
//
//            System.out.println("Invalid option.");
//        }
//
//        // ----- OPPONENT (MATCHMAKING STUB) -----
//        Player opponent = new Player(1, "Opponent", "pass");
//        db.addPlayerData(opponent);
//        Client opponentClient = new Client(opponent);
//        opponentClient.connectToServer();
//
//        // ----- MAIN LOOP -----
//        boolean running = true;
//        GameSession activeSession = null;
//
//        while (running) {
//            ClientState state = currentClient.getState();
//
//            switch (state) {
//                case HOME: {
//                    System.out.println("\nHOME");
//                    System.out.println("1) Leaderboard");
//                    System.out.println("2) Start Game");
//                    System.out.println("3) Logout");
//                    int homeChoice = readInt(sc, "Select: ", 1, 3);
//                    if (homeChoice == 1) {
//                        currentClient.setState(ClientState.HOME_LEADERBOARD);
//                    } else if (homeChoice == 2) {
//                        currentClient.setState(ClientState.HOME_GAME);
//                    } else {
//                        System.out.println("Logging out.");
//                        currentClient.disconnectFromServer();
//                        running = false;
//                    }
//                    break;
//                }
//
//                case HOME_LEADERBOARD: {
//                    Leaderboard lb = Leaderboard.getInstance();
//                    ArrayList<Player> players = lb.getLeaderboardList();
//                    if (players.isEmpty()) {
//                        System.out.println("Leaderboard is empty.");
//                    } else {
//                        System.out.println("Top players (username : rating):");
//                        for (int i = 0; i < players.size(); i++) {
//                            Player p = players.get(i);
//                            System.out.printf("%2d. %s : %d%n", (i + 1), p.getUsername(), p.getSkillRating());
//                        }
//                    }
//                    System.out.println("1) Back to Home");
//                    readInt(sc, "Select: ", 1, 1);
//                    currentClient.setState(ClientState.HOME);
//                    break;
//                }
//
//                case HOME_GAME: {
//                    System.out.println("\nSelect game:");
//                    System.out.println("1) Chess");
//                    System.out.println("2) Go (19x19)");
//                    System.out.println("3) TicTacToe");
//                    System.out.println("4) Back");
//                    int choice = readInt(sc, "Select: ", 1, 4);
//
//                    Game selectedGame = null;
//                    if (choice == 1) selectedGame = new Chess();
//                    else if (choice == 2) selectedGame = new Go(new Board(19, 19));
////                    else if (choice == 3) selectedGame = new TicTacToe();
//                    else {
//                        currentClient.setState(ClientState.HOME);
//                        break;
//                    }
//
//                    selectedGame.initializeBoard();
//
//                    activeSession = server.createSession(currentUser, opponent, selectedGame);
//                    currentClient.joinSession(activeSession.getSessionId(), selectedGame);
//                    opponentClient.joinSession(activeSession.getSessionId(), selectedGame);
//
//                    currentClient.setState(ClientState.IN_GAME);
//                    opponentClient.setState(WAITING);
//
//                    System.out.printf("Session %d started.%n", activeSession.getSessionId());
//                    break;
//                }
//
//                case IN_GAME: {
//                    // show canonical board
//                    activeSession.getCanonState().displayBoard();
//
//                    // user's turn
//                    System.out.println("Your move. Type 'quit' to end game.");
//                    Game g = activeSession.getCanonState();
//                    boolean sent = false;
//
//                    // ----- read & send move for any supported game type -----
//                    if (g instanceof Chess) {
//                        System.out.print("Chess move (r1 c1 r2 c2): ");
//                        String line = sc.nextLine().trim();
//                        if ("quit".equalsIgnoreCase(line)) {
//                            currentClient.setState(RESULTS);
//                            break;
//                        }
//                        String[] parts = line.split("\\s+");
//                        if (parts.length == 4) {
//                            try {
//                                int r1 = Integer.parseInt(parts[0]), c1 = Integer.parseInt(parts[1]);
//                                int r2 = Integer.parseInt(parts[2]), c2 = Integer.parseInt(parts[3]);
//                                Move m = new Move(new Position(r1, c1), new Position(r2, c2), null);
//                                // send over network abstraction (do not assume boolean return)
//                                currentClient.sendMove(m);
//                                sent = true;
//                            } catch (Exception ignored) {
//                            }
//                        }
//                        if (!sent) System.out.println("Invalid format.");
//                    } else if (g instanceof Go) {
//                        // user plays BLACK by convention
//                        System.out.print("Go move (row col): ");
//                        String line = sc.nextLine().trim();
//                        if ("quit".equalsIgnoreCase(line)) {
//                            currentClient.setState(RESULTS);
//                            break;
//                        }
//                        String[] parts = line.split("\\s+");
//                        if (parts.length == 2) {
//                            try {
//                                int r = Integer.parseInt(parts[0]), c = Integer.parseInt(parts[1]);
//                                Move m = new Move(null, new Position(r, c), new GoPiece(PieceColour.BLACK));
//                                currentClient.sendMove(m);
//                                sent = true;
//                            } catch (Exception ignored) {
//                            }
//                        }
//                        if (!sent) System.out.println("Invalid format.");
////                    } else if (g instanceof TicTacToe) {
////                        // user plays X by convention
////                        System.out.print("TicTacToe move (row col): ");
////                        String line = sc.nextLine().trim();
////                        if ("quit".equalsIgnoreCase(line)) {
////                            currentClient.setState(ClientState.RESULTS);
////                            break;
////                        }
////                        String[] parts = line.split("\\s+");
////                        if (parts.length == 2) {
////                            try {
////                                int r = Integer.parseInt(parts[0]), c = Integer.parseInt(parts[1]);
////                                Move m = new Move(null,new Position(r, c), new TicTacToePiece(TicTacToeSymbol.X));
////                                currentClient.sendMove(m);
////                                sent = true;
////                            } catch (Exception ignored) {
////                            }
////                        }
////                        if (!sent) System.out.println("Invalid format.");
////                    }
//
//                        // ----- SYNC & POST-MOVE HANDLING (common for all games) -----
//                        // pull latest local state from server and show board
//                        currentClient.updateLocalGameState();
//                        activeSession.getCanonState().displayBoard();
//
//                        // if server flipped turn, simulate opponent move
//                        if (currentClient.getState() == WAITING && !activeSession.isFinished()) {
//                            boolean oppMoved = false;
//                            Game canon = activeSession.getCanonState();
//                            if (canon instanceof Chess) oppMoved = opponentMoveChess(activeSession, opponent);
//                            else if (canon instanceof Go) oppMoved = opponentMoveGo(activeSession, opponent);
////                    else if (canon instanceof TicTacToe) oppMoved = opponentMoveTicTacToe(activeSession, opponent);
//
//                            // update mirrors on both clients to reflect opponent action
//                            currentClient.updateLocalGameState();
//                            opponentClient.updateLocalGameState();
//
//                            // print board after opponent move (if any)
//                            activeSession.getCanonState().displayBoard();
//
//                            if (!oppMoved) {
//                                System.out.println("Opponent could not move. Ending game.");
//                                currentClient.setState(RESULTS);
//                            }
//                        }
//
//                        if (activeSession != null && activeSession.isFinished()) {
//                            currentClient.setState(RESULTS);
//                        }
//
//                        break;
//                    }
//
//                    // commented out WAITING/RESULTS UI to keep CLI focused; can be re-enabled when needed
////                case WAITING: {
////                    System.out.println("Waiting for opponent...");
////                    currentClient.updateLocalGameState();
////                    break;
////                }
////
////                case RESULTS: {
////                    Player winner = activeSession.getWinner();
////                    System.out.println("Game finished. Winner: " +
////                            (winner != null ? winner.getUsername() : "None/Draw"));
////                    System.out.println("1) Back to Home  2) Logout");
////                    int post = readInt(sc, "Select: ", 1, 2);
////                    if (post == 1) {
////                        currentClient.setState(ClientState.HOME);
////                    } else {
////                        currentClient.disconnectFromServer();
////                        running = false;
////                    }
////                    break;
////                }
////
////                default:
////                    currentClient.setState(ClientState.HOME);
//                }
//            }
//        }
//    }
//    }
