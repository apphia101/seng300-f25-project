package core_logic;
import auth.User;
import games.chess.Chess;
import games.go.Go;
import games.tictactoe.TicTacToe;
import leaderboard.*;
import network.Client;
import network.ClientState;
import network.GameServer;
import network.GameSession;

import java.util.*;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        GameServer server = GameServer.getInstance();

        // Clients
        // Client 1 is Player which we show in demo, Client 2 is OPP (default, for the Demo.)
        // If we want to achieve real multiplayer, we can just implement same logic as C1

        Player currentUser = null;
        Client currentClient = null;
        GameSession activeSession = null;


        boolean running = true;
        boolean gameStarted = false;
        boolean loggedIn = false;
        while (!loggedIn) {
            System.out.println("Welcome! Please login or register (login/register): ");
            String action = sc.nextLine().trim().toLowerCase();

            if (action.equals("register")) {
                System.out.print("Enter new username: ");
                String username = sc.nextLine().trim().toLowerCase();
                System.out.print("Enter new password: ");
                String password = sc.nextLine().trim().toLowerCase();

                currentUser = server.registerPlayer(username, password);
                if (currentUser != null) {
                    System.out.println("Registration successful. Please login to continue.");
                    // After registration, automatically jump to login
                    action = "login";
                } else {
                    System.out.println("Registration failed. Username may already exist or input invalid.");
                    continue;
                }
            }

            if (action.equals("login")) {
                System.out.print("Enter username: ");
                String username = sc.nextLine().trim().toLowerCase();
                System.out.print("Enter password: ");
                String password = sc.nextLine().trim().toLowerCase();

                if (server.authenticate(username, password)) {
                    // please fetch playerId from DB uWu
                    int playerId = 0; // stub // todo: FETCH ID FROM DATABASE!
                    currentUser = new Player(playerId, username, password);
                    currentClient = new Client(currentUser);
                    currentClient.connectToServer();
                    currentClient.setState(ClientState.HOME);
                    loggedIn = true;
                    System.out.println("Login successful! Welcome, " + username);
                } else {
                    System.out.println("Invalid username or password. Try again.");
                }
            }
        }
        // Client 2
        Player opponent = new Player(1, "Opponent", "Test1");
        Client opponentClient = new Client(opponent);

        while (running) {
            ClientState currentState = currentClient.getState();
            switch (currentState) {
                case HOME:
                    int someRandomNumber = 0;
                    switch (someRandomNumber){
                        case 1:
                            currentClient.setState(ClientState.HOME_LEADERBOARD);
                            break;
                        case 2:
                            currentClient.setState(ClientState.HOME_GAME);
                            break;
                        case 3:
                            System.out.println("Log Out BRUH");
                            currentClient.disconnectFromServer();
                            break;
                        default:
                            System.out.println("Invalid. Try again.");
                            break;

                    }
                    break;
                case HOME_LEADERBOARD:
                    Leaderboard lb = Leaderboard.getInstance();
                    ArrayList<Player> players = lb.getLeaderboardList();

                    if (players.isEmpty()) {
                        System.out.println("Leaderboard is empty.");
                    } else {
                        for (int i = 0; i < players.size(); i++) {
                            Player p = players.get(i);
                            // We can print out the players from the leaderboard (if only terminal)
                            // System.out.println((i+1) + ". " + p.getUsername() + " - Rating: " + p.getSkillRating());
                        }
                    }

                    System.out.println("\n1. Back to Home");
                    System.out.print("Choose an option: ");
                    String lbChoice = sc.nextLine().trim();
                    switch (lbChoice) {
                        case "1":
                            currentClient.setState(ClientState.HOME);
                            break;
                        default:
                            System.out.println("Invalid choice, returning to HOME.");
                            currentClient.setState(ClientState.HOME);
                            break;
                    }
                    break;
                case HOME_GAME:
                    int choice =0;
                    Game selectedGame = null;
                    switch (choice){
                        case 1:
                            selectedGame = new Chess();
                            break;
                        case 2:
                            int userInput;

                            Board selectedBoard = new Board(userInput, userInput);
                            selectedGame = new Go(selectedBoard);
                            break;
                        case 3:
                            selectedGame = new TicTacToe();
                            break;
                        case 4:
                            currentClient.setState(ClientState.HOME);
                            break;
                        default:
                            System.out.println("Invalid choice, returning to HOME.");
                            currentClient.setState(ClientState.HOME);
                            break;
                    }
                    if (selectedGame != null) {
                        selectedGame.initializeBoard();
                        activeSession = server.createSession(currentUser, opponent, selectedGame);

                        currentClient.joinSession(activeSession.getSessionId(), selectedGame);
                        opponentClient.joinSession(activeSession.getSessionId(), selectedGame);

                        currentClient.setState(ClientState.IN_GAME);
                        opponentClient.setState(ClientState.WAITING);
                    }
                    break;
                case IN_GAME:
                    activeSession.getCanonState().displayBoard();
                    Move playerMove = activeSession.getCanonState().validateMove(m)
                    break;
                case WAITING:
                    break;
                case RESULTS:
                    break;
                default:
                    currentState = ClientState.HOME;
            }
        }
    }
}