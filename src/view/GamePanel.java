package view;

import controller.GameController;
import model.Game;

import javax.swing.*;
import java.awt.*;

public class GamePanel extends JPanel {
    public GamePanel() {
        Game game = new Game();
        BoardPanel boardPanel = new BoardPanel(game);
        GameController gameController = new GameController(boardPanel,game);
        add(boardPanel);
    }
}