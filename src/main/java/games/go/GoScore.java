package games.go;

import games.PieceColour;

public class GoScore {
    private final int blackTerritory;
    private final int whiteTerritory;
    private final int blackCaptured;
    private final int whiteCaptured;
    private final int blackStones;
    private final int whiteStones;
    private final int blackTotal;
    private final int whiteTotal;

    public GoScore(int blackTerritory, int whiteTerritory, int blackCaptured, int whiteCaptured, int blackStones, int whiteStones) {
        this.blackTerritory = blackTerritory;
        this.whiteTerritory = whiteTerritory;
        this.blackCaptured = blackCaptured;
        this.whiteCaptured = whiteCaptured;
        this.blackStones = blackStones;
        this.whiteStones = whiteStones;
        this.blackTotal = blackTerritory + blackCaptured + blackStones;
        this.whiteTotal = whiteTerritory + whiteCaptured + whiteStones;
    }

    public int getBlackTerritory() { return blackTerritory; }
    public int getWhiteTerritory() { return whiteTerritory; }
    public int getBlackCaptured() { return blackCaptured; }
    public int getWhiteCaptured() { return whiteCaptured; }
    public int getBlackStones() { return blackStones; }
    public int getWhiteStones() { return whiteStones; }
    public int getBlackTotal() { return blackTotal; }
    public int getWhiteTotal() { return whiteTotal; }

    public PieceColour getWinner() {
        if (blackTotal > whiteTotal) return PieceColour.BLACK;
        if (whiteTotal > blackTotal) return PieceColour.WHITE;
        return null; // tie
    }

    @Override
    public String toString() {
        PieceColour winner = getWinner();
        String w = (winner == null) ? "TIE" : winner.name();
        return String.format("Black: stones=%d territory=%d captured=%d total=%d | White: stones=%d territory=%d captured=%d total=%d | Winner=%s",
                blackStones, blackTerritory, blackCaptured, blackTotal,
                whiteStones, whiteTerritory, whiteCaptured, whiteTotal,
                w);
    }
}

