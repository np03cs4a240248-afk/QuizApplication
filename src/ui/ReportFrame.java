package ui;

import service.Manager;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class ReportFrame extends JFrame {
    public ReportFrame(Manager manager) {
        super("Final Report");
        setSize(750, 520);
        setLocationRelativeTo(null);

        JTextArea area = new JTextArea();
        area.setEditable(false);

        JButton refresh = new JButton("Refresh From DB");
        refresh.addActionListener(e -> {
            try {
                manager.refreshFromDB();
                area.setText(manager.finalReport());
            } catch (SQLException ex) {
                area.setText("Database error: " + ex.getMessage());
            }
        });

        setLayout(new BorderLayout(10,10));
        add(refresh, BorderLayout.NORTH);
        add(new JScrollPane(area), BorderLayout.CENTER);
    }
}
