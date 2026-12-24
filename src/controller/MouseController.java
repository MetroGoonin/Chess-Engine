package controller;

import model.Board;
import model.Game;
import model.Move;
import model.Square;
import view.BoardPanel;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class MouseController extends MouseAdapter {
    private final BoardPanel boardPanel;
    private final Game game;
    private static final String[] PROMOTION_NAMES = {"Queen", "Rook", "Bishop", "Knight"};
    private static final int[] PROMOTION_PIECES = {Board.QUEEN, Board.ROOK, Board.BISHOP, Board.KNIGHT};
    private Square selected;
    public MouseController(BoardPanel boardPanel, Game game){
        this.boardPanel = boardPanel;
        this.game = game;
    }
    @Override
    public void mousePressed(MouseEvent e) {
        if (game.getStatus() != 1) {
            return; // vege a jatseknak, nem lehet lepni
        }
        int row = boardPanel.toRow(e.getY());
        int col = boardPanel.toColumn(e.getX());
        if (row == -1 || col == -1) { // a kereten kattintott
            clearSelection();
            return;
        }
        Square clicked = new Square(row, col);

        // masodik kattintas egy legalis celmezore: lepunk
        if (selected != null) {
            List<Move> moves = game.getMoves(selected, clicked);
            if (!moves.isEmpty()) {
                game.playMove(chooseMove(moves));
                clearSelection();
                showResultIfGameOver();
                return;
            }
        }

        // kulonben: sajat babura kattintva azt jeloljuk ki, mashova kattintva torlunk
        Board board = game.getBoard();
        boolean ownPiece = board.getPieceByCode(row, col) * board.getUpNext() > 0;
        if (ownPiece && !clicked.equals(selected)) {
            select(clicked);
        } else {
            clearSelection();
        }
    }

    private void select(Square square) {
        selected = square;
        boardPanel.setSelectedSquare(square);
        boardPanel.setTargetSquares(game.getMoveSquares(square));
    }

    private void clearSelection() {
        selected = null;
        boardPanel.setSelectedSquare(null);
        boardPanel.setTargetSquares(List.of());
    }
    private Move chooseMove(List<Move> moves) {
        if (moves.size() == 1) {
            return moves.get(0);
        }
        int choice = JOptionPane.showOptionDialog(boardPanel, "Choose a piece to promote to", "Promotion",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null,
                PROMOTION_NAMES, PROMOTION_NAMES[0]);
        int wanted = PROMOTION_PIECES[Math.max(choice, 0)]; // ablak bezarasa (-1) = queen
        return moves.stream()
                .filter(move -> Math.abs(move.getPromotionPiece()) == wanted)
                .findFirst()
                .orElse(moves.get(0));
    }

    private void showResultIfGameOver() {
        int status = game.getStatus();
        if (status == 2) {
            // matt: aki most kovetkezne, az vesztett
            String winner = game.getBoard().getUpNext() == 1 ? "Black" : "White";
            JOptionPane.showMessageDialog(boardPanel, "Checkmate! " + winner + " wins.");
        } else if (status == 3) {
            JOptionPane.showMessageDialog(boardPanel, "Stalemate, draw.");

        }
    }
}