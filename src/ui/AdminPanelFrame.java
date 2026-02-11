package ui;

import dao.AttemptDAO;
import dao.QuestionDAO;
import model.Level;
import model.Question;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class AdminPanelFrame extends JFrame {

    private final QuestionDAO questionDAO = new QuestionDAO();
    private final AttemptDAO attemptDAO = new AttemptDAO();

    private final DefaultListModel<Question> questionModel = new DefaultListModel<>();
    private final JList<Question> questionList = new JList<>(questionModel);

    public AdminPanelFrame(String adminUser) {
        super("Admin Panel - Logged in as " + adminUser);
        setSize(900, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Quiz Management", buildQuizManagementTab());
        tabs.add("Report Management", buildReportTab());

        add(tabs);
        refreshQuestionList();
    }

    private JPanel buildQuizManagementTab() {
        JPanel root = new JPanel(new BorderLayout(10,10));
        root.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        // Left: list
        questionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        questionList.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel l = new JLabel();
            l.setOpaque(true);
            l.setText("[" + value.getDifficulty() + "] ID " + value.getQuestionId() + " - " + value.getText());
            l.setBackground(isSelected ? new Color(220,220,255) : Color.WHITE);
            return l;
        });

        JScrollPane left = new JScrollPane(questionList);
        left.setPreferredSize(new Dimension(420, 0));
        root.add(left, BorderLayout.WEST);

        // Right: form
        JComboBox<Level> difficulty = new JComboBox<>(Level.values());
        JTextField points = new JTextField("3");
        JTextField correct = new JTextField("A");

        JTextArea qText = new JTextArea(3, 30);
        JTextField a = new JTextField();
        JTextField b = new JTextField();
        JTextField c = new JTextField();
        JTextField d = new JTextField();

        JLabel msg = new JLabel(" ");
        msg.setForeground(Color.RED);

        // When selecting a question, load into fields
        questionList.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            Question q = questionList.getSelectedValue();
            if (q == null) return;

            difficulty.setSelectedItem(q.getDifficulty());
            points.setText(String.valueOf(q.getPoints()));
            correct.setText(String.valueOf(q.getCorrect()));
            qText.setText(q.getText());
            a.setText(q.getA());
            b.setText(q.getB());
            c.setText(q.getC());
            d.setText(q.getD());
            msg.setText("Loaded question ID " + q.getQuestionId() + " for update.");
        });

        JButton addBtn = new JButton("Add");
        addBtn.addActionListener(e -> {
            try {
                questionDAO.add(
                        (Level) difficulty.getSelectedItem(),
                        qText.getText().trim(),
                        a.getText().trim(), b.getText().trim(), c.getText().trim(), d.getText().trim(),
                        correct.getText().trim().toUpperCase().charAt(0),
                        Integer.parseInt(points.getText().trim())
                );
                msg.setForeground(new Color(0,128,0));
                msg.setText("Added.");
                refreshQuestionList();
            } catch (Exception ex) {
                msg.setForeground(Color.RED);
                msg.setText("Add error: " + ex.getMessage());
            }
        });

        JButton updateBtn = new JButton("Update Selected");
        updateBtn.addActionListener(e -> {
            Question selected = questionList.getSelectedValue();
            if (selected == null) {
                msg.setForeground(Color.RED);
                msg.setText("Select a question to update.");
                return;
            }
            try {
                questionDAO.update(
                        selected.getQuestionId(),
                        (Level) difficulty.getSelectedItem(),
                        qText.getText().trim(),
                        a.getText().trim(), b.getText().trim(), c.getText().trim(), d.getText().trim(),
                        correct.getText().trim().toUpperCase().charAt(0),
                        Integer.parseInt(points.getText().trim())
                );
                msg.setForeground(new Color(0,128,0));
                msg.setText("Updated ID " + selected.getQuestionId());
                refreshQuestionList();
            } catch (Exception ex) {
                msg.setForeground(Color.RED);
                msg.setText("Update error: " + ex.getMessage());
            }
        });

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.addActionListener(e -> {
            Question selected = questionList.getSelectedValue();
            if (selected == null) {
                msg.setForeground(Color.RED);
                msg.setText("Select a question to delete.");
                return;
            }
            int ok = JOptionPane.showConfirmDialog(this,
                    "Delete question ID " + selected.getQuestionId() + "?",
                    "Confirm", JOptionPane.YES_NO_OPTION);

            if (ok != JOptionPane.YES_OPTION) return;

            try {
                questionDAO.delete(selected.getQuestionId());
                msg.setForeground(new Color(0,128,0));
                msg.setText("Deleted ID " + selected.getQuestionId());
                refreshQuestionList();
            } catch (SQLException ex) {
                msg.setForeground(Color.RED);
                msg.setText("Delete error: " + ex.getMessage());
            }
        });

        JButton refreshBtn = new JButton("Refresh List");
        refreshBtn.addActionListener(e -> refreshQuestionList());

        JPanel form = new JPanel(new GridLayout(0,2,8,8));
        form.add(new JLabel("Difficulty")); form.add(difficulty);
        form.add(new JLabel("Points (1..5)")); form.add(points);
        form.add(new JLabel("Correct (A/B/C/D)")); form.add(correct);
        form.add(new JLabel("Question Text")); form.add(new JScrollPane(qText));
        form.add(new JLabel("Option A")); form.add(a);
        form.add(new JLabel("Option B")); form.add(b);
        form.add(new JLabel("Option C")); form.add(c);
        form.add(new JLabel("Option D")); form.add(d);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(refreshBtn);

        JPanel right = new JPanel(new BorderLayout(10,10));
        right.add(form, BorderLayout.CENTER);
        right.add(buttons, BorderLayout.NORTH);
        right.add(msg, BorderLayout.SOUTH);

        root.add(right, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildReportTab() {
        JPanel root = new JPanel(new BorderLayout(10,10));
        root.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JTextArea area = new JTextArea();
        area.setEditable(false);

        JButton statsBtn = new JButton("Load Quiz Statistics");
        statsBtn.addActionListener(e -> {
            Map<String, String> stats = attemptDAO.overallStats();
            StringBuilder sb = new StringBuilder("=== Quiz Statistics ===\n\n");
            for (Map.Entry<String, String> entry : stats.entrySet()) {
                sb.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
            }
            area.setText(sb.toString());
        });

        JTextField competitorId = new JTextField();
        JButton playerBtn = new JButton("View Player Report");
        playerBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(competitorId.getText().trim());
                area.setText(attemptDAO.playerReport(id));
            } catch (Exception ex) {
                area.setText("Enter a valid Competitor ID.");
            }
        });

        JPanel top = new JPanel(new GridLayout(0,4,10,10));
        top.add(statsBtn);
        top.add(new JLabel("Competitor ID:"));
        top.add(competitorId);
        top.add(playerBtn);

        root.add(top, BorderLayout.NORTH);
        root.add(new JScrollPane(area), BorderLayout.CENTER);
        return root;
    }

    private void refreshQuestionList() {
        questionModel.clear();
        try {
            List<Question> all = questionDAO.findAll();
            for (Question q : all) questionModel.addElement(q);
        } catch (SQLException e) {
            questionModel.addElement(new Question(0, Level.BEGINNER,
                    "DB error: " + e.getMessage(),
                    "-", "-", "-", "-", 'A', 1));
        }
    }
}
