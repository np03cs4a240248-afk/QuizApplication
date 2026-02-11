package ui;

import dao.AdminDAO;
import dao.PlayerDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final PlayerDAO playerDAO = new PlayerDAO();
    private final AdminDAO adminDAO = new AdminDAO();

    public LoginFrame() {
        super("Quiz System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(520, 360);
        setLocationRelativeTo(null);

        setLookAndFeel();
        setContentPane(buildUI());
    }

    private void setLookAndFeel() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {}
    }

    private JComponent buildUI() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(new Color(245, 247, 251));

        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 235), 1, true),
                new EmptyBorder(18, 18, 18, 18)
        ));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Competition Quiz");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Login to continue");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(new Color(100, 110, 125));
        subtitle.setBorder(new EmptyBorder(4, 0, 14, 0));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<String> roleBox = new JComboBox<>(new String[]{"Player", "Admin"});
        roleBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        roleBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField username = new JTextField();
        username.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JPasswordField password = new JPasswordField();
        password.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        password.setEchoChar('•');

        JCheckBox show = new JCheckBox("Show password");
        show.setOpaque(false);
        show.setForeground(new Color(100, 110, 125));
        show.setAlignmentX(Component.LEFT_ALIGNMENT);
        show.addActionListener(e -> password.setEchoChar(show.isSelected() ? (char) 0 : '•'));

        JLabel msg = new JLabel(" ");
        msg.setForeground(new Color(185, 28, 28));
        msg.setFont(new Font("SansSerif", Font.PLAIN, 12));
        msg.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton loginBtn = new JButton("Login");
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setFocusPainted(false);
        loginBtn.setBackground(new Color(37, 99, 235));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        loginBtn.setBorder(new EmptyBorder(10, 14, 10, 14));
        loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JButton signupBtn = new JButton("Don’t have an account? Sign up");
        signupBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        signupBtn.setFocusPainted(false);
        signupBtn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        signupBtn.setForeground(new Color(37, 99, 235));
        signupBtn.setBorderPainted(false);
        signupBtn.setContentAreaFilled(false);
        signupBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));


        // Show signup only for Player
        roleBox.addActionListener(e -> signupBtn.setVisible("Player".equals(roleBox.getSelectedItem())));
        signupBtn.setVisible(true);

        loginBtn.addActionListener(e -> {
            msg.setText(" ");

            String role = (String) roleBox.getSelectedItem();
            String u = username.getText().trim();
            String p = new String(password.getPassword());

            if (u.isBlank() || p.isBlank()) {
                msg.setText("Please enter username and password.");
                return;
            }

            try {
                if ("Admin".equals(role)) {
                    boolean ok = adminDAO.authenticate(u, p);
                    if (!ok) {
                        msg.setText("Invalid admin credentials.");
                        return;
                    }
                    dispose();
                    new AdminPanelFrame(u).setVisible(true);
                } else {
                    Integer playerId = playerDAO.login(u, p);
                    if (playerId == null) {
                        msg.setText("Invalid username or password.");
                        return;
                    }
                    dispose();
                    new PlayerHomeFrame(playerId).setVisible(true);
                }
            } catch (Exception ex) {
                msg.setText("Error: " + ex.getMessage());
            }
        });

        signupBtn.addActionListener(e -> new SignupDialog(this, playerDAO).setVisible(true));

        card.add(title);
        card.add(subtitle);

        card.add(label("Role"));
        card.add(roleBox);
        card.add(Box.createVerticalStrut(10));

        card.add(label("Username"));
        card.add(username);
        card.add(Box.createVerticalStrut(10));

        card.add(label("Password"));
        card.add(password);
        card.add(Box.createVerticalStrut(8));

        card.add(show);
        card.add(Box.createVerticalStrut(12));

        card.add(loginBtn);
        card.add(Box.createVerticalStrut(6));
        card.add(signupBtn);
        card.add(Box.createVerticalStrut(10));
        card.add(msg);

        root.add(card);
        return root;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(new Color(20, 24, 31));
        l.setBorder(new EmptyBorder(0, 0, 4, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    // --------- Small signup dialog (simple) ---------
    private static class SignupDialog extends JDialog {
        public SignupDialog(JFrame parent, PlayerDAO dao) {
            super(parent, "Create Account", true);
            setSize(420, 300);
            setLocationRelativeTo(parent);

            JPanel p = new JPanel();
            p.setBorder(new EmptyBorder(16,16,16,16));
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

            JTextField fullName = new JTextField();
            JTextField username = new JTextField();
            JPasswordField password = new JPasswordField();

            fullName.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            username.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            password.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

            JLabel msg = new JLabel(" ");
            msg.setForeground(new Color(185, 28, 28));

            JButton create = new JButton("Create");
            create.setBackground(new Color(37, 99, 235));
            create.setForeground(Color.WHITE);
            create.setFocusPainted(false);

            create.addActionListener(e -> {
                msg.setText(" ");
                try {
                    String f = fullName.getText().trim();
                    String u = username.getText().trim();
                    String pw = new String(password.getPassword());

                    if (f.isBlank() || u.isBlank() || pw.isBlank()) {
                        msg.setText("All fields are required.");
                        return;
                    }
                    if (pw.length() < 6) {
                        msg.setText("Password must be at least 6 characters.");
                        return;
                    }
                    if (dao.usernameExists(u)) {
                        msg.setText("Username already exists.");
                        return;
                    }

                    dao.signup(u, pw, f);
                    msg.setForeground(new Color(21, 128, 61));
                    msg.setText("Account created. You can login now.");
                } catch (Exception ex) {
                    msg.setForeground(new Color(185, 28, 28));
                    msg.setText("Error: " + ex.getMessage());
                }
            });

            p.add(new JLabel("Full Name"));
            p.add(fullName);
            p.add(Box.createVerticalStrut(10));

            p.add(new JLabel("Username"));
            p.add(username);
            p.add(Box.createVerticalStrut(10));

            p.add(new JLabel("Password"));
            p.add(password);
            p.add(Box.createVerticalStrut(12));

            p.add(create);
            p.add(Box.createVerticalStrut(10));
            p.add(msg);

            setContentPane(p);
        }
    }
}
