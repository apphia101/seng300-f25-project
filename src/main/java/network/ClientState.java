package network;

public enum ClientState {
    NOT_AUTH,
    HOME,   // This state would allow clients to select games, leaderboard,
    IN_GAME,
    WAITING, // SEND CHATS,
    RESULTS,
    HOME_LEADERBOARD,
    HOME_GAME
}
