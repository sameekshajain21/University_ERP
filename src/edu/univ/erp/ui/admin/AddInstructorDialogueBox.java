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

public class AddInstructorDialogueBox extends JDialog {

    private final JTextField currInstructorId = createInputField("e.g., 501");
    private final JTextField currUsername = createInputField("Choose a unique username");
    private final JPasswordField currPassword = new JPasswordField();
    private final JTextField currName = createField("Enter instructor's full name");

    private final JComboBox<String> currDepartment =
            new JComboBox<>(new String[]{"CSE", "Math", "HCD", "ECE", "SSH", "CB", "Other"});

    private final JComboBox<String> currPosition =
            new JComboBox<>(new String[]{
                    "Professor", "Associate Professor", "Assistant Professor",
                    "Lecturer", "Teaching Fellow", "Visiting Faculty", "Other"
            });

    private final JButton cancelBtn = new JButton("Cancel");
    private final JButton registerBtn = new JButton("Register Instructor");

    private final int userId;

    // Consistent Color Palette
    private final Color accentColor = new Color(0, 150, 255);
    private final Color textColor = Color.WHITE;
    private final Color fieldBackgroundColor = new Color(255, 255, 255, 50);
    private final Color fieldForegroundColor = new Color(220, 220, 220);
    private final Color borderColor = new Color(255, 255, 255, 80);

    public AddInstructorDialogueBox(Component owner, int userId) {
        super(SwingUtilities.getWindowAncestor(owner), "Add Instructor", ModalityType.APPLICATION_MODAL);
        this.userId = userId;
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        initUI();
        pack();
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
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

        JLabel title = new JLabel("Add Instructor");
        title.setFont(new Font("Poppins", Font.BOLD, 28));
        title.setForeground(textColor);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new MigLayout(
                "wrap 2, insets 10 40 20 40, gapy 20",
                "[right, 150::][grow, fill]"
        ));
        form.setOpaque(false);

        currPassword.putClientProperty("JTextField.placeholderText", "Choose a secure password");
        styleField(currPassword);
        styleCombo(currDepartment);
        styleCombo(currPosition);

        form.add(createLabel("Instructor ID:"));
        form.add(currInstructorId, "h 45!");
        form.add(createLabel("Username:"));
        form.add(currUsername, "h 45!");
        form.add(createLabel("Password:"));
        form.add(currPassword, "h 45!");
        form.add(createLabel("Full Name:"));
        form.add(currName, "h 45!");
        form.add(createLabel("Department:"));
        form.add(currDepartment, "h 45!");
        form.add(createLabel("Position:"));
        form.add(currPosition, "h 45!");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        buttons.setOpaque(false);
        styleButton(cancelBtn, new Color(255, 255, 255, 50), new Color(255, 255, 255, 75));
        styleButton(registerBtn, accentColor, accentColor.brighter());
        cancelBtn.addActionListener(e -> dispose());
        registerBtn.addActionListener(e -> submitForm());
        buttons.add(cancelBtn);
        buttons.add(registerBtn);

        card.add(form, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.SOUTH);
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Poppins", Font.BOLD, 14));
        l.setForeground(textColor);
        return l;
    }

    private void styleField(JComponent field) {
        field.setFont(new Font("Poppins", Font.PLAIN, 16));
        field.setForeground(fieldForegroundColor);
        field.setBackground(fieldBackgroundColor);
        field.setOpaque(false);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                new EmptyBorder(10, 15, 10, 15)
        ));
        if (field instanceof JTextField) {
            ((JTextField) field).setCaretColor(textColor);
        }
    }

    private JTextField createInputField(String placeholder) {
        JTextField field = new JTextField();
        field.putClientProperty("JTextField.placeholderText", placeholder);
        styleField(field);
        return field;
    }
    
    private JTextField createField(String placeholder) {
        return createInputField(placeholder);
    }

    private void styleCombo(JComboBox<String> combo) {
        styleField(combo);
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

    private void submitForm() {
        String instrId = currInstructorId.getText().trim();
        String username = currUsername.getText().trim();
        String password = new String(currPassword.getPassword()).trim();
        String name = currName.getText().trim();
        String dept = (String) currDepartment.getSelectedItem();
        String position = (String) currPosition.getSelectedItem();

        AddOperationResult res = AdminController.registerInstructor(
                parseInt(instrId), username, password, name, dept, position
        );
        if (res != null && res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, res == null ? "Registration failed." : res.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int parseInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return -1;
        }
    }
}
