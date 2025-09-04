package com.jp;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class SpaceShooter2D {

    // ====== Entry Point ======
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("2D Space Shooter - JP Edition");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setResizable(true);
            // Get monitor resolution
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            GamePanel panel = new GamePanel(screenSize.width, (int) (screenSize.height *0.8));
            f.setContentPane(panel);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
            panel.start();
        });
    }



}

