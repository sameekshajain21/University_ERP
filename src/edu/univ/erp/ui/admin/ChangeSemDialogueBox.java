package edu.univ.erp.ui.admin;

import edu.univ.erp.controller.AdminController;
import edu.univ.erp.model.AddOperationResult;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class ChangeSemDialogueBox extends JDialog {

    private final JComboBox<String> semesterCombo =
            new JComboBox<>(new String[]{"Summer", "Monsoon", "Winter"});

    private final JButton btnSave = new JButton("SAVE");
    private final JButton btnCancel = new JButton("CANCEL");

    private final int userId;

    // Consistent Color Palette
    private final Color accentColor = new Color(0, 150, 255);
    private final Color textColor = Color.WHITE;
    private final Color fieldBackgroundColor = new Color(255, 255, 255, 50);
    private final Color fieldForegroundColor = new Color(220, 220, 220);
    private final Color borderColor = new Color(255, 255, 255, 80);

    public ChangeSemDialogueBox(Component owner, int userId) {
        super(SwingUtilities.getWindowAncestor(owner), "Set Current Semester", ModalityType.APPLICATION_MODAL);
        this.userId = userId;
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        initUI();
        pack();
        setSize(600, 300);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        loadCurrent();
    }

    private void initUI() {
        JPanel card = new JPanel(new BorderLayout(0, 20)) {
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
        card.setBorder(new EmptyBorder(30, 30, 30, 30));
        setContentPane(card);

        /* ================= HEADER ================= */
        JLabel title = new JLabel("SET CURRENT SEMESTER");
        title.setFont(new Font("Poppins", Font.BOLD, 24));
        title.setForeground(textColor);
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel subtitle = new JLabel("Choose the active semester for the academic calendar.");
        subtitle.setFont(new Font("Poppins", Font.PLAIN, 14));
        subtitle.setForeground(textColor.brighter());
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 6));
        header.setOpaque(false);
        header.add(title);
        header.add(subtitle);
        card.add(header, BorderLayout.NORTH);

        /* ================= FORM ================= */
        JPanel form = new JPanel(new MigLayout("insets 20 0 20 0, align center", "[center, grow, fill]"));
        form.setOpaque(false);

        styleComboBox(semesterCombo);
        form.add(semesterCombo, "h 45!");
        card.add(form, BorderLayout.CENTER);

        /* ================= BUTTONS ================= */
        styleButton(btnCancel, new Color(255, 255, 255, 50), new Color(255, 255, 255, 75));
        styleButton(btnSave, accentColor, accentColor.brighter());

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> onSave());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttons.setOpaque(false);
        buttons.add(btnCancel);
        buttons.add(btnSave);
        card.add(buttons, BorderLayout.SOUTH);
    }

    /* ================= LOGIC ================= */
    private void loadCurrent() {
        String cur = AdminController.getCurrentSemester();
        if (cur != null) semesterCombo.setSelectedItem(cur);
    }

    private void onSave() {
        String sem = (String) semesterCombo.getSelectedItem();
        try {
            EnterPasswordDialogueBox dlg = new EnterPasswordDialogueBox(SwingUtilities.getWindowAncestor(this));
            dlg.setVisible(true);
            String pwd = dlg.getPassword();
            if (pwd == null) return;

            AddOperationResult verify = AdminController.verifyAdminM(userId, pwd);
            if (verify == null || !verify.isSuccess()) {
                JOptionPane.showMessageDialog(this, verify == null ? "Verification failed." : verify.getMessage());
                return;
            }

            if (AdminController.setCurrentSemester(sem)) {
                JOptionPane.showMessageDialog(this, "Current semester updated to " + sem);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update semester.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    /* ================= STYLES ================= */
    private void styleComboBox(JComboBox<?> box) {
        box.setFont(new Font("Poppins", Font.PLAIN, 16));
        box.setBackground(fieldBackgroundColor);
        box.setForeground(fieldForegroundColor);
        box.setBorder(BorderFactory.createLineBorder(borderColor));
    }

    private void styleButton(JButton b, Color bgColor, Color hoverColor) {
        b.setFont(new Font("Poppins", Font.BOLD, 14));
        b.setBackground(bgColor);
        b.setForeground(textColor);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(12, 28, 12, 28));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addHoverEffect(b, bgColor, hoverColor);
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
