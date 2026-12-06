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

public class AddCoursesPanel extends JPanel {

    // Consistent Color Palette
    private final Color accentColor = new Color(0, 150, 255);
    private final Color textColor = Color.WHITE;
    private final Color fieldBackgroundColor = new Color(255, 255, 255, 50);
    private final Color fieldForegroundColor = new Color(220, 220, 220);
    private final Color borderColor = new Color(255, 255, 255, 80);


    private JTextField courseCode;
    private JTextField courseTitle;
    private JComboBox<String> credits;
    private JComboBox<String> semester;
    private JTextField department;

    private JButton cancelBtn;
    private JButton createBtn;

    private final int userId;

    public AddCoursesPanel(AdminDashboard owner, int userId) {
        this.userId = userId;

        setOpaque(false);
        setLayout(new GridBagLayout());

        initUI();
    }

    /* ======================= UI ======================= */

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
        card.setPreferredSize(new Dimension(700, 550));
        card.setBorder(new EmptyBorder(30, 30, 30, 30));


        /* -------- Header -------- */
        JLabel title = new JLabel("ADD COURSE");
        title.setFont(new Font("Poppins", Font.BOLD, 28));
        title.setForeground(textColor);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(title, BorderLayout.NORTH);

        /* -------- Form -------- */
        courseCode = createField("e.g., CSE101");
        courseTitle = createField("Enter course title");
        credits = new JComboBox<>(new String[]{"1", "2", "4"});
        semester = new JComboBox<>(new String[]{"Summer", "Monsoon", "Winter"});
        department = createField("e.g., CSE");

        JPanel form = new JPanel(new MigLayout(
                "wrap 2, insets 10 40 20 40, gapy 20",
                "[right, 120::][grow, fill]"
        ));
        form.setOpaque(false);

        styleCombo(credits);
        styleCombo(semester);

        form.add(createLabel("Course Code:"));
        form.add(courseCode, "h 45!");

        form.add(createLabel("Title:"));
        form.add(courseTitle, "h 45!");

        form.add(createLabel("Credits:"));
        form.add(credits, "h 45!");

        form.add(createLabel("Semester:"));
        form.add(semester, "h 45!");

        form.add(createLabel("Department:"));
        form.add(department, "h 45!");

        card.add(form, BorderLayout.CENTER);

        /* -------- Buttons -------- */
        cancelBtn = new JButton("Cancel");
        createBtn = new JButton("CREATE COURSE");

        styleButton(cancelBtn, new Color(255, 255, 255, 50), new Color(255, 255, 255, 75));
        styleButton(createBtn, accentColor, accentColor.brighter());

        cancelBtn.addActionListener(e -> clearForm());
        createBtn.addActionListener(e -> onCreate());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        actions.setOpaque(false);
        actions.add(cancelBtn);
        actions.add(createBtn);

        card.add(actions, BorderLayout.SOUTH);

        add(card);
    }

    /* ======================= Logic ======================= */

    private void onCreate() {
        String code = courseCode.getText().trim();
        String title = courseTitle.getText().trim();
        String dept = department.getText().trim();
        String sem = (String) semester.getSelectedItem();
        String cred = (String) credits.getSelectedItem();

        if (code.isEmpty() || title.isEmpty() || dept.isEmpty()) {
            warn("Please fill all required fields.");
            return;
        }

        setEnabledAll(false);

        try {
            EnterPasswordDialogueBox dlg = new EnterPasswordDialogueBox(SwingUtilities.getWindowAncestor(this));
            dlg.setVisible(true);

            String entered = dlg.getPassword();
            if (entered == null) return;

            AddOperationResult verify = AdminController.verifyAdminM(userId, entered);

            if (!verify.isSuccess()) {
                warn(verify.getMessage());
                return;
            }

            AddOperationResult res = AdminController.addCourse(code, title, cred, sem, dept);

            if (res.isSuccess()) {
                JOptionPane.showMessageDialog(this, res.getMessage(), "Success", JOptionPane.INFORMATION_MESSAGE);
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
        courseTitle.setText("");
        department.setText("");
        credits.setSelectedIndex(0);
        semester.setSelectedIndex(0);
    }

    /* ======================= Styling Helpers ======================= */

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

    private void setEnabledAll(boolean v) {
        courseCode.setEnabled(v);
        courseTitle.setEnabled(v);
        department.setEnabled(v);
        credits.setEnabled(v);
        semester.setEnabled(v);
        createBtn.setEnabled(v);
        cancelBtn.setEnabled(v);
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Warning", JOptionPane.WARNING_MESSAGE);
    }
}
