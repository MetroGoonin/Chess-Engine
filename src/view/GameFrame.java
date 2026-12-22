package view;

import javax.swing.*;
import java.awt.*;

public class GameFrame extends JFrame {

    public GameFrame(int width, int height) {
        setTitle("Chess");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());
        ImageIcon icon = new ImageIcon("Assets/icon.png");
        setIconImage(icon.getImage());
        // macOS-en a Dock ikont csak igy lehet beallitani
        if (Taskbar.isTaskbarSupported()
                && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
            Taskbar.getTaskbar().setIconImage(icon.getImage());
        }

        add(new GamePanel());
        pack();                       // a panel preferredSize-a alapjan meretez
        setLocationRelativeTo(null);  // pack utan, kulonben rossz helyre kozepez
        setVisible(true);             // legvegen, amikor minden kesz
    }
}