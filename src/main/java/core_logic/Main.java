package core_logic;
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

        // Login Menu
        System.out.println("Welcome! Please login or register (login/register): ");
        String action =  sc.nextLine().trim().toLowerCase();
        Client currentClient = null;

        if (action.equals("login")) {
            System.out.println("Please enter your username: ");
            String username = sc.nextLine().trim().toLowerCase();
            System.out.println("Please enter your password: ");
            String password = sc.nextLine().trim().toLowerCase();
            if (server.authenticate(username, password)){
               // Integer playerid = db.getPlayerID(username);
               // currentUser = new Player(db.getPlayerId(), username, password );
                currentClient = new Client(currentUser);
                currentClient.connectToServer();
                currentClient.setState(ClientState.HOME);
                System.out.println("Login Successful");

            }

        }
        if (action.equals("register")) {
            System.out.println("Please enter your username: ");
            String username = sc.nextLine().trim().toLowerCase();
            System.out.println("Please enter your password: ");
            String password = sc.nextLine().trim().toLowerCase();
            // IDK WHAT TO DO FROM HERE, NEED SOME CONSULTATION
        }



    }
}
