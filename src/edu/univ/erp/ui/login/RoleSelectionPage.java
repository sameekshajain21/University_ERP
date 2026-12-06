package edu.univ.erp.ui.login;

import edu.univ.erp.ui.common.UITheme;
import edu.univ.erp.ui.common.UITheme.Palette;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class RoleSelectionPage extends JFrame {

    private String selectedRole = null;
    private Palette palette;
    private JButton[] roleButtons;
    private JButton nextButton;
    private JLabel title;
    private JLabel subtitle;

    public RoleSelectionPage() {
        UITheme.initIfNeeded();
        palette = UITheme.palette();

        setTitle("Student Portal - Select Role");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Gradient Background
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

        JPanel card = new JPanel(new MigLayout("wrap, fillx, insets 30 32 32 32", "[grow]", "[][]16[]")) {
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
        card.setPreferredSize(new Dimension(520, 460));
        add(card);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        title = new JLabel("Choose your role");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(palette.textPrimary);
        header.add(title, BorderLayout.WEST);
        card.add(header, "growx, gapbottom 8");

        subtitle = new JLabel("Pick the experience tailored to you.");
        subtitle.setForeground(palette.textMuted);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        card.add(subtitle, "growx, gapbottom 14");

        JButton studentButton = createRoleButton("Student");
        JButton instructorButton = createRoleButton("Instructor");
        JButton adminButton = createRoleButton("Admin");

        card.add(studentButton, "growx, h 64!");
        card.add(instructorButton, "growx, h 64!");
        card.add(adminButton, "growx, h 64!, gapbottom 18");

        roleButtons = new JButton[]{studentButton, instructorButton, adminButton};

        studentButton.addActionListener(e -> {
            selectedRole = "Student";
            highlightSelected(studentButton, roleButtons);
        });

        instructorButton.addActionListener(e -> {
            selectedRole = "Instructor";
            highlightSelected(instructorButton, roleButtons);
        });

        adminButton.addActionListener(e -> {
            selectedRole = "Admin";
            highlightSelected(adminButton, roleButtons);
        });

        nextButton = buildPrimaryButton("Continue");
        nextButton.addActionListener(e -> {
            if (selectedRole == null) {
                JOptionPane.showMessageDialog(this,
                        "Please select a role first.",
                        "Select Role",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            dispose();
            new LoginCredentialsPage(selectedRole).setVisible(true);
        });

        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.add(nextButton);
        card.add(footer, "align center");
    }

    private JButton createRoleButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setForeground(palette.textPrimary);
        btn.setBackground(palette.cardBg);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder());
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!btn.getBackground().equals(palette.accent)) {
                    btn.setBackground(palette.cardBorder);
                    btn.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!btn.getBackground().equals(palette.accent)) {
                    btn.setBackground(palette.cardBg);
                    btn.repaint();
                }
            }
        });

        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, c.getWidth(), c.getHeight(), 18, 18));
                super.paint(g, c);
                g2.dispose();
            }
        });

        return btn;
    }

    private JButton buildPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setBackground(palette.accent);
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(12, 30, 12, 30));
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

    private void highlightSelected(JButton selected, JButton[] others) {
        selected.setBackground(palette.accent);
        selected.setForeground(Color.BLACK);

        for (JButton btn : others) {
            if (btn != selected) {
                btn.setBackground(palette.cardBg);
                btn.setForeground(palette.textPrimary);
            }
        }
        for (JButton btn : others) {
            btn.repaint();
        }
        selected.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RoleSelectionPage().setVisible(true));
    }
}
