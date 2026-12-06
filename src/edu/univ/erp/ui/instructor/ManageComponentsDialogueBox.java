package edu.univ.erp.ui.instructor;

import edu.univ.erp.model.CourseSectionInfo;
import edu.univ.erp.controller.InstructorController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class ManageComponentsDialogueBox extends JPanel {

    private final CourseSectionInfo section;
    private final Runnable backAction;

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField componentNameField;
    private JSpinner weightSpinner;

    // Consistent Color Palette
    private final Color accentColor = new Color(0, 150, 255);
    private final Color textColor = Color.WHITE;
    private final Color tableHeaderColor = new Color(255, 255, 255, 50);
    private final Color tableStripeColor = new Color(255, 255, 255, 20);
    private final Color borderColor = new Color(255, 255, 255, 50);
    private final Color fieldBgColor = new Color(255, 255, 255, 50);

    public ManageComponentsDialogueBox(CourseSectionInfo section, Runnable backAction) {
        this.section = section;
        this.backAction = backAction;

        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(40, 40, 40, 40));

        JPanel content = new JPanel(new BorderLayout(0, 20)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 25, 25));
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 25, 25));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(30, 30, 30, 30));

        content.add(buildTop(), BorderLayout.NORTH);
        content.add(buildCenter(), BorderLayout.CENTER);
        content.add(buildBottom(), BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);

        loadComponents();
    }

    /* ================= TOP ================= */

    private JPanel buildTop() {
        JPanel top = new JPanel(new BorderLayout(12, 6));
        top.setOpaque(false);

        JLabel title = new JLabel("MANAGE COMPONENTS");
        title.setFont(new Font("Poppins", Font.BOLD, 32));
        title.setForeground(textColor);

        JLabel subtitle = new JLabel(
                section.courseCode + " — " +
                        section.title + " (" + section.semester + " " + section.year + ")"
        );
        subtitle.setFont(new Font("Poppins", Font.PLAIN, 16));
        subtitle.setForeground(textColor.brighter());

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 4));
        text.setOpaque(false);
        text.add(title);
        text.add(subtitle);

        top.add(text, BorderLayout.WEST);
        return top;
    }

    /* ================= CENTER ================= */

    private JComponent buildCenter() {
        tableModel = new DefaultTableModel(
                new String[]{"ID", "NAME", "WEIGHT (%)"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        styleTable(table);

        JScrollPane sp = new JScrollPane(table);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(BorderFactory.createLineBorder(borderColor));

        return sp;
    }

    /* ================= BOTTOM ================= */

    private JPanel buildBottom() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(20, 0, 0, 0));

        // ← BACK
        JButton backBtn = new JButton("Back");
        styleButton(backBtn, new Color(255, 255, 255, 50), new Color(255, 255, 255, 75));
        backBtn.addActionListener(e -> backAction.run());

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(backBtn);
        bottom.add(left, BorderLayout.WEST);

        // ADD COMPONENT FORM
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        right.add(createLabel("Name:"));
        componentNameField = new JTextField(12);
        styleTextField(componentNameField);
        right.add(componentNameField);

        right.add(createLabel("Weight:"));
        weightSpinner = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 100.0, 0.5));
        styleSpinner(weightSpinner);
        right.add(weightSpinner);

        JButton addBtn = new JButton("Add Component");
        styleButton(addBtn, accentColor, accentColor.brighter());
        addBtn.addActionListener(e -> addComponent());
        right.add(addBtn);

        bottom.add(right, BorderLayout.EAST);
        return bottom;
    }

    /* ================= DATA ================= */

    private void loadComponents() {
        tableModel.setRowCount(0);

        List<edu.univ.erp.model.Component> list =
                InstructorController.getComponentsForSection(section.sectionId);

        if (list == null || list.isEmpty()) {
            tableModel.addRow(new Object[]{"—", "NO COMPONENTS FOUND", "—"});
            return;
        }

        for (edu.univ.erp.model.Component c : list) {
            tableModel.addRow(new Object[]{
                    c.componentId,
                    c.name,
                    c.weight
            });
        }
    }

    private void addComponent() {
        String name = componentNameField.getText().trim();
        double weight = (double) weightSpinner.getValue();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Component name is required.");
            return;
        }

        boolean ok =
                InstructorController.addComponent(section.sectionId, name, weight);

        if (!ok) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + InstructorController.getLastError(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        componentNameField.setText("");
        weightSpinner.setValue(0.0);

        loadComponents();
    }

    /* ================= STYLES ================= */

    private void styleTable(JTable t) {
        t.setFont(new Font("Poppins", Font.PLAIN, 14));
        t.setRowHeight(40);
        t.setForeground(textColor);
        t.setOpaque(false);
        t.setSelectionBackground(accentColor);
        t.setSelectionForeground(Color.WHITE);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));


        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setFont(new Font("Poppins", Font.BOLD, 15));
        h.setOpaque(false);
        h.setBackground(new Color(0,0,0,0));
        h.setForeground(textColor);
        h.setPreferredSize(new Dimension(0, 45));
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, borderColor));


        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    setBackground(accentColor);
                    setForeground(Color.WHITE);
                    setOpaque(true);
                } else {
                    setBackground(row % 2 == 0 ? new Color(0,0,0,0) : tableStripeColor);
                    setForeground(textColor);
                    setOpaque(row % 2 != 0);
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return this;
            }
        });
    }

    private JLabel createLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Poppins", Font.BOLD, 14));
        l.setForeground(textColor);
        return l;
    }

    private void styleTextField(JTextField f) {
        f.setFont(new Font("Poppins", Font.PLAIN, 14));
        f.setPreferredSize(new Dimension(140, 36));
        f.setOpaque(false);
        f.setBackground(fieldBgColor);
        f.setForeground(textColor);
        f.setCaretColor(textColor);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                new EmptyBorder(5, 10, 5, 10)
        ));
    }

    private void styleSpinner(JSpinner s) {
        s.setFont(new Font("Poppins", Font.PLAIN, 14));
        s.setPreferredSize(new Dimension(80, 36));
        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) s.getEditor();
        JTextField textField = editor.getTextField();
        textField.setOpaque(false);
        textField.setBackground(fieldBgColor);
        textField.setForeground(textColor);
        s.setBorder(BorderFactory.createLineBorder(borderColor));
    }

    private void styleButton(JButton b, Color bgColor, Color hoverColor) {
        b.setFont(new Font("Poppins", Font.BOLD, 14));
        b.setBackground(bgColor);
        b.setForeground(textColor);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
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
