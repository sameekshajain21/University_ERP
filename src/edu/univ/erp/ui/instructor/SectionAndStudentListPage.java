package edu.univ.erp.ui.instructor;

import edu.univ.erp.model.CourseSectionInfo;
import edu.univ.erp.model.Student;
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
import java.util.ArrayList;
import java.util.List;

public class SectionAndStudentListPage extends JPanel {

    private final int instructorId;

    private JComboBox<String> semCombo;
    private JSpinner yearSpinner;

    private JTable sectionTable;
    private JTable studentTable;

    private DefaultTableModel sectionModel;
    private DefaultTableModel studentModel;

    private final List<Integer> sectionIds = new ArrayList<>();

    // Consistent Color Palette
    private final Color accentColor = new Color(0, 150, 255);
    private final Color textColor = Color.WHITE;
    private final Color tableHeaderColor = new Color(255, 255, 255, 50);
    private final Color tableStripeColor = new Color(255, 255, 255, 20);
    private final Color borderColor = new Color(255, 255, 255, 50);
    private final Color fieldBgColor = new Color(255, 255, 255, 50);


    public SectionAndStudentListPage(int instructorId) {
        this.instructorId = instructorId;

        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(40, 40, 40, 40));

        add(buildTop(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);

        fetchSections();
    }

    /* ================= TOP BAR ================= */

    private JPanel buildTop() {
        JPanel top = new JPanel(new BorderLayout(12, 12));
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(0, 0, 20, 0));


        JLabel title = new JLabel("SECTIONS & ENROLLMENTS");
        title.setFont(new Font("Poppins", Font.BOLD, 32));
        title.setForeground(textColor);
        top.add(title, BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);

        controls.add(createLabel("Semester:"));
        semCombo = new JComboBox<>(new String[]{"Summer", "Monsoon", "Winter"});
        styleCombo(semCombo);
        controls.add(semCombo);

        controls.add(createLabel("Year:"));
        yearSpinner = new JSpinner(
                new SpinnerNumberModel(java.time.Year.now().getValue(), 2000, 2100, 1)
        );
        styleSpinner(yearSpinner);
        controls.add(yearSpinner);

        JButton fetch = new JButton("Fetch");
        styleButton(fetch, accentColor, accentColor.brighter());
        fetch.addActionListener(e -> fetchSections());
        controls.add(fetch);

        top.add(controls, BorderLayout.EAST);
        return top;
    }

    /* ================= CENTER ================= */

    private JPanel buildCenter() {
        JPanel center = new JPanel(new GridLayout(1, 2, 40, 0));
        center.setOpaque(false);

        center.add(buildSectionTable());
        center.add(buildStudentTable());

        return center;
    }

    /* ================= LEFT: SECTIONS ================= */

    private JPanel buildSectionTable() {
        sectionModel = new DefaultTableModel(
                new String[]{"Course Code", "Title", "Section"}, 0
        ) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        sectionTable = new JTable(sectionModel);
        styleTable(sectionTable);

        sectionTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = sectionTable.getSelectedRow();
                if (r >= 0 && r < sectionIds.size()) {
                    loadStudents(sectionIds.get(r));
                }
            }
        });

        JScrollPane sp = new JScrollPane(sectionTable);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(BorderFactory.createLineBorder(borderColor));

        return createGlassPanel(sp);
    }

    /* ================= RIGHT: STUDENTS ================= */

    private JPanel buildStudentTable() {
        studentModel = new DefaultTableModel(
                new String[]{"Student ID", "Name", "Program", "Semester"}, 0
        ) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        studentTable = new JTable(studentModel);
        styleTable(studentTable);

        JScrollPane sp = new JScrollPane(studentTable);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(BorderFactory.createLineBorder(borderColor));

        return createGlassPanel(sp);
    }

    private JPanel createGlassPanel(JComponent component) {
        JPanel panel = new JPanel(new BorderLayout()) {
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
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    /* ================= FETCH LOGIC ================= */

    private void fetchSections() {
        sectionModel.setRowCount(0);
        studentModel.setRowCount(0);
        sectionIds.clear();

        SwingWorker<List<CourseSectionInfo>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<CourseSectionInfo> doInBackground() throws Exception {
                return InstructorController.getSectionsForInstructor(
                        instructorId,
                        (String) semCombo.getSelectedItem(),
                        (int) yearSpinner.getValue()
                );
            }

            @Override
            protected void done() {
                try {
                    List<CourseSectionInfo> list = get();
                    if (list == null || list.isEmpty()) {
                        sectionModel.addRow(new Object[]{"No sections found", "", ""});
                        return;
                    }

                    for (CourseSectionInfo s : list) {
                        sectionModel.addRow(new Object[]{
                                s.courseCode,
                                s.title,
                                s.sectionLetter
                        });
                        sectionIds.add(s.sectionId);
                    }

                } catch (Exception ex) {
                    sectionModel.addRow(new Object[]{"Error loading data", "", ""});
                }
            }
        };
        worker.execute();
    }

    private void loadStudents(int sectionId) {
        studentModel.setRowCount(0);

        SwingWorker<List<Student>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Student> doInBackground() throws Exception {
                return InstructorController.getStudentsInSection(sectionId);
            }

            @Override
            protected void done() {
                try {
                    List<Student> rows = get();
                    if (rows == null || rows.isEmpty()) {
                        studentModel.addRow(new Object[]{"-", "No students enrolled", "-", "-"});
                        return;
                    }

                    for (Student s : rows) {
                        studentModel.addRow(new Object[]{
                                s.studentId,
                                s.name,
                                s.program,
                                s.currentSemester
                        });
                    }
                } catch (Exception ex) {
                    studentModel.addRow(new Object[]{"-", "Error loading students", "-", "-"});
                }
            }
        };
        worker.execute();
    }

    /* ================= STYLING HELPERS ================= */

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
            public Component getTableCellRendererComponent(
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

    private void styleCombo(JComboBox<?> c) {
        c.setPreferredSize(new Dimension(120, 36));
        c.setFont(new Font("Poppins", Font.PLAIN, 14));
        c.setBackground(fieldBgColor);
        c.setForeground(textColor);
        c.setBorder(BorderFactory.createLineBorder(borderColor));
    }

    private void styleSpinner(JSpinner s) {
        s.setPreferredSize(new Dimension(90, 36));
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
