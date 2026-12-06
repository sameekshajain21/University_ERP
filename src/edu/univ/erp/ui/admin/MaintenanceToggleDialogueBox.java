package edu.univ.erp.ui.admin;

import edu.univ.erp.controller.AdminController;
import edu.univ.erp.model.AddOperationResult;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class MaintenanceToggleDialogueBox extends JDialog {

    private final int adminId;

    private final JToggleButton toggle = new JToggleButton();
    private final JButton btnSave = new JButton("Save Changes");
    private final JButton btnCancel = new JButton("Cancel");

    // Modern Color Palette
    private final Color textColor = Color.WHITE;
    private final Color accentColor = new Color(0, 150, 255);
    private final Color successColor = new Color(76, 175, 80);
    private final Color dangerColor = new Color(244, 67, 54);
    private final Color borderColor = new Color(255, 255, 255, 80);

    public MaintenanceToggleDialogueBox(Component owner, int adminId) {
        super(SwingUtilities.getWindowAncestor(owner), "System Maintenance", ModalityType.APPLICATION_MODAL);
        this.adminId = adminId;
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        initUI();
        pack();
        setSize(600, 400);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        loadCurrentState();
    }

    /* ================= UI ================= */

    private void initUI() {
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(36, 59, 85, 220));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 25, 25));
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 25, 25));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(30, 40, 30, 40));
        setContentPane(card);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;

        // --- Icon ---
        JLabel iconLabel = new JLabel("⚙️", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        gbc.insets = new Insets(0, 0, 15, 0);
        card.add(iconLabel, gbc);

        // --- Title ---
        JLabel title = new JLabel("Maintenance Mode", SwingConstants.CENTER);
        title.setFont(new Font("Poppins", Font.BOLD, 28));
        title.setForeground(textColor);
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(title, gbc);

        // --- Subtitle ---
        JLabel subtitle = new JLabel("<html><center>Enable this to prevent students and instructors<br>from accessing the system during updates.</center></html>", SwingConstants.CENTER);
        subtitle.setFont(new Font("Poppins", Font.PLAIN, 14));
        subtitle.setForeground(textColor.brighter());
        gbc.insets = new Insets(0, 0, 30, 0);
        card.add(subtitle, gbc);

        // --- Toggle Switch ---
        styleToggle(toggle);
        toggle.addActionListener(e -> updateToggleVisuals());
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(0, 0, 40, 0);
        card.add(toggle, gbc);

        // --- Buttons ---
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setOpaque(false);

        styleButton(btnCancel, new Color(255, 255, 255, 50), new Color(255, 255, 255, 75));
        styleButton(btnSave, accentColor, accentColor.brighter());

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> onSave());

        buttonPanel.add(btnCancel);
        buttonPanel.add(btnSave);

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(buttonPanel, gbc);
    }

    /* ================= LOGIC ================= */

    private void updateToggleVisuals() {
        toggle.repaint();
    }

    private void loadCurrentState() {
        try {
            String val = AdminController.getSetting("Maintenance Mode");
            boolean on = val != null && val.equalsIgnoreCase("ON");
            toggle.setSelected(on);
            updateToggleVisuals();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load maintenance state.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onSave() {
        boolean newState = toggle.isSelected();
        EnterPasswordDialogueBox pwdDlg = new EnterPasswordDialogueBox(SwingUtilities.getWindowAncestor(this));
        pwdDlg.setVisible(true);
        String password = pwdDlg.getPassword();
        if (password == null) return;

        try {
            AddOperationResult res = AdminController.setMaintenanceMode(adminId, newState, password);
            if (res.isSuccess()) {
                JOptionPane.showMessageDialog(this, "Maintenance mode updated to " + (newState ? "ON" : "OFF"));
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, res.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /* ================= STYLES ================= */

    private void styleToggle(JToggleButton btn) {
        btn.setPreferredSize(new Dimension(240, 50));
        btn.setFont(new Font("Poppins", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.setUI(new javax.swing.plaf.basic.BasicToggleButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                AbstractButton b = (AbstractButton) c;
                boolean selected = b.isSelected();
                g2.setColor(selected ? dangerColor : successColor);
                g2.fill(new RoundRectangle2D.Float(0, 0, c.getWidth(), c.getHeight(), 50, 50));
                String text = selected ? "MAINTENANCE ON" : "SYSTEM ACTIVE";
                g2.setColor(Color.WHITE);
                g2.setFont(b.getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (c.getWidth() - fm.stringWidth(text)) / 2;
                int y = (c.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(text, x, y);
                g2.dispose();
            }
        });
    }

    private void styleButton(JButton btn, Color bgColor, Color hoverColor) {
        btn.setFont(new Font("Poppins", Font.BOLD, 14));
        btn.setBackground(bgColor);
        btn.setForeground(textColor);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 28, 12, 28));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addHoverEffect(btn, bgColor, hoverColor);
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
}
