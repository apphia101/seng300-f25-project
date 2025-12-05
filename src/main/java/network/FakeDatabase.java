//package network;
//
//import core_logic.Player;
//
//import java.util.HashMap;
//
///**
// * Fake database used only for unit testing.
// * It has its own in-memory maps and can be reset between tests.
// */
//public class FakeDatabase extends Database {
//
//    private final HashMap<String, Player> players = new HashMap<>();
//    private final HashMap<Integer, GameSession> matches = new HashMap<>();
//
//    // Calls Database() constructor (now protected, so this is allowed)
//    public FakeDatabase() {
//        super(); // for test to work see Database.java
//    }
//
//    @Override
//    public HashMap<String, Player> getAllPlayers() {
//        return players;
//    }
//
//    @Override
//    public HashMap<Integer, GameSession> getAllMatches() {
//        return matches;
//    }
//
//    @Override
//    public boolean addPlayerData(Player player) {
//        if (player == null) return false;
//        players.put(player.getUsername(), player);
//        return true;
//    }
//
//    @Override
//    public Player getPlayerData(String username) {
//        return players.get(username);
//    }
//
//
//    public void clear() {
//        players.clear();
//        matches.clear();
//    }
//}
