package games.go;

import core_logic.*;
import games.PieceColour;
import games.go.*;
import org.junit.Test;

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

}
