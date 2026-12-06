package edu.univ.erp.ui.admin;

import edu.univ.erp.ui.common.UITheme;
import edu.univ.erp.ui.common.UITheme.Palette;
import edu.univ.erp.ui.login.RoleSelectionPage;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.HashMap;
import java.util.Map;

public class AdminDashboard extends JFrame {

    private final int userId;
    private JPanel contentPanel;
    private final HashMap<String, JButton> menuButtons = new HashMap<>();
    private String activePage = "";
    private Palette palette;
    private JLabel titleLabel;
    private JLabel subtitleLabel;
    private JButton logoutButton;

    public AdminDashboard(String username, int userId, String role) {
        super("Admin Dashboard");
        this.userId = userId;
        initUI();
    }

    private void initUI() {
        UITheme.initIfNeeded();
        palette = UITheme.palette();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, palette.bgStart, getWidth(), getHeight(), palette.bgEnd);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setOpaque(false);
        setContentPane(root);

        /* ========== LEFT PANEL (Frosted Glass) ========== */
        JPanel leftPanel = new JPanel(new MigLayout("wrap 1, gapy 12, insets 22 12 22 12", "[grow, fill]", "[][]30[]push[]")) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(palette.cardBg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.setColor(palette.cardBorder);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        leftPanel.setOpaque(false);
        leftPanel.setPreferredSize(new Dimension(290, 0));

        // Header with logo + toggle
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel logoLabel = new JLabel("ADMIN");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logoLabel.setForeground(palette.textPrimary);
        header.add(logoLabel, BorderLayout.WEST);
        leftPanel.add(header, "growx");

        titleLabel = logoLabel;
        subtitleLabel = new JLabel("Courses · Sections · Settings");
        subtitleLabel.setForeground(palette.textMuted);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        leftPanel.add(subtitleLabel, "growx, gapbottom 10");

        /* ===== MENU ITEMS ===== */
        createMenuButton(leftPanel, "Add Users");
        createMenuButton(leftPanel, "Add Courses");
        createMenuButton(leftPanel, "Add Section & Assign Instructor");
        createMenuButton(leftPanel, "Add Class Timings");
        createMenuButton(leftPanel, "Manage Settings");

        /* ===== LOGOUT BUTTON ===== */
        logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        logoutButton.setForeground(new Color(220, 80, 80));
        logoutButton.setBackground(palette.cardBg);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorder(BorderFactory.createEmptyBorder(11, 18, 11, 18));
        logoutButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addHoverEffect(logoutButton, palette.cardBg, palette.cardBorder);
        logoutButton.addActionListener(e -> {
            dispose();
            new RoleSelectionPage().setVisible(true);
        });

        leftPanel.add(logoutButton, "dock south, align center, gapbottom 10");
        add(leftPanel, BorderLayout.WEST);

        /* ========== CENTER CONTENT ========== */
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setOpaque(false);
        add(contentPanel, BorderLayout.CENTER);

        openFirstPage();
    }

    private void createMenuButton(JPanel parent, String name) {
        JButton btn = new JButton(name);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setForeground(palette.textPrimary);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(12, 18, 12, 18));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> {
            updateActiveMenu(name);
            switch (name) {
                case "Add Users" -> loadPage(new AddUsersPanel(this, userId));
                case "Add Courses" -> loadPage(new AddCoursesPanel(this, userId));
                case "Add Section & Assign Instructor" -> loadPage(new CreateSectionPanel(this, userId));
                case "Add Class Timings" -> loadPage(new AddTimingPanel(this, userId));
                case "Manage Settings" -> loadPage(new ChangeSettingsPanel(this, userId));
            }
        });

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!activePage.equals(name)) {
                    btn.setForeground(palette.accent);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!activePage.equals(name)) {
                    btn.setForeground(palette.textPrimary);
                }
            }
        });

        parent.add(btn, "growx");
        menuButtons.put(name, btn);
    }

    private void updateActiveMenu(String name) {
        activePage = name;
        for (Map.Entry<String, JButton> entry : menuButtons.entrySet()) {
            JButton button = entry.getValue();
            if (entry.getKey().equals(name)) {
                button.setForeground(palette.accent);
                button.setFont(button.getFont().deriveFont(Font.BOLD));
            } else {
                button.setForeground(palette.textPrimary);
                button.setFont(button.getFont().deriveFont(Font.PLAIN));
            }
        }
    }

    private void loadPage(JComponent page) {
        page.setOpaque(false);
        contentPanel.removeAll();
        contentPanel.add(page, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void openFirstPage() {
        String firstPage = "Add Users";
        updateActiveMenu(firstPage);
        loadPage(new AddUsersPanel(this, userId));
    }

    private void addHoverEffect(JButton button, Color normalColor, Color hoverColor) {
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(normalColor);
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminDashboard("admin", 1, "Admin").setVisible(true));
    }
}
