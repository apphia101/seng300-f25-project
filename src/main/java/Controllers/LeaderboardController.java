package Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;

public class LeaderboardController {

    @FXML private VBox chessList;
    @FXML private VBox tictactoeList;
    @FXML private VBox goList;

    // REPLACE THESE WITH DATA FROM SYSTEM?
    private final List<String> chessEntries = List.of(
            "[1, Alice, 1420]",
            "[2, Bob, 1360]",
            "[3, Cathy, 1280]",
            "[4, David, 1200]",
            "[5, Ella, 1100]",
            "[6, Finn, 1070]",
            "[7, Grace, 1030]",
            "[8, Henry, 1000]",
            "[9, Ivy, 960]",
            "[10, Jack, 900]",
            "[11, Karen, 870]"
    );

    private final List<String> tttEntries = List.of(
            "[1, Tim, 1800]",
            "[2, Tom, 1720]",
            "[3, Tara, 1680]",
            "[4, Tess, 1600]",
            "[5, Theo, 1550]",
            "[6, Tia, 1500]",
            "[7, Troy, 1480]",
            "[8, Tori, 1450]",
            "[9, Ty, 1400]",
            "[10, Tasha, 1370]",
            "[11, Trent, 1340]"
    );

    private final List<String> goEntries = List.of(
            "[1, Gina, 2100]",
            "[2, Greg, 2000]",
            "[3, Gabe, 1980]",
            "[4, Gill, 1900]",
            "[5, Gage, 1850]",
            "[6, Geri, 1800]",
            "[7, Garth, 1750]",
            "[8, Gem, 1700]",
            "[9, Gray, 1650]",
            "[10, Gwen, 1600]",
            "[11, Gus, 1550]"
    );

    @FXML
    public void initialize() {
        populateList(chessList, chessEntries);
        populateList(tictactoeList, tttEntries);
        populateList(goList, goEntries);
    }

    private void populateList(VBox box, List<String> entries) {
        box.getChildren().clear();

        for (String entry : entries) {

            // Remove brackets → "1, Alice, 1420"
            String cleaned = entry.replace("[", "").replace("]", "");
            String[] parts = cleaned.split(",");

            if (parts.length < 3) continue;

            String rank = parts[0].trim();
            String name = parts[1].trim();
            String mmr  = parts[2].trim();

            Label row = new Label(
                    "Rank: " + rank + "    Name: " + name + "    MMR: " + mmr
            );

            row.setStyle("-fx-text-fill: black; -fx-font-size: 14px;");
            box.getChildren().add(row);
        }
    }
}




