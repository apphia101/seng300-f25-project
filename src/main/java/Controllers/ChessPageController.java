

    private void winningPopUp(PieceColour winner) {
        // Create root pane for popup
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.7);");

        // Load winner image
        String imgPath = (winner == currentTurn) ? "/winner.png" : "/loser.png";
        ImageView imgView = new ImageView(new Image(getClass().getResourceAsStream(imgPath)));
        imgView.setFitWidth(200);
        imgView.setFitHeight(200);

        Label message = new Label(winner == currentTurn ? "You Win!" : "You Lose!");
        message.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        VBox content = new VBox(20, imgView, message);
        content.setAlignment(javafx.geometry.Pos.CENTER);
        overlay.getChildren().add(content);

        // Add overlay on top of the current scene root
        Scene scene = chessGrid.getScene();
        if (scene.getRoot() instanceof StackPane root) {
            root.getChildren().add(overlay);
        } else {
            // Wrap existing root in a StackPane
            Parent oldRoot = scene.getRoot();
            StackPane newRoot = new StackPane(oldRoot, overlay);
            scene.setRoot(newRoot);
        }

        // Close after 10 seconds or on click
        PauseTransition wait = new PauseTransition(Duration.seconds(10));
        wait.setOnFinished(e -> returnToHome());
        wait.play();

        overlay.setOnMouseClicked(e -> returnToHome());
    }


    private void returnToHome() {
        try {
            Parent homeRoot = FXMLLoader.load(getClass().getResource("Main-page.fxml"));
            chessGrid.getScene().setRoot(homeRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}