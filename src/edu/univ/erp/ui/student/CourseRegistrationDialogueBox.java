package edu.univ.erp.ui.student;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

import edu.univ.erp.model.CourseSectionInfo;
import edu.univ.erp.controller.StudentController;

public class CourseRegistrationDialogueBox extends JPanel {

    private final int studentId;

    private final JButton btnRegister = new JButton("REGISTER SELECTED");
    private final JButton btnRefresh = new JButton("REFRESH");

    private final CourseTableModel tableModel = new CourseTableModel();
    private final JTable courseTable = new JTable(tableModel);

    // Consistent Color Palette
    private final Color accentColor = new Color(0, 150, 255);
    private final Color textColor = Color.WHITE;
    private final Color tableHeaderColor = new Color(255, 255, 255, 50);
    private final Color tableStripeColor = new Color(255, 255, 255, 20);
    private final Color borderColor = new Color(255, 255, 255, 50);


    public CourseRegistrationDialogueBox(int studentId) {
        this.studentId = studentId;
        setOpaque(false);
        initUI();
        loadCatalogIntoTable();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(40, 40, 40, 40));

        // ================= MAIN PANEL (Frosted Glass) =================
        JPanel card = new JPanel(new BorderLayout(0, 20)) {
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
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(30, 30, 30, 30));
        add(card, BorderLayout.CENTER);

        // ================= TITLE =================
        JLabel title = new JLabel("REGISTER FOR COURSES", SwingConstants.CENTER);
        title.setFont(new Font("Poppins", Font.BOLD, 32));
        title.setForeground(textColor);
        card.add(title, BorderLayout.NORTH);

        // ================= TABLE =================
        courseTable.setRowHeight(40);
        courseTable.setShowGrid(false);
        courseTable.setIntercellSpacing(new Dimension(0, 0));
        courseTable.setFont(new Font("Poppins", Font.PLAIN, 14));
        courseTable.setOpaque(false);
        courseTable.setForeground(textColor);
        courseTable.setSelectionBackground(accentColor);
        courseTable.setSelectionForeground(Color.WHITE);

