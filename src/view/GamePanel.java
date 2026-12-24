package view;

import controller.MouseController;
import model.Board;
import model.Game;

import javax.swing.*;

public class GamePanel extends JPanel {
    public GamePanel() {
        Game game = new Game();
        BoardPanel boardPanel = new BoardPanel(game);
        MouseController mouseController = new MouseController(boardPanel,game);
        boardPanel.addMouseListener(mouseController);
        add(boardPanel);
    }
}