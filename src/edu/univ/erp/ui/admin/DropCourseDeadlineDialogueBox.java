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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;

public class DropCourseDeadlineDialogueBox extends JDialog {

    private final JTextField deadlineField = new JTextField();
    private final JButton btnSave = new JButton("SAVE");
    private final JButton btnCancel = new JButton("CANCEL");

    private static final DateTimeFormatter UI_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final int userId;

    // Consistent Color Palette
    private final Color accentColor = new Color(0, 150, 255);
    private final Color textColor = Color.WHITE;
    private final Color fieldBackgroundColor = new Color(255, 255, 255, 50);
    private final Color fieldForegroundColor = new Color(220, 220, 220);
    private final Color borderColor = new Color(255, 255, 255, 80);

    public DropCourseDeadlineDialogueBox(Component owner, int userId) {
        super(SwingUtilities.getWindowAncestor(owner), "Set Course Drop Deadline", ModalityType.APPLICATION_MODAL);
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

    /* ================= UI ================= */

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

        /* -------- HEADER -------- */
        JLabel title = new JLabel("SET COURSE DROP DEADLINE");
        title.setFont(new Font("Poppins", Font.BOLD, 24));
        title.setForeground(textColor);
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel subtitle = new JLabel("Enter the drop-deadline (yyyy-MM-dd HH:mm) for course withdrawal.");
        subtitle.setFont(new Font("Poppins", Font.PLAIN, 14));
        subtitle.setForeground(textColor.brighter());
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 6));
        header.setOpaque(false);
        header.add(title);
        header.add(subtitle);
        card.add(header, BorderLayout.NORTH);

        /* -------- FORM -------- */
        JPanel form = new JPanel(new MigLayout("insets 20 0 20 0, align center", "[center, grow, fill]"));
        form.setOpaque(false);

        styleTextField(deadlineField);
        form.add(deadlineField, "h 45!, w 300!");
        card.add(form, BorderLayout.CENTER);

        /* -------- BUTTONS -------- */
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
        Optional<LocalDateTime> cur = AdminController.getCourseDropDeadline();
        cur.ifPresent(dt -> deadlineField.setText(dt.format(UI_FMT)));
    }

    private void onSave() {
        String raw = deadlineField.getText().trim();
        if (raw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a deadline.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDateTime dt;
        try {
            dt = LocalDateTime.parse(raw, UI_FMT);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format must be yyyy-MM-dd HH:mm", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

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

            if (AdminController.setCourseDropDeadline(dt)) {
                JOptionPane.showMessageDialog(this, "Course drop deadline updated.");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update deadline.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    /* ================= STYLES ================= */

    private void styleTextField(JTextField f) {
        f.setFont(new Font("Poppins", Font.PLAIN, 16));
        f.setForeground(fieldForegroundColor);
        f.setBackground(fieldBackgroundColor);
        f.setCaretColor(textColor);
        f.setOpaque(false);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                new EmptyBorder(10, 15, 10, 15)
        ));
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
