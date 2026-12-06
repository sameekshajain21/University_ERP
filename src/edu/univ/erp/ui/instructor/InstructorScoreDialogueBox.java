package edu.univ.erp.ui.instructor;

import edu.univ.erp.model.Student;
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

public class InstructorScoreDialogueBox extends JPanel {

    private final int instructorId;
    private final Runnable onBack;
    private final java.util.function.BiConsumer<Integer, Student> onEditStudent;

    private JComboBox<String> semesterCombo;
    private JSpinner yearSpinner;

    private JTable sectionTable;
    private JTable studentTable;

    private DefaultTableModel sectionModel;
    private DefaultTableModel studentModel;

    private List<CourseSectionInfo> sectionsCache = List.of();
    private List<Student> studentCache = List.of();

    // Consistent Color Palette
    private final Color accentColor = new Color(0, 150, 255);
    private final Color textColor = Color.WHITE;
    private final Color tableHeaderColor = new Color(255, 255, 255, 50);
    private final Color tableStripeColor = new Color(255, 255, 255, 20);
    private final Color borderColor = new Color(255, 255, 255, 50);
    private final Color fieldBgColor = new Color(255, 255, 255, 50);

    public InstructorScoreDialogueBox(
            int instructorId,
            Runnable onBack,
            java.util.function.BiConsumer<Integer, Student> onEditStudent
    ) {
        this.instructorId = instructorId;
        this.onBack = onBack;
        this.onEditStudent = onEditStudent;

        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(40, 40, 40, 40));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        loadSections();
    }

    /* ================= HEADER ================= */

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel title = new JLabel("ADD SCORES");
        title.setFont(new Font("Poppins", Font.BOLD, 32));
        title.setForeground(textColor);
        header.add(title, BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        controls.setOpaque(false);

        controls.add(createLabel("Semester:"));
        semesterCombo = new JComboBox<>(new String[]{"<All>", "Summer", "Monsoon", "Winter"});
        styleCombo(semesterCombo);
        controls.add(semesterCombo);

        controls.add(createLabel("Year:"));
        yearSpinner = new JSpinner(
                new SpinnerNumberModel(java.time.Year.now().getValue(), 2000, 2100, 1)
        );
        styleSpinner(yearSpinner);
        controls.add(yearSpinner);

        JButton fetch = new JButton("Fetch");
        styleButton(fetch, accentColor, accentColor.brighter());
        fetch.addActionListener(e -> loadSections());
        controls.add(fetch);

        header.add(controls, BorderLayout.EAST);
        return header;
    }

    /* ================= CENTER ================= */

    private JPanel buildCenter() {
        JPanel center = new JPanel(new GridLayout(1, 2, 40, 0));
        center.setOpaque(false);

        center.add(buildSectionTable());
        center.add(buildStudentTable());

        return center;
    }

    private JPanel buildSectionTable() {
        sectionModel = new DefaultTableModel(
                new String[]{"Course Code", "Title", "Section"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        sectionTable = new JTable(sectionModel);
        styleTable(sectionTable);

        sectionTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = sectionTable.getSelectedRow();
                if (r >= 0 && r < sectionsCache.size()) {
                    loadStudents(sectionsCache.get(r).sectionId);
                }
            }
        });

        return createGlassPanel(sectionTable, "SECTION LIST");
    }

    private JPanel buildStudentTable() {
        studentModel = new DefaultTableModel(
                new String[]{"Student ID", "Name", "Program"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        studentTable = new JTable(studentModel);
        styleTable(studentTable);

        return createGlassPanel(studentTable, "STUDENTS IN SECTION");
    }

    /* ================= FOOTER ================= */

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(20, 0, 0, 0));

        JButton back = new JButton("Back");
        JButton edit = new JButton("Edit Scores");

        styleButton(back, new Color(255, 255, 255, 50), new Color(255, 255, 255, 75));
        styleButton(edit, accentColor, accentColor.brighter());

        back.addActionListener(e -> onBack.run());
        edit.addActionListener(e -> openStudentScorePanel());

        footer.add(back);
        footer.add(edit);
        return footer;
    }

    /* ================= DATA ================= */

    private void loadSections() {
        sectionModel.setRowCount(0);
        studentModel.setRowCount(0);

        String selected = (String) semesterCombo.getSelectedItem();
        final String sem = "<All>".equals(selected) ? null : selected;
        final int year = (int) yearSpinner.getValue();

        new SwingWorker<List<CourseSectionInfo>, Void>() {
            protected List<CourseSectionInfo> doInBackground() throws Exception {
                return InstructorController.getSectionsForInstructor(instructorId, sem, year);
            }

            protected void done() {
                try {
                    sectionsCache = get();
                    if (sectionsCache == null || sectionsCache.isEmpty()) {
                        sectionModel.addRow(new Object[]{"No sections found", "", ""});
                        return;
                    }

                    for (CourseSectionInfo s : sectionsCache) {
                        sectionModel.addRow(new Object[]{s.courseCode, s.title, s.sectionLetter});
                    }
                } catch (Exception ex) {
                    sectionModel.addRow(new Object[]{"Error loading data", "", ""});
                }
            }
        }.execute();
    }

    private void loadStudents(int sectionId) {
        studentModel.setRowCount(0);

        new SwingWorker<List<Student>, Void>() {
            protected List<Student> doInBackground() throws Exception {
                return InstructorController.getStudentsInSection(sectionId);
            }

            protected void done() {
                try {
                    studentCache = get();
                    if (studentCache == null || studentCache.isEmpty()) {
                        studentModel.addRow(new Object[]{"-", "No students enrolled", "-"});
                        return;
                    }

                    for (Student s : studentCache) {
                        studentModel.addRow(new Object[]{s.studentId, s.name, s.program});
                    }
                } catch (Exception ex) {
                    studentModel.addRow(new Object[]{"-", "Error loading students", "-"});
                }
            }
        }.execute();
    }

    private void openStudentScorePanel() {
        int s = sectionTable.getSelectedRow();
        int u = studentTable.getSelectedRow();

        if (s < 0 || u < 0) {
            JOptionPane.showMessageDialog(this, "Please select a section and a student.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        onEditStudent.accept(sectionsCache.get(s).sectionId, studentCache.get(u));
    }

    /* ================= STYLING ================= */

    private JPanel createGlassPanel(JTable table, String title) {
        JPanel panel = new JPanel(new BorderLayout(0, 15)) {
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
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel label = new JLabel(title);
        label.setFont(new Font("Poppins", Font.BOLD, 18));
        label.setForeground(textColor);
        label.setBorder(new EmptyBorder(0, 5, 10, 0));
        panel.add(label, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(table);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(BorderFactory.createLineBorder(borderColor));
        panel.add(sp, BorderLayout.CENTER);

        return panel;
    }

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
        h.setFont(new Font("Poppins", Font.BOLD, 15));
        h.setOpaque(false);
        h.setBackground(new Color(0,0,0,0));
        h.setForeground(textColor);
        h.setPreferredSize(new Dimension(0, 45));
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, borderColor));

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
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

    private void styleCombo(JComboBox<?> c) {
        c.setFont(new Font("Poppins", Font.PLAIN, 14));
        c.setBackground(fieldBgColor);
        c.setForeground(textColor);
        c.setBorder(BorderFactory.createLineBorder(borderColor));
    }

    private void styleSpinner(JSpinner s) {
        s.setFont(new Font("Poppins", Font.PLAIN, 14));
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
