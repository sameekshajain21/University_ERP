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
import java.util.Map;

public class AddStudentDialougeBox extends JDialog {

    private JTextField currStudentId;
    private JTextField currUsername;
    private JPasswordField currPassword;
    private JTextField currName;
    private JComboBox<String> currDegree;
    private JComboBox<String> currProgram;
    private JSpinner currSemester;
    private JSpinner currGradYear;

    private static final Map<String, String[]> PROGRAM_MAP = Map.of(
            "B.Tech", new String[]{"CSE", "CSAI", "CSAM", "CSSS", "CSD", "ECE", "EVE", "CSB", "CSEcon"},
            "M.Tech", new String[]{"CSE", "CSE-Research", "ECE", "CB"},
            "PhD", new String[]{"CSE", "ECE", "HCD", "Maths", "SSH", "CB"},
            "Other", new String[]{"Other"}
    );

    private final int userId;

    // Consistent Color Palette
    private final Color accentColor = new Color(0, 150, 255);
    private final Color textColor = Color.WHITE;
    private final Color fieldBackgroundColor = new Color(255, 255, 255, 50);
    private final Color fieldForegroundColor = new Color(220, 220, 220);
    private final Color borderColor = new Color(255, 255, 255, 80);

    public AddStudentDialougeBox(Component owner, int userId) {
        super(SwingUtilities.getWindowAncestor(owner), "Add Student", ModalityType.APPLICATION_MODAL);
        this.userId = userId;
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        initFields();
        initUI();
        pack();
        setMinimumSize(new Dimension(800, 700));
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void initFields() {
        currStudentId = createInputField("e.g., 2024001");
        currUsername = createInputField("Choose a unique username");
        currPassword = new JPasswordField();
        currPassword.putClientProperty("JTextField.placeholderText", "Choose a secure password");
        styleField(currPassword);
        currName = createInputField("Enter student's full name");
        currDegree = new JComboBox<>(new String[]{"B.Tech", "M.Tech", "PhD", "Other"});
        styleCombo(currDegree);
        currProgram = new JComboBox<>();
        styleCombo(currProgram);
        currSemester = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        styleSpinner(currSemester);
        currGradYear = new JSpinner(new SpinnerNumberModel(2026, 2000, 2155, 1));
        styleSpinner(currGradYear);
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

        JLabel title = new JLabel("Add Student");
        title.setFont(new Font("Poppins", Font.BOLD, 28));
        title.setForeground(textColor);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new MigLayout(
                "wrap 2, insets 10 40 20 40, gapy 20",
                "[right, 150::][grow, fill]"
        ));
        form.setOpaque(false);

        form.add(createLabel("Student ID:"));
        form.add(currStudentId, "h 45!");
        form.add(createLabel("Username:"));
        form.add(currUsername, "h 45!");
        form.add(createLabel("Password:"));
        form.add(currPassword, "h 45!");
        form.add(createLabel("Full Name:"));
        form.add(currName, "h 45!");
        form.add(createLabel("Degree:"));
        form.add(currDegree, "h 45!");
        form.add(createLabel("Program:"));
        form.add(currProgram, "h 45!");
        form.add(createLabel("Current Semester:"));
        form.add(currSemester, "h 45!");
        form.add(createLabel("Graduation Year:"));
        form.add(currGradYear, "h 45!");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        buttons.setOpaque(false);
        JButton cancelBtn = new JButton("Cancel");
        JButton registerBtn = new JButton("Register Student");
        styleButton(cancelBtn, new Color(255, 255, 255, 50), new Color(255, 255, 255, 75));
        styleButton(registerBtn, accentColor, accentColor.brighter());
        cancelBtn.addActionListener(e -> dispose());
        registerBtn.addActionListener(e -> submitForm());
        buttons.add(cancelBtn);
        buttons.add(registerBtn);

        card.add(form, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.SOUTH);

        currDegree.addActionListener(e -> populatePrograms());
        populatePrograms();
    }

    private void populatePrograms() {
        String degree = (String) currDegree.getSelectedItem();
        currProgram.removeAllItems();
        if (degree != null && PROGRAM_MAP.containsKey(degree)) {
            for (String p : PROGRAM_MAP.get(degree)) {
                currProgram.addItem(p);
            }
        }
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

    private void styleCombo(JComboBox<String> combo) {
        styleField(combo);
    }

    private void styleSpinner(JSpinner spinner) {
        styleField(spinner);
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor ed) {
            ed.getTextField().setOpaque(false);
            ed.getTextField().setBackground(new Color(0,0,0,0));
        }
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
        String studentId = currStudentId.getText().trim();
        String username = currUsername.getText().trim();
        String password = new String(currPassword.getPassword()).trim();
        String name = currName.getText().trim();
        String degree = (String) currDegree.getSelectedItem();
        String program = (String) currProgram.getSelectedItem();
        int semester = (int) currSemester.getValue();
        int gradYear = (int) currGradYear.getValue();

        try {
            AddOperationResult res = AdminController.registerStudent(
                    parseInt(studentId), username, password, name, degree, program, semester, gradYear
            );

            if (res != null && res.isSuccess()) {
                JOptionPane.showMessageDialog(this, res.getMessage(), "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, res == null ? "Registration failed." : res.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Registration failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Integer parseInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return -1;
        }
    }
}
