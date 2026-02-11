package ui;

import dao.QuestionDAO;
import model.Level;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class AdminFrame extends JFrame {
    private final QuestionDAO dao = new QuestionDAO();

    public AdminFrame() {
        super("Admin - Question Management");
        setSize(700, 400);
        setLocationRelativeTo(null);

        JComboBox<Level> difficulty = new JComboBox<>(Level.values());
        JTextField points = new JTextField("3");
        JTextField correct = new JTextField("A");
        JTextField deleteId = new JTextField();

        JTextArea qText = new JTextArea(3, 40);
        JTextField a = new JTextField();
        JTextField b = new JTextField();
        JTextField c = new JTextField();
        JTextField d = new JTextField();

        JTextArea msg = new JTextArea();
        msg.setEditable(false);

        JButton add = new JButton("Add Question");
        add.addActionListener(e -> {
            try {
                dao.add(
                        (Level) difficulty.getSelectedItem(),
                        qText.getText().trim(),
                        a.getText().trim(), b.getText().trim(), c.getText().trim(), d.getText().trim(),
                        correct.getText().trim().toUpperCase().charAt(0),
                        Integer.parseInt(points.getText().trim())
                );
                msg.setText("Added.");
            } catch (SQLException ex) {
                msg.setText("DB error: " + ex.getMessage());
            } catch (Exception ex) {
                msg.setText("Input error: " + ex.getMessage());
            }
        });

        JButton del = new JButton("Delete by ID");
        del.addActionListener(e -> {
            try {
                dao.delete(Integer.parseInt(deleteId.getText().trim()));
                msg.setText("Deleted (if it existed).");
            } catch (Exception ex) {
                msg.setText("Error: " + ex.getMessage());
            }
        });

        JPanel top = new JPanel(new GridLayout(0,2,8,8));
        top.add(new JLabel("Difficulty")); top.add(difficulty);
        top.add(new JLabel("Points (1..5)")); top.add(points);
        top.add(new JLabel("Correct (A/B/C/D)")); top.add(correct);
        top.add(new JLabel("Question Text")); top.add(new JScrollPane(qText));
        top.add(new JLabel("Option A")); top.add(a);
        top.add(new JLabel("Option B")); top.add(b);
        top.add(new JLabel("Option C")); top.add(c);
        top.add(new JLabel("Option D")); top.add(d);

        JPanel bottom = new JPanel(new GridLayout(0,2,8,8));
        bottom.add(add); bottom.add(new JLabel(""));
        bottom.add(new JLabel("Delete Question ID")); bottom.add(deleteId);
        bottom.add(del); bottom.add(new JLabel(""));

        setLayout(new BorderLayout(10,10));
        add(top, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        add(new JScrollPane(msg), BorderLayout.EAST);
    }
}
