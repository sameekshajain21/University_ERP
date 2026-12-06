package edu.univ.erp.ui.admin;

import edu.univ.erp.model.AddOperationResult;
import edu.univ.erp.controller.AdminController;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalTime;
import java.util.List;

public class AddTimingPanel extends JPanel {

    // Consistent Color Palette
    private final Color accentColor = new Color(0, 150, 255);
    private final Color textColor = Color.WHITE;
    private final Color fieldBackgroundColor = new Color(255, 255, 255, 50);
    private final Color fieldForegroundColor = new Color(220, 220, 220);
    private final Color borderColor = new Color(255, 255, 255, 80);

    private JTextField courseCodeField;
    private JComboBox<String> dayBox;
    private JComboBox<String> startBox;
    private JComboBox<String> endBox;
    private JTextField roomField;
    private JComboBox<String> typeBox;

    private JButton btnShow;
    private JButton btnClear;
    private JButton btnSave;

    private final int userId;

    public AddTimingPanel(Frame owner, int userId) {
        this.userId = userId;
        setOpaque(false);
        setLayout(new GridBagLayout());
        initUI();
    }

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

        /* ===== Header ===== */
        JLabel title = new JLabel("ADD CLASS TIMINGS");
        title.setFont(new Font("Poppins", Font.BOLD, 28));
        title.setForeground(textColor);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(title, BorderLayout.NORTH);

        /* ===== Form ===== */
        courseCodeField = createInputField("e.g., CSE101");
        dayBox = new JComboBox<>(new String[]{"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"});
        startBox = new JComboBox<>();
        endBox = new JComboBox<>();
        roomField = createInputField("e.g., A-204");
        typeBox = new JComboBox<>(new String[]{"Lecture", "Lab", "Tutorial", "Practice Session"});


        styleCombo(dayBox);
        styleCombo(startBox);
        styleCombo(endBox);
        styleCombo(typeBox);


        /* ===== Time options ===== */
        String[] times = {"09:00", "09:30", "10:00", "10:30", "11:00", "11:30", "12:00"};
        for (String t : times) startBox.addItem(t);
        updateEndTimes("09:00");

        startBox.addActionListener(e ->
                updateEndTimes((String) startBox.getSelectedItem())
        );


        JPanel form = new JPanel(new MigLayout(
                "wrap 2, insets 10 40 20 40, gapy 20",
                "[right, 150::][grow, fill]"
        ));

        form.setOpaque(false);

        form.add(createLabel("Course Code:"));
        form.add(courseCodeField, "h 45!");

        form.add(createLabel("Day:"));
        form.add(dayBox, "h 45!");

        form.add(createLabel("Start (HH:mm):"));
        form.add(startBox, "h 45!");

        form.add(createLabel("End (HH:mm):"));
        form.add(endBox, "h 45!");

        form.add(createLabel("Room:"));
        form.add(roomField, "h 45!");

        form.add(createLabel("Type:"));
        form.add(typeBox, "h 45!");

        /* ===== Buttons ===== */
        btnShow = new JButton("SHOW TIMINGS");
        btnClear = new JButton("CANCEL");
        btnSave = new JButton("SAVE");

        styleButton(btnShow, new Color(255, 255, 255, 50), new Color(255, 255, 255, 75));
        styleButton(btnClear, new Color(255, 255, 255, 50), new Color(255, 255, 255, 75));
        styleButton(btnSave, accentColor, accentColor.brighter());


        btnShow.addActionListener(e -> onShow());
        btnClear.addActionListener(e -> clearForm());
        btnSave.addActionListener(e -> onSave());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        buttons.setOpaque(false);
        buttons.add(btnShow);
        buttons.add(btnClear);
        buttons.add(btnSave);

        card.add(form, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.SOUTH);

        add(card);
    }

    /* ===== Logic ===== */

    private void updateEndTimes(String start) {
        endBox.removeAllItems();
        boolean add = false;
        for (String t : new String[]{"09:00", "09:30", "10:00", "10:30", "11:00", "11:30", "12:00"}) {
            if (t.equals(start)) {
                add = true;
                continue;
            }
            if (add) endBox.addItem(t);
        }
        if (endBox.getItemCount() > 0) endBox.setSelectedIndex(0);
    }

    private void onShow() {
        String code = courseCodeField.getText().trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter course code first.");
            return;
        }

        try {
            List<?> list = AdminController.listTimings(code);
            if (list == null || list.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No timings found.");
                return;
            }

            StringBuilder sb = new StringBuilder();
            for (Object o : list) {
                var r = (edu.univ.erp.service.admin.AdminAddsSectionTimings.TimingRow) o;
                sb.append(r.day).append(" ")
                        .append(r.startTime).append("-").append(r.endTime)
                        .append("  Room ").append(r.room)
                        .append("  ").append(r.classType).append("\n");
            }

            JTextArea ta = new JTextArea(sb.toString());
            ta.setEditable(false);
            ta.setRows(8);

            JOptionPane.showMessageDialog(this, new JScrollPane(ta),
                    "Class Timings", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void onSave() {
        try {
            String course = courseCodeField.getText().trim();
            String room = roomField.getText().trim();

            if (course.isEmpty() || room.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required.");
                return;
            }

            LocalTime.parse((String) startBox.getSelectedItem());
            LocalTime.parse((String) endBox.getSelectedItem());

            EnterPasswordDialogueBox dlg =
                    new EnterPasswordDialogueBox(SwingUtilities.getWindowAncestor(this));
            dlg.setVisible(true);

            String pwd = dlg.getPassword();
            if (pwd == null) return;

            AddOperationResult verify = AdminController.verifyAdminM(userId, pwd);
            if (!verify.isSuccess()) {
                JOptionPane.showMessageDialog(this, verify.getMessage());
                return;
            }

            AddOperationResult res = AdminController.addTiming(
                    course,
                    (String) dayBox.getSelectedItem(),
                    (String) startBox.getSelectedItem(),
                    (String) endBox.getSelectedItem(),
                    room,
                    (String) typeBox.getSelectedItem()
            );

            if (res.isSuccess()) {
                JOptionPane.showMessageDialog(this, "Timing added successfully.");
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, res.getMessage());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void clearForm() {
        courseCodeField.setText("");
        roomField.setText("");
        dayBox.setSelectedIndex(0);
        startBox.setSelectedItem("09:00");
        updateEndTimes("09:00");
        typeBox.setSelectedIndex(0);
    }

    /* ===== Styling Helpers ===== */

    private JLabel createLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Poppins", Font.BOLD, 14));
        l.setForeground(textColor);
        return l;
    }

    private JTextField createInputField(String placeholder) {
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


    private void styleCombo(JComboBox<?> box) {
        box.setFont(new Font("Poppins", Font.PLAIN, 16));
        box.setBackground(fieldBackgroundColor);
        box.setForeground(fieldForegroundColor);
        box.setBorder(BorderFactory.createLineBorder(borderColor));
    }
}
