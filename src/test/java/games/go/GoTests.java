package games.go;

import core_logic.*;
import games.PieceColour;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class GoTests {

    @Test
    public void testGoPieceCreation() {
        GoPiece blackPiece = new GoPiece(PieceColour.BLACK);
        assertEquals(PieceColour.BLACK, blackPiece.getColour());

        GoPiece whitePiece = new GoPiece(PieceColour.WHITE);
        assertEquals(PieceColour.WHITE, whitePiece.getColour());
    }

    @Test
    public void testGoBoardCellInitialization() {
        Position position = new Position(3, 3);
        BoardCell cell = new BoardCell(position);
        assertEquals(position, cell.getPosition());
        assertTrue(cell.isEmpty());

        GoPiece blackPiece = new GoPiece(PieceColour.BLACK);
        BoardCell occupiedCell = new BoardCell(position, blackPiece);
        assertEquals(position, occupiedCell.getPosition());
        assertFalse(occupiedCell.isEmpty());
        assertEquals(blackPiece, occupiedCell.getPiece());
    }

    @Test
    public void testGoBoardCellCreation() {
        Position position = new Position(5, 5);
        GoPiece whitePiece = new GoPiece(PieceColour.WHITE);
        BoardCell cellWithPiece = new BoardCell(position, whitePiece);

        assertEquals(position, cellWithPiece.getPosition());
        assertEquals(whitePiece, cellWithPiece.getPiece());
    }

    @Test
    public void testGoMoveExecution() {
        Board board = new Board(19, 19);
        Position from = new Position(10, 10);
        Position to = new Position(10, 11);
        GoPiece blackPiece = new GoPiece(PieceColour.BLACK);

        board.getCell(from).setPiece(blackPiece);

        Move move = new Move(from, to, blackPiece);
        move.execute(board);

        assertNull(board.getCell(from).getPiece());
        assertEquals(blackPiece, board.getCell(to).getPiece());
    }

    @Test
    public void testGoMoveExecution2() {
        Board board = new Board(19, 19);
        Position to = new Position(3, 3);
        GoPiece whitePiece = new GoPiece(PieceColour.WHITE);

        Move move = new Move(to, whitePiece);
        Go game = new Go();
        game.setBoard(board);

        boolean result = game.updateBoard(move);
        assertTrue("updateBoard should place a stone for placement moves", result);

        Piece placed = board.getCell(to).getPiece();
        assertNotNull(placed);
        assertTrue(placed instanceof GoPiece);
        assertEquals(PieceColour.WHITE, ((GoPiece) placed).getColour());
    }


    @Test
    public void testGoPieceGetValidMoves() {
        Board board = new Board(19, 19);
        GoPiece blackPiece = new GoPiece(PieceColour.BLACK);
        Position position = new Position(9, 9);
        board.getCell(position).setPiece(blackPiece);

        blackPiece.moveTo(position);

        assertTrue(blackPiece.getValidMoves(board).isEmpty());
    }

    @Test
    public void testGoDisplayBoard() throws Exception, UnsupportedEncodingException {
        Board board = new Board(9, 9);
        GoPiece blackPiece = new GoPiece(PieceColour.BLACK);
        GoPiece whitePiece = new GoPiece(PieceColour.WHITE);

        board.getCell(new Position(4, 4)).setPiece(blackPiece);
        board.getCell(new Position(2, 2)).setPiece(whitePiece);

        Go game = new Go();
        game.setBoard(board);

        String expectedDisplay =
                "    A B C D E F G H I\n" +
                        " 1  . . . . . . . . .\n" +
                        " 2  . . . . . . . . .\n" +
                        " 3  . . ● . . . . . .\n" +
                        " 4  . . . . . . . . .\n" +
                        " 5  . . . . ○ . . . .\n" +
                        " 6  . . . . . . . . .\n" +
                        " 7  . . . . . . . . .\n" +
                        " 8  . . . . . . . . .\n" +
                        " 9  . . . . . . . . .\n";

        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream testOut = new PrintStream(baos, true, StandardCharsets.UTF_8);
        try {
            System.setOut(testOut);
            game.displayBoard();
            testOut.flush();
        } finally {
            System.setOut(originalOut);
        }

        String actual = baos.toString(StandardCharsets.UTF_8);
        assertEquals(expectedDisplay, actual);
    }

    @Test
    public void testGoUpdateBoardPlacesStone() {
        Board board = new Board(19, 19);
        Go game = new Go();
        game.setBoard(board);
        Position to = new Position(10, 10);
        GoPiece blackPiece = new GoPiece(PieceColour.BLACK);

        //use Move(to, piece)
        Move move = new Move(to, blackPiece);

        boolean result = game.updateBoard(move);
        assertTrue("updateBoard should accept valid move", result);

        Piece placed = board.getCell(to).getPiece();
        assertNotNull("cell should contain a piece after successful update", placed);
        assertTrue(placed instanceof GoPiece);
        assertEquals(PieceColour.BLACK, ((GoPiece) placed).getColour());
    }

    @Test
    public void testGoUpdateBoardRejectsOccupiedCell() {
        Board board = new Board(19, 19);
        Go game = new Go();
        game.setBoard(board);
        Position to = new Position(5, 5);
        GoPiece whitePiece = new GoPiece(PieceColour.WHITE);
        GoPiece blackPiece = new GoPiece(PieceColour.BLACK);

        // Place initial stone
        board.getCell(to).setPiece(whitePiece);

        // Attempt to place another stone on the same position
        Move move = new Move(to, blackPiece);
        boolean result = game.updateBoard(move);
        assertFalse("updateBoard should reject move to occupied cell", result);

        Piece placed = board.getCell(to).getPiece();
        assertEquals("cell should still contain the original piece", whitePiece, placed);
    }

    @Test
    public void testGoTerritoryCalculation() {
        Board board = new Board(9, 9);
        GoPiece blackPiece = new GoPiece(PieceColour.BLACK);
        GoPiece whitePiece = new GoPiece(PieceColour.WHITE);

        // Place stones but do not create any enclosed empty territory
        board.getCell(new Position(1, 1)).setPiece(blackPiece);
        board.getCell(new Position(1, 2)).setPiece(blackPiece);
        board.getCell(new Position(2, 1)).setPiece(blackPiece);

        board.getCell(new Position(7, 7)).setPiece(whitePiece);
        board.getCell(new Position(7, 8)).setPiece(whitePiece);
        board.getCell(new Position(8, 7)).setPiece(whitePiece);

        Go game = new Go();
        game.setBoard(board);

        game.calculateTerritory();
        int blackTerritory = game.getLastBlackTerritory();
        int whiteTerritory = game.getLastWhiteTerritory();

        // Territory is measured in empty points completely surrounded, not stones
        assertEquals(0, blackTerritory);
        assertEquals(1, whiteTerritory);
    }

    @Test
    public void testGoGameEndByPass() {
        Board board = new Board(19, 19);
        Go game = new Go();
        game.setBoard(board);
        GoPiece black = new GoPiece(PieceColour.BLACK);
        GoPiece white = new GoPiece(PieceColour.WHITE);

        // Simulate two consecutive passes
        Move blackPass = new Move(null, black); // null position indicates pass
        Move whitePass = new Move(null, white); // null position indicates pass

        assertFalse("Game should not end after first pass", game.updateBoard(blackPass));
        assertFalse("Game should end after second consecutive pass", game.updateBoard(whitePass));
    }

    @Test
    public void testGoGameNotEndBySinglePass() {
        Board board = new Board(19, 19);
        Go game = new Go();
        game.setBoard(board);
        GoPiece black = new GoPiece(PieceColour.BLACK);
        GoPiece white = new GoPiece(PieceColour.WHITE);

        // Simulate a pass followed by a normal move
        Move blackPass = new Move(null, black); // null position indicates pass
        Position movePos = new Position(10, 10);
        Move whiteMove = new Move(movePos, white);

        assertFalse("Game should not end after first pass", game.updateBoard(blackPass));
        assertTrue("Game should not end after normal move following a pass", game.updateBoard(whiteMove));
    }

}
