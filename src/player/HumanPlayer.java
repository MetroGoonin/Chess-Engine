package player;

import model.*;
import view.BoardPanel;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;

public class HumanPlayer extends MouseAdapter implements Player {
    private Consumer<EvalResult> playMove;
    private int color;
    private final BoardPanel boardPanel;
    private Game game;
    private static final String[] PROMOTION_NAMES = {"Queen", "Rook", "Bishop", "Knight"};
    private static final int[] PROMOTION_PIECES = {Board.QUEEN, Board.ROOK, Board.BISHOP, Board.KNIGHT};
    private Square selected;

    @Override
    public void requestMove(Game game, int color, Consumer<EvalResult> playMove) {
        this.color = color;
        this.playMove = playMove;
        this.game = game;
    }

    public HumanPlayer(BoardPanel boardPanel) {
        this.boardPanel = boardPanel;
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (playMove == null) {
            return; //nem mi vagyunk soron ugyhogy nincs ertelme a kattintasokat feldolgozni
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
                Move chosen = chooseMove(moves);
                clearSelection();
                Consumer<EvalResult> temp = playMove;
                playMove = null;
                temp.accept(new EvalResult(chosen,0));
                return;
            }
        }

        // kulonben: sajat babura kattintva azt jeloljuk ki, mashova kattintva torlunk
        Board board = game.getBoard();
        boolean ownPiece = board.getPieceByCode(row, col) * color > 0;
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

}
