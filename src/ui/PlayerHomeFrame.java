package ui;

import dao.PlayerDAO;

import javax.swing.*;
import java.awt.*;

public class PlayerHomeFrame extends JFrame {
    public PlayerHomeFrame(int playerId) {
        super("Player Home");
        setSize(450, 220);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel nameLabel = new JLabel("Welcome!");
        JButton play = new JButton("Play Quiz");
        JButton logout = new JButton("Logout");

        try {
            String fullName = new PlayerDAO().getFullName(playerId);
            nameLabel.setText("Welcome, " + fullName + " (Player ID " + playerId + ")");
        } catch (Exception ignored) {}

        play.addActionListener(e -> new PlayerQuizFrame(playerId).setVisible(true));
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        JPanel p = new JPanel(new GridLayout(0,1,10,10));
        p.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        p.add(nameLabel);
        p.add(play);
        p.add(logout);

        add(p);
    }
}
