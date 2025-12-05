package games.go;

import Controllers.GoController;
import core_logic.Board;
import core_logic.Move;
import core_logic.Position;
// Ensure this import matches your project structure for the Player class provided
import core_logic.Player;
import games.go.Go;
import games.go.GoPiece;
import games.PieceColour;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.GridPane;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GoControllerTests {

    private GoController controller;
    private AutoCloseable closeable;

    @Mock
    private Go mockGame;

    @Mock
    private Board mockBoard;

    // Ensure JavaFX environment is initialized exactly once
    @BeforeAll
    static void initJFX() {
        try {
            Platform.startup(() -> {});
            Platform.setImplicitExit(false);
        } catch (IllegalStateException e) {
            // Toolkit already initialized
        }
    }

    @BeforeEach
    void setUp() throws Exception {
        closeable = MockitoAnnotations.openMocks(this);
        controller = new GoController();

        // --- Mock Injection Section ---

        // 1. Create UI Mocks
        GridPane grid = new GridPane();
        Label status = new Label();
        TextArea scoreText = new TextArea();
        TableView<?> capturesTable = new TableView<>();

        // 2. Inject UI components into Controller
        injectField(controller, "goBoardGrid", grid);
        injectField(controller, "statusLabel", status);
        injectField(controller, "scoreTextArea", scoreText);
        injectField(controller, "capturesTable", capturesTable);

        // Inject Table dependencies
        injectField(controller, "scoreData", FXCollections.observableArrayList());
        injectField(controller, "playerColumn", new TableColumn<>());
        injectField(controller, "capturesColumn", new TableColumn<>());

        // 3. Inject Game Logic Mocks
        injectField(controller, "game", mockGame);
        injectField(controller, "modelBoard", mockBoard);
        injectField(controller, "blackTurn", true); // Set turn to Black

        // 4. Inject Player objects using the correct (int, String, String) constructor
        try {
            // ID: 1, Username: "TestUser", Password: "password"
            injectField(controller, "localPlayer", new Player(1, "TestUser", "password"));

            // ID: 2, Username: "Opponent", Password: "password"
            injectField(controller, "opponentPlayer", new Player(2, "Opponent", "password"));
        } catch (Exception ignored) {
            System.err.println("Warning: Could not inject Players. Check field names in Controller.");
        }
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    @Test
    void testHandleGridClick_ValidMove_CallsUpdateBoard() {
        // Setup: Mock game returns true (valid move)
        Position clickPos = new Position(3, 3);
        when(mockGame.updateBoard(any(Move.class))).thenReturn(true);
        // Ensure getCapturedPieces returns a list to avoid NPE
        when(mockGame.getCapturedPieces()).thenReturn(new ArrayList<>());

        // Execute on JavaFX Thread
        runOnJFXThread(() -> {
            controller.handleGridClick(clickPos);
        });

        // Verify that game.updateBoard was called
        ArgumentCaptor<Move> moveCaptor = ArgumentCaptor.forClass(Move.class);
        verify(mockGame).updateBoard(moveCaptor.capture());

        // Check values passed to game
        Move capturedMove = moveCaptor.getValue();
        assertEquals(clickPos, capturedMove.getTo());
        assertTrue(capturedMove.getPieceMoved() instanceof GoPiece);
        assertEquals(PieceColour.BLACK, ((GoPiece) capturedMove.getPieceMoved()).getColour());
    }

    @Test
    void testHandleGridClick_InvalidMove_DoesNotSwitchTurn() throws Exception {
        Position clickPos = new Position(0, 0);
        // Setup: Mock game returns false (invalid move)
        when(mockGame.updateBoard(any(Move.class))).thenReturn(false);

        runOnJFXThread(() -> {
            controller.handleGridClick(clickPos);
        });

        // Use reflection to inspect the private 'blackTurn' field
        Field turnField = GoController.class.getDeclaredField("blackTurn");
        turnField.setAccessible(true);
        boolean isBlackTurn = (boolean) turnField.get(controller);

        assertTrue(isBlackTurn, "Turn should NOT switch if move was invalid");
    }

    @Test
    void testHandlePassAction_CallsPassTurn() {
        // Ensure getCapturedPieces returns a list
        when(mockGame.getCapturedPieces()).thenReturn(new ArrayList<>());

        runOnJFXThread(() -> {
            controller.handlePassAction();
        });

        // Verify the game logic for passing was triggered
        verify(mockGame).passTurn(any(Player.class));
    }

    @Test
    void testBuildGoBoard_GeneratesButtons() throws Exception {
        // Manually set SIZE via reflection
        Field sizeField = GoController.class.getDeclaredField("SIZE");
        sizeField.setAccessible(true);
        sizeField.setInt(controller, 5); // 5x5 board

        // Invoke the private method 'buildGoBoard'
        runOnJFXThread(() -> {
            try {
                java.lang.reflect.Method m = GoController.class.getDeclaredMethod("buildGoBoard");
                m.setAccessible(true);
                m.invoke(controller);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        // Inspect the GridPane
        Field gridField = GoController.class.getDeclaredField("goBoardGrid");
        gridField.setAccessible(true);
        GridPane grid = (GridPane) gridField.get(controller);

        // 5x5 = 25 buttons
        assertEquals(25, grid.getChildren().size());
        assertTrue(grid.getChildren().get(0) instanceof Button);
    }

    // --- Helper Methods ---

    private void runOnJFXThread(Runnable action) {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                action.run();
            } finally {
                latch.countDown();
            }
        });
        try {
            if (!latch.await(5, TimeUnit.SECONDS)) {
                fail("Test timed out waiting for JavaFX thread");
            }
        } catch (InterruptedException e) {
            fail("Test interrupted");
        }
    }

    private void injectField(Object target, String fieldName, Object value) throws Exception {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (NoSuchFieldException e) {
            System.err.println("Warning: Could not inject mock for field: " + fieldName);
        }
    }
}
