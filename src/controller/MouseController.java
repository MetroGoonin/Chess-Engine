package controller;

import model.Board;
import model.Move;
import model.Square;
import view.BoardPanel;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MouseController extends MouseAdapter {
    private final BoardPanel boardPanel;
    private final Board board;
    private Square selected;
    public MouseController(BoardPanel boardPanel, Board board){
        this.boardPanel = boardPanel;
        this.board = board;
    }
    @Override
    public void mousePressed(MouseEvent e) {
        int row = boardPanel.toRow(e.getY());
        int col = boardPanel.toColumn(e.getX());
        if (row == -1 || col == -1) { // a tablan kivuli kattintas
            selected = null;
            boardPanel.setSelectedSquare(null);
            return;
        }
        Square clicked = new Square(row, col);
        if (selected == null) {
            // elso kattintas: csak babut lehet kijelolni
            if (board.getPieceByCode(row, col) != Board.EMPTY) {
                selected = clicked;
                boardPanel.setSelectedSquare(selected);
            }
        } else {
            // masodik kattintas: ugyanarra = megse, mashova = lepes
            if (!clicked.equals(selected)) {
                Move move = new Move(selected,clicked,board.getPieceByCode(selected.row(),selected.col()),board.getPieceByCode(clicked.row(),clicked.col()));
                board.makeMove(move);
            }
            selected = null;
            boardPanel.setSelectedSquare(null); // ez a repaint-et is meghivja
        }
    }
}
