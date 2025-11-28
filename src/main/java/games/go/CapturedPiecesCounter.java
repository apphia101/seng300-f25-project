package games.go;

import java.util.ArrayList;
import games.PieceColour;

/**
 * to count captured pieces by colour
 */
public class CapturedPiecesCounter {
    public static int[] countCaptured(ArrayList<GoPiece> captured) {
        int black = 0;
        int white = 0;
        if (captured == null) return new int[]{0,0};
        for (GoPiece gp : captured) {
            if (gp == null) continue;
            if (gp.getColour() == PieceColour.BLACK) black++;
            else if (gp.getColour() == PieceColour.WHITE) white++;
        }
        return new int[]{black, white};
    }
}

