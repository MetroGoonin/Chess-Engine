package controller;

import model.Board;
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
        if (row == -1 || col == -1) {
            return; // a kereten kattintott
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
                board.movePiece(selected, clicked);
            }
            selected = null;
            boardPanel.setSelectedSquare(null); // ez a repaint-et is meghivja
        }
    }
}
