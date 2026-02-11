package ui;

import service.Manager;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    public MainFrame(Manager manager) {
        super("Competition Quiz Manager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(520, 220);
        setLocationRelativeTo(null);

        JButton playerBtn = new JButton("Player: Take Quiz");
        JButton reportBtn = new JButton("View Final Report");
        JButton lookupBtn = new JButton("Lookup Competitor ID");
        JButton adminBtn  = new JButton("Admin: Manage Questions");

        playerBtn.addActionListener(e -> new PlayerQuizFrame().setVisible(true));
        reportBtn.addActionListener(e -> new ReportFrame(manager).setVisible(true));
        lookupBtn.addActionListener(e -> new LookupFrame(manager).setVisible(true));
        adminBtn.addActionListener(e -> new AdminFrame().setVisible(true));

        JPanel p = new JPanel(new GridLayout(2, 2, 10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        p.add(playerBtn); p.add(reportBtn); p.add(lookupBtn); p.add(adminBtn);

        add(p);
    }
}
