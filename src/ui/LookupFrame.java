package ui;

import service.Manager;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LookupFrame extends JFrame {
    public LookupFrame(Manager manager) {
        super("Lookup Competitor");
        setSize(500, 180);
        setLocationRelativeTo(null);

        JTextField idField = new JTextField();
        JTextArea output = new JTextArea();
        output.setEditable(false);

        JButton btn = new JButton("Lookup");
        btn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                output.setText(manager.shortDetailsById(id));
            } catch (NumberFormatException ex) {
                output.setText("Please enter a valid integer Competitor ID.");
            } catch (SQLException ex) {
                output.setText("Database error: " + ex.getMessage());
            }
        });

        setLayout(new BorderLayout(10,10));
        add(new JLabel("Competitor ID:"), BorderLayout.NORTH);
        add(idField, BorderLayout.CENTER);
        add(btn, BorderLayout.EAST);
        add(new JScrollPane(output), BorderLayout.SOUTH);
    }
}
