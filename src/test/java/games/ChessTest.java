package games;

import Controllers.ChessPageController;
import core_logic.Board;
import core_logic.Move;
import core_logic.Position;
import games.chess.*;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class ChessTest {

    @Test
    void testKnight(){
        Board board = new Board(8,8);
        ArrayList<ChessPiece> alivePieces = new ArrayList<>();

        Knight knight = new Knight(PieceColour.WHITE);
        Position position = new Position(4, 4);
        knight.callMoveTo(position);
        board.getCell(position).setPiece(knight);
        alivePieces.add(knight);

        ArrayList<Move> moves = knight.getValidMoves(board, knight.getPosition().getRow(), knight.getPosition().getColumn(), alivePieces);
        ArrayList<Move> expectedMoves = new ArrayList<>();
        expectedMoves.add(new Move(position, new Position(2,3)));
        expectedMoves.add(new Move(position, new Position(2,5)));
        expectedMoves.add(new Move(position, new Position(6,3)));
        expectedMoves.add(new Move(position, new Position(6,5)));
        expectedMoves.add(new Move(position, new Position(3,2)));
        expectedMoves.add(new Move(position, new Position(3,6)));
        expectedMoves.add(new Move(position, new Position(5,2)));
        expectedMoves.add(new Move(position, new Position(5,6)));

        assertTrue(moves.containsAll(expectedMoves));
    }

    @Test
    void testKnightProtect(){
        Board board = new Board(8,8);
        ArrayList<ChessPiece> alivePieces = new ArrayList<>();

        Knight knight = new Knight(PieceColour.WHITE);
        Position position = new Position(4, 4);
        knight.callMoveTo(position);
        board.getCell(position).setPiece(knight);
        alivePieces.add(knight);

        Pawn pawn = new Pawn(PieceColour.WHITE);
        Position position2 = new Position(2, 5);
        pawn.callMoveTo(position2);
        board.getCell(position2).setPiece(pawn);
        alivePieces.add(pawn);

        ArrayList<Move> moves = knight.getValidMoves(board, knight.getPosition().getRow(), knight.getPosition().getColumn(), alivePieces);
        ArrayList<Move> moves2 = knight.getAttackingMoves(board, knight.getPosition().getRow(), knight.getPosition().getColumn());

        assertTrue(moves2.containsAll(moves));
        assertFalse(moves.containsAll(moves2));
    }

    @Test
    void testPawn(){
        Board board = new Board(8,8);
        ArrayList<ChessPiece> alivePieces = new ArrayList<>();

        Pawn pawn = new Pawn(PieceColour.WHITE);
        Position position = new Position(6, 4);
        pawn.callMoveTo(position);
        board.getCell(position).setPiece(pawn);
        alivePieces.add(pawn);

        ArrayList<Move> moves = pawn.getValidMoves(board, pawn.getPosition().getRow(), pawn.getPosition().getColumn(), alivePieces);
        ArrayList<Move> expectedMoves = new ArrayList<>();
        expectedMoves.add(new Move(position, new Position(4,4)));
        expectedMoves.add(new Move(position, new Position(5,4)));

        assertTrue(moves.containsAll(expectedMoves));
    }

    @Test
    void testPawnCapture(){
        Board board = new Board(8,8);
        ArrayList<ChessPiece> alivePieces = new ArrayList<>();

        Pawn pawn = new Pawn(PieceColour.WHITE);
        Position position = new Position(6, 4);
        pawn.callMoveTo(position);
        board.getCell(position).setPiece(pawn);
        alivePieces.add(pawn);

        Knight knight = new Knight(PieceColour.BLACK);
        Position position2 = new Position(5, 3);
        knight.callMoveTo(position2);
        board.getCell(position2).setPiece(knight);
        alivePieces.add(knight);

        Rook rook = new Rook(PieceColour.BLACK);
        Position position3 = new Position(5, 5);
        rook.callMoveTo(position3);
        board.getCell(position3).setPiece(rook);
        alivePieces.add(rook);


        ArrayList<Move> moves = pawn.getValidMoves(board, pawn.getPosition().getRow(), pawn.getPosition().getColumn(), alivePieces);
        ArrayList<Move> expectedMoves = new ArrayList<>();
        expectedMoves.add(new Move(position, new Position(4,4)));
        expectedMoves.add(new Move(position, new Position(5,4)));
        expectedMoves.add(new Move(position, new Position(5,3)));
        expectedMoves.add(new Move(position, new Position(5,5)));

        assertTrue(moves.containsAll(expectedMoves));
    }

    @Test
    void testPawnBlocked(){
        Board board = new Board(8,8);
        ArrayList<ChessPiece> alivePieces = new ArrayList<>();

        Pawn pawn = new Pawn(PieceColour.WHITE);
        Position position = new Position(6, 4);
        pawn.callMoveTo(position);
        board.getCell(position).setPiece(pawn);
        alivePieces.add(pawn);

        Pawn pawn2 = new Pawn(PieceColour.WHITE);
        Position position2 = new Position(5, 4);
        pawn2.callMoveTo(position2);
        board.getCell(position2).setPiece(pawn2);
        alivePieces.add(pawn2);

        ArrayList<Move> moves = pawn.getValidMoves(board, pawn.getPosition().getRow(), pawn.getPosition().getColumn(), alivePieces);
        ArrayList<Move> expectedMoves = new ArrayList<>();
        expectedMoves.add(new Move(position, new Position(4,4)));

        assertFalse(moves.containsAll(expectedMoves));

        expectedMoves.add(new Move(position, new Position(5,4)));

        assertFalse(moves.containsAll(expectedMoves));
    }

    @Test
    void testPawnProtect(){
        Board board = new Board(8,8);
        ArrayList<ChessPiece> alivePieces = new ArrayList<>();

        Pawn pawn = new Pawn(PieceColour.WHITE);
        Position position = new Position(4, 4);
        pawn.callMoveTo(position);
        board.getCell(position).setPiece(pawn);
        alivePieces.add(pawn);

        Bishop bishop = new Bishop(PieceColour.WHITE);
        Position position2 = new Position(3, 5);
        bishop.callMoveTo(position2);
        board.getCell(position2).setPiece(bishop);
        alivePieces.add(bishop);

        System.out.println(pawn.getValidMoves(board, position.getRow(), position.getColumn(), alivePieces));
        System.out.println(pawn.getAttackingMoves(board, position.getRow(), position.getColumn()));

        ArrayList<Move> moves = pawn.getValidMoves(board, pawn.getPosition().getRow(), pawn.getPosition().getColumn(), alivePieces);
        ArrayList<Move> moves2 = pawn.getAttackingMoves(board, pawn.getPosition().getRow(), pawn.getPosition().getColumn());

        assertFalse(moves.containsAll(moves2));
        assertFalse(moves2.containsAll(moves));
    }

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

    @Test
    void testQueenMoveset() {
        Board board = new Board(8, 8);
        ArrayList<ChessPiece> alivePieces = new ArrayList<>();


        Queen queen = new Queen(PieceColour.WHITE);
        Position queenPos = new Position(4, 4);
        queen.callMoveTo(queenPos);
        board.getCell(queenPos).setPiece(queen);
        alivePieces.add(queen);

        //pawns blocking queen moves
        Pawn pawn1 = new Pawn(PieceColour.WHITE);
        Position pawnPos1 = new Position(6, 6); //SE blocked
        pawn1.callMoveTo(pawnPos1);
        board.getCell(pawnPos1).setPiece(pawn1);
        alivePieces.add(pawn1);

        Pawn pawn2 = new Pawn(PieceColour.WHITE);
        Position pawnPos2 = new Position(4, 2);  //west blocked
        pawn2.callMoveTo(pawnPos2);
        board.getCell(pawnPos2).setPiece(pawn2);
        alivePieces.add(pawn2);

        ArrayList<Move> moves = queen.getValidMoves(board, queen.getPosition().getRow(), queen.getPosition().getColumn(), alivePieces);

        ArrayList<Move> expectedMoves = new ArrayList<>();
        //north
        expectedMoves.add(new Move(queenPos, new Position(3,4)));
        expectedMoves.add(new Move(queenPos, new Position(2,4)));
        expectedMoves.add(new Move(queenPos, new Position(1,4)));
        expectedMoves.add(new Move(queenPos, new Position(0,4)));
        //south
        expectedMoves.add(new Move(queenPos, new Position(5,4)));
        expectedMoves.add(new Move(queenPos, new Position(6,4)));
        expectedMoves.add(new Move(queenPos, new Position(7,4)));
        //east
        expectedMoves.add(new Move(queenPos, new Position(4,5)));
        expectedMoves.add(new Move(queenPos, new Position(4,6)));
        expectedMoves.add(new Move(queenPos, new Position(4,7)));
        //west //blocked at 4,2
        expectedMoves.add(new Move(queenPos, new Position(4,3)));
        //NE
        expectedMoves.add(new Move(queenPos, new Position(3,5)));
        expectedMoves.add(new Move(queenPos, new Position(2,6)));
        expectedMoves.add(new Move(queenPos, new Position(1,7)));
        //NW
        expectedMoves.add(new Move(queenPos, new Position(3,3)));
        expectedMoves.add(new Move(queenPos, new Position(2,2)));
        expectedMoves.add(new Move(queenPos, new Position(1,1)));
        expectedMoves.add(new Move(queenPos, new Position(0,0)));
        //SE blocked at 6,6
        expectedMoves.add(new Move(queenPos, new Position(5,5)));
        //SW
        expectedMoves.add(new Move(queenPos, new Position(5,3)));
        expectedMoves.add(new Move(queenPos, new Position(6,2)));
        expectedMoves.add(new Move(queenPos, new Position(7,1)));

        assertTrue(moves.containsAll(expectedMoves));
    }

    @Test
    void testQueenProtectOwnPieceColor() {
        Board board = new Board(8, 8);
        ArrayList<ChessPiece> alivePieces = new ArrayList<>();

        Queen queen = new Queen(PieceColour.WHITE);
        Position queenPos = new Position(4, 4);
        queen.callMoveTo(queenPos);
        board.getCell(queenPos).setPiece(queen);
        alivePieces.add(queen);

        Pawn pawn2 = new Pawn(PieceColour.WHITE);
        Position pawnPos2 = new Position(4, 2); //west of queen
        pawn2.callMoveTo(pawnPos2);
        board.getCell(pawnPos2).setPiece(pawn2);
        alivePieces.add(pawn2);

        ArrayList<Move> moves = queen.getAttackingMoves(board, queen.getPosition().getRow(), queen.getPosition().getColumn());

        ArrayList<Move> moves2 = queen.getValidMoves(board, queen.getPosition().getRow(), queen.getPosition().getColumn(), alivePieces);

        ArrayList<Move> expectedMoves = new ArrayList<>();

        expectedMoves.add(new Move(queenPos, new Position(4,2)));

        assertTrue(moves.containsAll(expectedMoves));
        assertFalse(moves2.containsAll(expectedMoves));
    }

    @Test
    void testRookMoves(){
        Board board = new Board(8,8);
        ArrayList<ChessPiece> alivePieces = new ArrayList<>();

        Rook rook = new Rook(PieceColour.WHITE);
        Position position = new Position(1, 1);
        rook.callMoveTo(position);
        board.getCell(position).setPiece(rook);
        alivePieces.add(rook);

        ArrayList<Move> moves = rook.getValidMoves(board, rook.getPosition().getRow(), rook.getPosition().getColumn(), alivePieces);
        ArrayList<Move> expectedMoves = new ArrayList<>();
        //N
        expectedMoves.add(new Move(position, new Position(0,1)));

        //S
        expectedMoves.add(new Move(position, new Position(2,1)));
        expectedMoves.add(new Move(position, new Position(3,1)));
        expectedMoves.add(new Move(position, new Position(4,1)));
        expectedMoves.add(new Move(position, new Position(5,1)));
        expectedMoves.add(new Move(position, new Position(6,1)));
        expectedMoves.add(new Move(position, new Position(7,1)));
        //E
        expectedMoves.add(new Move(position, new Position(1,2)));
        expectedMoves.add(new Move(position, new Position(1,3)));
        expectedMoves.add(new Move(position, new Position(1,4)));
        expectedMoves.add(new Move(position, new Position(1,5)));
        expectedMoves.add(new Move(position, new Position(1,6)));
        expectedMoves.add(new Move(position, new Position(1,7)));
        //W
        expectedMoves.add(new Move(position, new Position(1,0)));

        assertTrue(moves.containsAll(expectedMoves));
    }

    @Test
    void testRookProtectSamePieceColor(){
        Board board = new Board(8,8);
        ArrayList<ChessPiece> alivePieces = new ArrayList<>();

        Rook rook = new Rook(PieceColour.WHITE);
        Position position = new Position(1, 1);
        rook.callMoveTo(position);
        board.getCell(position).setPiece(rook);
        alivePieces.add(rook);

        Pawn pawn2 = new Pawn(PieceColour.WHITE);
        Position pawnPos2 = new Position(1, 3); //west of queen
        pawn2.callMoveTo(pawnPos2);
        board.getCell(pawnPos2).setPiece(pawn2);
        alivePieces.add(pawn2);

        ArrayList<Move> moves = rook.getValidMoves(board, rook.getPosition().getRow(), rook.getPosition().getColumn(), alivePieces);
        ArrayList<Move> moves2 = rook.getAttackingMoves(board, rook.getPosition().getRow(), rook.getPosition().getColumn());
        ArrayList<Move> expectedMoves = new ArrayList<>();

        //E
        expectedMoves.add(new Move(position, new Position(1,3)));

        assertFalse(moves.containsAll(expectedMoves));
        assertTrue(moves2.containsAll(expectedMoves));
    }






    /**
     * CHESS.java-------------------------------------------------------------------------------
     */

    //isCheck() tests
    @Test
    void isCheckWithQueenHorizontal(){
        Board board = new Board(8,8);
        Chess chess = new Chess(board);

        King whiteKing = new King(PieceColour.WHITE);

        Queen blackQueen = new Queen(PieceColour.BLACK);

        chess.addPieceForTest(whiteKing, 5,5);

        chess.addPieceForTest(blackQueen, 4,1);

        assertFalse(chess.isCheck()); //queen is not checking king currently

        //black queen now checking King
        chess.addPieceForTest(blackQueen, 5,1);

        assertTrue(chess.isCheck());
    }

    @Test
    void isCheckWithQueenVertical(){
        Board board = new Board(8,8);
        Chess chess = new Chess(board);

        King blackKing = new King(PieceColour.BLACK);

        Queen whiteQueen = new Queen(PieceColour.WHITE);

        chess.addPieceForTest(blackKing, 5,3);

        chess.addPieceForTest(whiteQueen, 0,4);

        assertFalse(chess.isCheck()); //queen is not checking king currently

        //white queen now checking King
        chess.addPieceForTest(whiteQueen, 0,3);

        assertTrue(chess.isCheck());
    }

    @Test
    void isCheckFalseSameColorPieces(){
        Board board = new Board(8,8);
        Chess chess = new Chess(board);

        King blackKing = new King(PieceColour.BLACK);

        Queen blackQueen = new Queen(PieceColour.BLACK);

        chess.addPieceForTest(blackKing, 5,5);

        chess.addPieceForTest(blackQueen, 5,1);

        assertFalse(chess.isCheck()); //queen is not checking king because they are same color pieces

    }

    @Test
    void isCheckWithKnight(){
        Board board = new Board(8,8);
        Chess chess = new Chess(board);

        King whiteKing = new King(PieceColour.WHITE);

        Knight blackKnight = new Knight(PieceColour.BLACK);

        chess.addPieceForTest(whiteKing, 5,3);

        chess.addPieceForTest(blackKnight, 1,5);

        assertFalse(chess.isCheck()); //knight is not checking king currently

        //knight now checking King
        chess.addPieceForTest(blackKnight, 3,4);

        assertTrue(chess.isCheck());
    }

    @Test
    void isCheckWithPawnDiagonal(){
        Board board = new Board(8,8);
        Chess chess = new Chess(board);

        King blackKing = new King(PieceColour.BLACK);

        Pawn whitePawn = new Pawn(PieceColour.WHITE);

        chess.addPieceForTest(blackKing, 5,5);

        chess.addPieceForTest(whitePawn, 6,5);

        assertFalse(chess.isCheck()); //white pawn should not check king when right under it

        //white pawn now checking king because diagonal attacking move
        chess.addPieceForTest(whitePawn, 6,4);

        assertTrue(chess.isCheck());
    }
    @Test
    void isCheckFalsePieceBlocking(){
        Board board = new Board(8,8);
        Chess chess = new Chess(board);

        King whiteKing = new King(PieceColour.WHITE);

        Queen whiteQueen = new Queen(PieceColour.WHITE); //white queen to block bishop from checking

        Bishop blackBishop = new Bishop(PieceColour.BLACK);

        chess.addPieceForTest(whiteKing, 2,2);

        chess.addPieceForTest(whiteQueen, 4,4);

        chess.addPieceForTest(blackBishop, 6,6);

        assertFalse(chess.isCheck()); //queen is not checking king currently

        assertTrue(chess.isPinned(4,4,0,4)); //also can check queen isPinned()
    }

    //isPinned() tests

    @Test
    void isPinnedRook(){
        Board board = new Board(8,8);
        Chess chess = new Chess(board);

        King whiteKing = new King(PieceColour.WHITE);

        Rook whiteRook = new Rook(PieceColour.WHITE);

        Rook blackRook = new Rook(PieceColour.BLACK);

        chess.addPieceForTest(whiteKing, 2,2);

        chess.addPieceForTest(whiteRook, 2,4);

        chess.addPieceForTest(blackRook, 2,6);

        assertTrue(chess.isPinned(2,4,7,4)); //moving rook to check if it's pinned
    }

    @Test
    void isPinnedFalseTwoPiecesBlocking(){
        Board board = new Board(8,8);
        Chess chess = new Chess(board);

        King whiteKing = new King(PieceColour.WHITE);

        Rook whiteRook1 = new Rook(PieceColour.WHITE);
        Rook whiteRook2 = new Rook(PieceColour.WHITE);

        Rook blackRook = new Rook(PieceColour.BLACK);

        chess.addPieceForTest(whiteKing, 2,2);

        chess.addPieceForTest(whiteRook1, 2,4);

        chess.addPieceForTest(whiteRook1, 2,5);

        chess.addPieceForTest(blackRook, 2,6);

        assertFalse(chess.isPinned(2,4,7,4)); //moving rook to check if it's pinned
    }

    // isCheckmate() Tests
    @Test
    void isCheckmateTrue(){
        Board board = new Board(8,8);
        Chess chess = new Chess(board);
        King whiteKing = new King(PieceColour.WHITE);

        Queen blackQueen = new Queen(PieceColour.BLACK);
        Rook blackRook = new Rook(PieceColour.BLACK);

        chess.addPieceForTest(whiteKing, 0,0);
        chess.addPieceForTest(blackQueen, 1,1);
        chess.addPieceForTest(blackRook, 1,2);

        assertTrue(chess.isCheckMate());
    }

    @Test
    void isCheckmateFalseMoveAway(){
        Board board = new Board(8,8);
        Chess chess = new Chess(board);
        King blackKing = new King(PieceColour.BLACK);

        Queen whiteQueen = new Queen(PieceColour.WHITE);
        Rook whiteRook = new Rook(PieceColour.WHITE);

        chess.addPieceForTest(blackKing, 1,1);
        chess.addPieceForTest(whiteQueen, 2,2);
        chess.addPieceForTest(whiteRook, 2,4);
        assertFalse(chess.isCheckMate());
    }

    @Test
    void isCheckmateFalseCapture(){
        Board board = new Board(8,8);
        Chess chess = new Chess(board);
        King whiteKing = new King(PieceColour.WHITE);
        Bishop whiteBishop = new Bishop(PieceColour.WHITE);

        Queen blackQueen = new Queen(PieceColour.BLACK);
        Rook blackRook = new Rook(PieceColour.BLACK);

        chess.addPieceForTest(whiteKing, 0,0);
        chess.addPieceForTest(blackQueen, 1,1);
        chess.addPieceForTest(blackRook, 1,2);
        chess.addPieceForTest(whiteBishop, 2,2);

        assertFalse(chess.isCheckMate());

    }

    @Test
    void isCheckmateFalseBlock(){
        Board board = new Board(8,8);
        Chess chess = new Chess(board);
        King whiteKing = new King(PieceColour.WHITE);
        Bishop whiteBishop = new Bishop(PieceColour.WHITE);

        Queen blackQueen = new Queen(PieceColour.BLACK);
        Rook blackRook = new Rook(PieceColour.BLACK);
        Rook blackRook2 = new Rook(PieceColour.BLACK);
        Rook blackRook3 = new Rook(PieceColour.BLACK);

        chess.addPieceForTest(whiteKing, 0,0);
        chess.addPieceForTest(blackQueen, 2,2);
        chess.addPieceForTest(blackRook, 2,4);
        chess.addPieceForTest(whiteBishop, 2,0);
        chess.addPieceForTest(blackRook2, 5,1);
        chess.addPieceForTest(blackRook3, 1,7);

        assertFalse(chess.isCheckMate());
    }

    // isStalemate() tests

    @Test
    void isStalemateTrue(){
        Board board = new Board(8,8);
        Chess chess = new Chess(board);
        King whiteKing = new King(PieceColour.WHITE);

        Queen blackQueen = new Queen(PieceColour.BLACK);

        chess.addPieceForTest(whiteKing, 0,0);
        chess.addPieceForTest(blackQueen, 2,1);

        // black just went, checks if white can make a move, if not, stalemate
        assertTrue(chess.isStalemate(blackQueen));
    }

    @Test
    void isStalemateFalseNotTurn(){
        Board board = new Board(8,8);
        Chess chess = new Chess(board);
        King whiteKing = new King(PieceColour.WHITE);

        Queen blackQueen = new Queen(PieceColour.BLACK);

        chess.addPieceForTest(whiteKing, 0,0);
        chess.addPieceForTest(blackQueen, 2,1);

        // white just went, checks if black can make a move
        assertFalse(chess.isStalemate(whiteKing));
    }

    @Test
    void isStalemateFalseCheckMate(){
        Board board = new Board(8,8);
        Chess chess = new Chess(board);
        King whiteKing = new King(PieceColour.WHITE);

        Queen blackQueen = new Queen(PieceColour.BLACK);
        Rook blackRook = new Rook(PieceColour.BLACK);

        chess.addPieceForTest(whiteKing, 0,0);
        chess.addPieceForTest(blackQueen, 1,1);
        chess.addPieceForTest(blackRook, 1,2);

        assertFalse(chess.isStalemate(blackQueen));
    }
}
