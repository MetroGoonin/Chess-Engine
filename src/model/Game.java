package model;

import java.util.ArrayList;
import java.util.List;

public class Game {
    private final Board board;
    private int status; // 1 = ongoing, 2 = checkmate, 3 = stalemate
    private List<Move> legalMoves;
    private final List<Move> moveHistory;
    private boolean inCheck;
    public Game(){
        board = new Board();
        status = 1;
        legalMoves = MoveGenerator.getLegalMoves(board);
        moveHistory = new ArrayList<>();
    }
    public Board getBoard() {
        return board;
    }

    public int getStatus() {
        return status;
    }

    public boolean isInCheck() {
        return inCheck;
    }
    public void playMove(Move move){
        if(status != 1) //game is over
            return;
        if (!legalMoves.contains(move)) return;
        board.makeMove(move);
        moveHistory.add(move);
        legalMoves = MoveGenerator.getLegalMoves(board);
        inCheck = MoveGenerator.isKingInCheck(board);
        boolean hasLegalMoves = !legalMoves.isEmpty();
        if(inCheck && !hasLegalMoves)
            status = 2;
        if(!inCheck && !hasLegalMoves)
            status = 3;
    }

    public List<Square> getMoveSquares(Square from){
        return legalMoves.stream()
                .filter(move -> move.getFrom().equals(from))
                .map(Move::getTo)
                .distinct()   // promotion-nel 4 lepes megy ugyanarra a mezore
                .toList();
    }
    public List<Move> getMoves(Square from, Square to) {
        return legalMoves.stream()
                .filter(move -> move.getFrom().equals(from) && move.getTo().equals(to))
                .toList();
    }

    public Move getLastMove() {
        if(moveHistory.isEmpty())
            return null;
        return moveHistory.getLast();
    }
    public List<Move> getLegalMoves() {
        return legalMoves;
    }
}
