package view;

import controller.MouseController;
import model.Board;

import javax.swing.*;

public class GamePanel extends JPanel {
    public GamePanel() {
        Board board = new Board();
        BoardPanel boardPanel = new BoardPanel(board);
        MouseController mouseController = new MouseController(boardPanel,board);
        boardPanel.addMouseListener(mouseController);
        add(boardPanel);
    }
}