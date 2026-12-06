package edu.univ.erp.ui.login;

import edu.univ.erp.controller.AuthController;
import edu.univ.erp.model.AuthResult;
import edu.univ.erp.ui.common.UITheme;
import edu.univ.erp.ui.common.UITheme.Palette;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class LoginCredentialsPage extends JFrame {

    private final String selectedRole;
    private Palette palette;
    private JLabel title;
    private JLabel subtitle;
    private JButton btnLogin;
    private JButton btnBack;
    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public LoginCredentialsPage(String role) {
        super("Login - " + role);
        this.selectedRole = role;

        UITheme.initIfNeeded();
        palette = UITheme.palette();

        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setContentPane(new JPanel(new MigLayout("align center center")) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, palette.bgStart, getWidth(), getHeight(), palette.bgEnd);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        });

        JPanel card = new JPanel(new MigLayout("wrap, fillx, insets 30 32 32 32", "[grow]", "[][]16[]16[]")) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(palette.cardBg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 24, 24));
                g2.setColor(palette.cardBorder);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 24, 24));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(420, 420));
        add(card);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        title = new JLabel("Login · " + selectedRole);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(palette.textPrimary);
        header.add(title, BorderLayout.WEST);
        card.add(header, "growx, gapbottom 8");

        subtitle = new JLabel("Enter your credentials to continue.");
        subtitle.setForeground(palette.textMuted);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        card.add(subtitle, "growx, gapbottom 10");

        txtUsername = new JTextField();
        txtUsername.putClientProperty("JTextField.placeholderText", "Username");
        styleField(txtUsername);
        card.add(txtUsername, "growx, h 46!");

        txtPassword = new JPasswordField();
        txtPassword.putClientProperty("JTextField.placeholderText", "Password");
        styleField(txtPassword);
        card.add(txtPassword, "growx, h 46!");

        btnLogin = buildPrimaryButton("Login");
        card.add(btnLogin, "growx, h 50!");

        btnBack = buildGhostButton("Back");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setOpaque(false);
        bottom.add(btnBack);
        card.add(bottom, "align center");

        btnBack.addActionListener(e -> {
            dispose();
            new RoleSelectionPage().setVisible(true);
        });

        btnLogin.addActionListener(e -> handleLogin(txtUsername.getText(), new String(txtPassword.getPassword())));
    }

    private JButton buildPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setBackground(palette.accent);
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(palette.accentSoft);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(palette.accent);
            }
        });
        return btn;
    }

    private JButton buildGhostButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(palette.cardBg);
        btn.setForeground(palette.textPrimary);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(palette.ghostBorder),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void styleField(JTextField field) {
        field.setBackground(palette.cardBg);
        field.setForeground(palette.textPrimary);
        field.setCaretColor(palette.textPrimary);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(palette.cardBorder),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        field.setOpaque(false);
    }

    private void handleLogin(String username, String password) {
        if (username.trim().isEmpty() || password.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        AuthResult res = AuthController.login(selectedRole, username, password);

        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage());
            navigateToDashboard(username, res.getUserId(), res.getRole());
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void navigateToDashboard(String username, int userId, String role) {
        SwingUtilities.invokeLater(() -> {
            if ("Admin".equalsIgnoreCase(role)) {
                new edu.univ.erp.ui.admin.AdminDashboard(username, userId, role).setVisible(true);
            } else if ("Student".equalsIgnoreCase(role)) {
                new edu.univ.erp.ui.student.StudentDashboard(username, userId, role).setVisible(true);
            } else if ("Instructor".equalsIgnoreCase(role)) {
                new edu.univ.erp.ui.instructor.InstructorDashboard(username, userId, role).setVisible(true);
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginCredentialsPage("Student").setVisible(true));
    }
}
