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

public class CreateSectionPanel extends JPanel {

    // Consistent Color Palette
    private final Color accentColor = new Color(0, 150, 255);
    private final Color textColor = Color.WHITE;
    private final Color fieldBackgroundColor = new Color(255, 255, 255, 50);
    private final Color fieldForegroundColor = new Color(220, 220, 220);
    private final Color borderColor = new Color(255, 255, 255, 80);

    private JTextField courseCode;
    private JTextField sectionLetter;
    private JComboBox<String> semester;
    private JTextField year;
    private JTextField capacity;
    private JTextField room;
    private JTextField instructorId;

    private JButton cancelBtn;
    private JButton assignBtn;

    private final int userId;

    public CreateSectionPanel(AdminDashboard owner, int userId) {
        this.userId = userId;
        setOpaque(false);
        setLayout(new GridBagLayout());
        initUI();
    }

    /* ================= UI ================= */

    private void initUI() {

        JPanel card = new JPanel(new BorderLayout(0, 20)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 25, 25));
                g2.setColor(new Color(255, 255, 255, 50));
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 25, 25));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(750, 650));
        card.setBorder(new EmptyBorder(30, 30, 30, 30));


        /* ---------- Header ---------- */
        JLabel title = new JLabel("ASSIGN INSTRUCTOR & CREATE SECTION");
        title.setFont(new Font("Poppins", Font.BOLD, 26));
        title.setForeground(textColor);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(title, BorderLayout.NORTH);

        /* ---------- Form ---------- */
        courseCode = createField("e.g., CSE101");
        sectionLetter = createField("e.g., A");
        semester = new JComboBox<>(new String[]{"Summer", "Monsoon", "Winter"});
        year = createField("e.g., 2025");
        capacity = createField("e.g., 60");
        room = createField("e.g., A-204");
        instructorId = createField("e.g., 5012");


        JPanel form = new JPanel(new MigLayout(
                "wrap 2, insets 10 40 20 40, gapy 20",
                "[right, 150::][grow, fill]"
        ));
        form.setOpaque(false);

        styleCombo(semester);

        form.add(createLabel("Course Code:"));
        form.add(courseCode, "h 45!");

        form.add(createLabel("Section Letter:"));
        form.add(sectionLetter, "h 45!");

        form.add(createLabel("Semester:"));
        form.add(semester, "h 45!");

        form.add(createLabel("Year:"));
        form.add(year, "h 45!");

        form.add(createLabel("Capacity:"));
        form.add(capacity, "h 45!");

        form.add(createLabel("Room:"));
        form.add(room, "h 45!");

        form.add(createLabel("Instructor ID:"));
        form.add(instructorId, "h 45!");

        card.add(form, BorderLayout.CENTER);

        /* ---------- Buttons ---------- */
        cancelBtn = new JButton("Cancel");
        assignBtn = new JButton("ASSIGN SECTION");

        styleButton(cancelBtn, new Color(255, 255, 255, 50), new Color(255, 255, 255, 75));
        styleButton(assignBtn, accentColor, accentColor.brighter());


        cancelBtn.addActionListener(e -> clearForm());
        assignBtn.addActionListener(e -> onAssign());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        actions.setOpaque(false);
        actions.add(cancelBtn);
        actions.add(assignBtn);

        card.add(actions, BorderLayout.SOUTH);

        add(card);
    }

    /* ================= Logic ================= */

    private void onAssign() {

        if (courseCode.getText().isBlank()
                || sectionLetter.getText().isBlank()
                || year.getText().isBlank()
                || capacity.getText().isBlank()
                || room.getText().isBlank()
                || instructorId.getText().isBlank()) {

            warn("All fields are required.");
            return;
        }

        int yr = parseInt(year.getText(), "Year");
        int cap = parseInt(capacity.getText(), "Capacity");
        int inst = parseInt(instructorId.getText(), "Instructor ID");

        if (yr < 0 || cap < 0 || inst < 0) return;

        setEnabledAll(false);

        try {
            EnterPasswordDialogueBox dlg =
                    new EnterPasswordDialogueBox(SwingUtilities.getWindowAncestor(this));
            dlg.setVisible(true);

            String pwd = dlg.getPassword();
            if (pwd == null) return;

            AddOperationResult verify =
                    AdminController.verifyAdminM(userId, pwd);

            if (!verify.isSuccess()) {
                warn(verify.getMessage());
                return;
            }

            AddOperationResult res =
                    AdminController.assignSectionAndInstructor(
                            courseCode.getText().trim(),
                            sectionLetter.getText().trim(),
                            (String) semester.getSelectedItem(),
                            yr, cap,
                            room.getText().trim(),
                            inst
                    );

            if (res.isSuccess()) {
                JOptionPane.showMessageDialog(this,
                        "Section created successfully!\nSection ID: "
                                + res.getCreatedId(),
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
            } else {
                warn(res.getMessage());
            }

        } finally {
            setEnabledAll(true);
        }
    }

    private void clearForm() {
        courseCode.setText("");
        sectionLetter.setText("");
        year.setText("");
        capacity.setText("");
        room.setText("");
        instructorId.setText("");
        semester.setSelectedIndex(0);
    }

    /* ================= Styling Helpers ================= */

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Poppins", Font.BOLD, 14));
        l.setForeground(textColor);
        return l;
    }

    private JTextField createField(String placeholder) {
        JTextField f = new JTextField();
        f.putClientProperty("JTextField.placeholderText", placeholder);
        f.setFont(new Font("Poppins", Font.PLAIN, 16));
        f.setForeground(fieldForegroundColor);
        f.setBackground(fieldBackgroundColor);
        f.setCaretColor(textColor);
        f.setOpaque(false);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                new EmptyBorder(10, 15, 10, 15)
        ));
        return f;
    }

    private void styleCombo(JComboBox<?> box) {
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


    private int parseInt(String v, String name) {
        try {
            return Integer.parseInt(v.trim());
        } catch (Exception e) {
            warn(name + " must be a number.");
            return -1;
        }
    }

    private void setEnabledAll(boolean v) {
        courseCode.setEnabled(v);
        sectionLetter.setEnabled(v);
        year.setEnabled(v);
        capacity.setEnabled(v);
        room.setEnabled(v);
        instructorId.setEnabled(v);
        semester.setEnabled(v);
        cancelBtn.setEnabled(v);
        assignBtn.setEnabled(v);
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg,
                "Warning", JOptionPane.WARNING_MESSAGE);
    }
}
