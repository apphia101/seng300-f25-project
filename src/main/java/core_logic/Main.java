package core_logic;
import auth.User;
import network.Client;
import network.ClientState;
import network.GameServer;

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

            // Client 2
            Player opponent = new Player(1, "Opponent", "Test1");
            Client opponentClient = new Client(opponent);






        }
    }
}
