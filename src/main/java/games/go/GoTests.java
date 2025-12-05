package games.go;

import core_logic.*;
import games.PieceColour;
import games.go.*;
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

    // java
    @Test
    public void testGoMoveExecution2() {
        Board board = new Board(19, 19);
        Position to = new Position(3, 3);
        GoPiece whitePiece = new GoPiece(PieceColour.WHITE);

        Move move = new Move(null,to, whitePiece);
        Go game = new Go(board);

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

        Go game = new Go(board);

        String expectedDisplay =
                "    A B C D E F G H I\n" +
                        " 1  . . . . . . . . .\n" +
                        " 2  . . . . . . . . .\n" +
                        " 3  . . ○ . . . . . .\n" +
                        " 4  . . . . . . . . .\n" +
                        " 5  . . . . ● . . . .\n" +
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
        Go game = new Go(board);
        Position to = new Position(10, 10);
        GoPiece blackPiece = new GoPiece(PieceColour.BLACK);

        //use Move(to, piece)
        Move move = new Move(null,to, blackPiece);

        boolean result = game.updateBoard(move);
        assertTrue("updateBoard should accept valid move", result);

        Piece placed = board.getCell(to).getPiece();
        assertNotNull("cell should contain a piece after successful update", placed);
        assertTrue(placed instanceof GoPiece);
        assertEquals(PieceColour.BLACK, ((GoPiece) placed).getColour());
    }

}