        courseTable.setRowSelectionAllowed(true);
        courseTable.setColumnSelectionAllowed(false);
        courseTable.setCellSelectionEnabled(false);
        courseTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        // Header
        JTableHeader header = courseTable.getTableHeader();
        header.setFont(new Font("Poppins", Font.BOLD, 15));
        header.setOpaque(false);
        header.setBackground(new Color(0,0,0,0));
        header.setForeground(textColor);
        header.setPreferredSize(new Dimension(0, 45));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, borderColor));


        courseTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                if (isSelected) {
                    setBackground(accentColor);
                    setForeground(Color.WHITE);
                    setOpaque(true); // ✅ Make opaque to show selection color
                } else {
                    setBackground(row % 2 == 0 ? new Color(0,0,0,0) : tableStripeColor);
                    setForeground(textColor);
                    setOpaque(row % 2 != 0); // ✅ Only opaque if stripe color is used
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return this;
            }
        });

        JScrollPane scrollPane = new JScrollPane(courseTable);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));

        card.add(scrollPane, BorderLayout.CENTER);


        // ================= BOTTOM BUTTONS =================
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        bottom.setOpaque(false);

        styleButton(btnRegister, accentColor, accentColor.brighter());
        styleButton(btnRefresh, new Color(255, 255, 255, 50), new Color(255, 255, 255, 75));


        bottom.add(btnRegister);
        bottom.add(btnRefresh);

        card.add(bottom, BorderLayout.SOUTH);

        // Actions
        btnRefresh.addActionListener(e -> loadCatalogIntoTable());
        btnRegister.addActionListener(e -> onRegisterSelected());
    }

    private void styleButton(JButton btn, Color bgColor, Color hoverColor) {
        btn.setFont(new Font("Poppins", Font.BOLD, 14));
        btn.setBackground(bgColor);
        btn.setForeground(textColor);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 28, 12, 28));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addHoverEffect(btn, bgColor, hoverColor);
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


    // ================= DATA =================
    private void loadCatalogIntoTable() {

        btnRefresh.setEnabled(false);
        tableModel.setRows(Collections.emptyList(), "Loading...");

        new SwingWorker<List<CourseTableModel.CourseRow>, Void>() {

            @Override
            protected List<CourseTableModel.CourseRow> doInBackground() {

                List<CourseSectionInfo> secs =
                        StudentController.viewAvailableCourseSections(null, null);

                if (secs == null) return Collections.emptyList();

                Map<String, List<CourseSectionInfo>> grouped =
                        secs.stream().collect(Collectors.groupingBy(s -> s.courseCode));

                List<CourseTableModel.CourseRow> rows = new ArrayList<>();

                for (String code : grouped.keySet()) {
                    List<CourseSectionInfo> list = grouped.get(code);

                    CourseSectionInfo first = list.get(0);

                    rows.add(new CourseTableModel.CourseRow(
                            code,
                            first.title,
                            first.instructorName == null ? "TBD" : first.instructorName,
                            list.stream().mapToInt(s -> s.currEnrollment).sum(),
                            list.stream().mapToInt(s -> s.capacity).sum()
                    ));
                }

                rows.sort(Comparator.comparing(r -> r.courseCode));
                return rows;
            }

            @Override
            protected void done() {
                btnRefresh.setEnabled(true);
                try {
                    List<CourseTableModel.CourseRow> result = get();
                    if (result.isEmpty()) {
                        tableModel.setRows(Collections.emptyList(), "No courses available for registration.");
                    } else {
                        tableModel.setRows(result, null);
                    }
                } catch (Exception e) {
                    tableModel.setRows(Collections.emptyList(), "Error loading data");
                }
            }
        }.execute();
    }

    // ================= REGISTER =================
    private void onRegisterSelected() {

        int[] selectedRows = courseTable.getSelectedRows();

        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select at least one course.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<String> success = new ArrayList<>();
        Map<String, String> failed = new LinkedHashMap<>();

        for (int r : selectedRows) {
            String courseCode = (String) tableModel.getValueAt(r, 0);

            boolean ok = StudentController.registerStudentInCourse(studentId, courseCode);

            if (ok) {
                success.add(courseCode);
            } else {
                String err = StudentController.getCourseAdditionLastError();
                failed.put(courseCode, err == null ? "Unknown error" : err);
            }
        }

        if (!success.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Registered successfully:\n" + String.join(", ", success),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        }

        if (!failed.isEmpty()) {
            StringBuilder sb = new StringBuilder("Failed to register:\n\n");
            failed.forEach((c, e) -> sb.append(c).append(" : ").append(e).append("\n"));

            JOptionPane.showMessageDialog(this,
                    sb.toString(),
                    "Registration Failed",
                    JOptionPane.ERROR_MESSAGE);
        }

        loadCatalogIntoTable();
    }


    // ================= TABLE MODEL =================
    private static class CourseTableModel extends AbstractTableModel {

        private final String[] cols =
                {"Course Code", "Title", "Instructor", "Enrolled", "Capacity"};

        private List<CourseRow> rows = new ArrayList<>();
        private String message;

        static class CourseRow {
            String courseCode, title, instructor;
            int enrolled, capacity;

            CourseRow(String c, String t, String i, int e, int cap) {
                courseCode = c;
                title = t;
                instructor = i;
                enrolled = e;
                capacity = cap;
            }
        }

        void setRows(List<CourseRow> r, String msg) {
            rows = r;
            message = msg;
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return rows.isEmpty() ? (message == null ? 0 : 1) : rows.size();
        }

        @Override
        public int getColumnCount() {
            return cols.length;
        }

        @Override
        public String getColumnName(int c) {
            return cols[c];
        }

        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }

        @Override
        public Object getValueAt(int r, int c) {
            if (rows.isEmpty()) {
                return c == 0 ? message : "";
            }
            CourseRow row = rows.get(r);
            return switch (c) {
                case 0 -> row.courseCode;
                case 1 -> row.title;
                case 2 -> row.instructor;
                case 3 -> row.enrolled;
                case 4 -> row.capacity;
                default -> "";
            };
        }
    }
}
