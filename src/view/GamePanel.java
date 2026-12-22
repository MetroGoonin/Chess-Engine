package view;

import model.Board;
import view.BoardPanel;

import javax.swing.*;

public class GamePanel extends JPanel {
    public GamePanel() {
        Board board = new Board();
        add(new BoardPanel(board));
    }
}