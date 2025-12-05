package games;

import core_logic.Board;
import core_logic.Move;
import core_logic.Position;
import games.chess.*;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;

public class ChessTest {

    @Test
    void testBishop(){
        Board board = new Board(8,8);
        ArrayList<ChessPiece> alivePieces = new ArrayList<>();

        Bishop bishop = new Bishop(PieceColour.WHITE);
        Position position = new Position(1, 1);
        bishop.callMoveTo(position);
        board.getCell(position).setPiece(bishop);
        alivePieces.add(bishop);

        ArrayList<Move> moves = bishop.getValidMoves(board, bishop.getPosition().getRow(), bishop.getPosition().getColumn(), alivePieces);
        ArrayList<Move> expectedMoves = new ArrayList<>();
        // SE
        expectedMoves.add(new Move(position, new Position(2,2)));
        expectedMoves.add(new Move(position, new Position(3,3)));
        expectedMoves.add(new Move(position, new Position(4,4)));
        expectedMoves.add(new Move(position, new Position(5,5)));
        expectedMoves.add(new Move(position, new Position(6,6)));
        expectedMoves.add(new Move(position, new Position(7,7)));
        // NE
        expectedMoves.add(new Move(position, new Position(0,2)));
        // NW
        expectedMoves.add(new Move(position, new Position(0,0)));
        //SW
        expectedMoves.add(new Move(position, new Position(2,0)));

        assertEquals(expectedMoves, moves);
    }

    @Test
    void testBishopBlocked(){
        Board board = new Board(8,8);
        ArrayList<ChessPiece> alivePieces = new ArrayList<>();

        Bishop bishop = new Bishop(PieceColour.WHITE);
        Position position = new Position(1, 1);
        bishop.callMoveTo(position);
        board.getCell(position).setPiece(bishop);
        alivePieces.add(bishop);

        Pawn pawn = new Pawn(PieceColour.WHITE);
        Position pawnPosition = new Position(2, 2);
        pawn.callMoveTo(pawnPosition);
        board.getCell(pawnPosition).setPiece(pawn);
        alivePieces.add(pawn);

        ArrayList<Move> moves = bishop.getValidMoves(board, bishop.getPosition().getRow(), bishop.getPosition().getColumn(), alivePieces);
        ArrayList<Move> expectedMoves = new ArrayList<>();

        // NE
        expectedMoves.add(new Move(position, new Position(0,2)));
        // NW
        expectedMoves.add(new Move(position, new Position(0,0)));
        //SW
        expectedMoves.add(new Move(position, new Position(2,0)));

        assertEquals(expectedMoves, moves);
    }

    @Test
    void testBishopCapture(){
        Board board = new Board(8,8);
        ArrayList<ChessPiece> alivePieces = new ArrayList<>();

        Bishop bishop = new Bishop(PieceColour.WHITE);
        Position position = new Position(1, 1);
        bishop.callMoveTo(position);
        board.getCell(position).setPiece(bishop);
        alivePieces.add(bishop);

        Pawn pawn = new Pawn(PieceColour.BLACK);
        Position pawnPosition = new Position(2, 2);
        pawn.callMoveTo(pawnPosition);
        board.getCell(pawnPosition).setPiece(pawn);
        alivePieces.add(pawn);

        ArrayList<Move> moves = bishop.getValidMoves(board, bishop.getPosition().getRow(), bishop.getPosition().getColumn(), alivePieces);
        ArrayList<Move> expectedMoves = new ArrayList<>();

        // SE
        expectedMoves.add(new Move(position, new Position(2,2)));
        // NE
        expectedMoves.add(new Move(position, new Position(0,2)));
        // NW
        expectedMoves.add(new Move(position, new Position(0,0)));
        //SW
        expectedMoves.add(new Move(position, new Position(2,0)));

        assertEquals(expectedMoves, moves);
    }

    @Test
    void testKing(){
        Board board = new Board(8,8);
        ArrayList<ChessPiece> alivePieces = new ArrayList<>();

        King king = new King(PieceColour.WHITE);
        Position position = new Position(1, 1);
        king.callMoveTo(position);
        board.getCell(position).setPiece(king);
        alivePieces.add(king);

        ArrayList<Move> moves = king.getValidMoves(board, king.getPosition().getRow(), king.getPosition().getColumn(), alivePieces);
        ArrayList<Move> expectedMoves = new ArrayList<>();
        // 8 Directions (N, NE, E, SE, S, SW, W, NW)
        expectedMoves.add(new Move(position, new Position(0,1)));
        expectedMoves.add(new Move(position, new Position(0,2)));
        expectedMoves.add(new Move(position, new Position(1,2)));
        expectedMoves.add(new Move(position, new Position(2,2)));
        expectedMoves.add(new Move(position, new Position(2,1)));
        expectedMoves.add(new Move(position, new Position(2,0)));
        expectedMoves.add(new Move(position, new Position(1,0)));
        expectedMoves.add(new Move(position, new Position(0,0)));

        assertEquals(expectedMoves, moves);
    }

    @Test
    void testKingCapture(){
        Board board = new Board(8,8);
        ArrayList<ChessPiece> alivePieces = new ArrayList<>();

        King king = new King(PieceColour.WHITE);
        Position position = new Position(1, 1);
        king.callMoveTo(position);
        board.getCell(position).setPiece(king);
        alivePieces.add(king);

        Bishop bishop = new Bishop(PieceColour.BLACK);
        Position bishopPosition = new Position(1, 2);
        bishop.callMoveTo(bishopPosition);
        board.getCell(bishopPosition).setPiece(bishop);
        alivePieces.add(bishop);

        ArrayList<Move> moves = king.getValidMoves(board, king.getPosition().getRow(), king.getPosition().getColumn(), alivePieces);
        ArrayList<Move> expectedMoves = new ArrayList<>();
        // 8 Directions (N, NE, E, SE, S, SW, W, NW)
        expectedMoves.add(new Move(position, new Position(0,2)));
        expectedMoves.add(new Move(position, new Position(1,2)));
        expectedMoves.add(new Move(position, new Position(2,2)));
        expectedMoves.add(new Move(position, new Position(2,0)));
        expectedMoves.add(new Move(position, new Position(1,0)));
        expectedMoves.add(new Move(position, new Position(0,0)));

        assertEquals(expectedMoves, moves);
    }
}
