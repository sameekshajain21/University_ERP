package edu.univ.erp.ui.student;

import edu.univ.erp.model.CourseSectionInfo;
import edu.univ.erp.controller.StudentController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

public class MyCoursesDialogueBox extends JPanel {

    private final int studentId;
    private final CourseTableModel tableModel = new CourseTableModel();
    private final JTable table = new JTable(tableModel);
    private final JButton btnRefresh = new JButton("REFRESH");

    // Consistent Color Palette
    private final Color accentColor = new Color(0, 150, 255);
    private final Color textColor = Color.WHITE;
    private final Color tableHeaderColor = new Color(255, 255, 255, 50);
    private final Color tableStripeColor = new Color(255, 255, 255, 20);
    private final Color borderColor = new Color(255, 255, 255, 50);


    public MyCoursesDialogueBox(int studentId) {
        this.studentId = studentId;
        setOpaque(false);
        initUI();
        loadData();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(40, 40, 40, 40));

        // ================= MAIN PANEL (Frosted Glass) =================
        JPanel mainPanel = new JPanel(new BorderLayout(0, 20)) {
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
        mainPanel.setOpaque(false);
        mainPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        add(mainPanel, BorderLayout.CENTER);

        // ================= TITLE =================
        JLabel title = new JLabel("MY COURSES", SwingConstants.CENTER);
        title.setFont(new Font("Poppins", Font.BOLD, 32));
        title.setForeground(textColor);
        mainPanel.add(title, BorderLayout.NORTH);


        // ================= TABLE =================
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFont(new Font("Poppins", Font.PLAIN, 14));
        table.setOpaque(false);
        table.setForeground(textColor);
        table.setSelectionBackground(accentColor);
        table.setSelectionForeground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Poppins", Font.BOLD, 15));
        header.setOpaque(false);
        header.setBackground(new Color(0,0,0,0)); // Transparent
        header.setForeground(textColor);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, borderColor));
        header.setPreferredSize(new Dimension(0, 45));


        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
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

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // ================= REFRESH BUTTON =================
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setOpaque(false);

        styleButton(btnRefresh, accentColor, accentColor.brighter());

        bottom.add(btnRefresh);
        mainPanel.add(bottom, BorderLayout.SOUTH);

        int actionCol = tableModel.getActionColumnIndex();
        table.getColumnModel().getColumn(actionCol).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(actionCol).setCellEditor(new ButtonEditor());

        btnRefresh.addActionListener(e -> loadData());
    }

    // ================= DATA LOADING =================
    private void loadData() {
        btnRefresh.setEnabled(false);
        tableModel.setRows(new ArrayList<>(), "Loading...");

        new SwingWorker<List<CourseSectionInfo>, Void>() {
            protected List<CourseSectionInfo> doInBackground() {
                return StudentController.getEnrolledSectionsForStudent(studentId);
            }

            protected void done() {
                btnRefresh.setEnabled(true);
                try {
                    List<CourseSectionInfo> rows = get();
                    if (rows == null || rows.isEmpty())
                        tableModel.setRows(new ArrayList<>(), "You are not enrolled in any courses.");
                    else
                        tableModel.setRowsFromCourseSections(rows, null);
                } catch (Exception ex) {
                    tableModel.setRows(new ArrayList<>(), "Failed: " + ex.getMessage());
                }
            }
        }.execute();
    }

    // ================= TABLE MODEL =================
    private static class CourseTableModel extends AbstractTableModel {

        static class CourseRow {
            int sectionId, enrolled, capacity, year;
            String courseCode, title, instructor, sectionLetter, semester;

            CourseRow(int sid, String cc, String t, String i,
                      int e, int cap, String sec, String sem, int y) {
                sectionId = sid; courseCode = cc; title = t; instructor = i;
                enrolled = e; capacity = cap; sectionLetter = sec; semester = sem; year = y;
            }
        }

        private final String[] cols = {
                "Course Code", "Title", "Instructor", "Enrolled",
                "Capacity", "Section", "Semester", "Year", "Action"
        };

        private List<CourseRow> rows = new ArrayList<>();
        private String message;

        public int getRowCount() { return rows.isEmpty() ? (message == null ? 0 : 1) : rows.size(); }
        public int getColumnCount() { return cols.length; }
        public String getColumnName(int c) { return cols[c]; }
        public boolean isCellEditable(int r, int c) { return !rows.isEmpty() && c == cols.length - 1; }

        public Object getValueAt(int r, int c) {
            if (rows.isEmpty()) return c == 0 ? message : "";
            CourseRow row = rows.get(r);
            return switch (c) {
                case 0 -> row.courseCode;
                case 1 -> row.title;
                case 2 -> row.instructor;
                case 3 -> row.enrolled;
                case 4 -> row.capacity;
                case 5 -> row.sectionLetter;
                case 6 -> row.semester;
                case 7 -> row.year;
                case 8 -> "DROP";
                default -> "";
            };
        }

        int getActionColumnIndex() { return cols.length - 1; }

        void setRows(List<CourseRow> r, String msg) {
            rows = r; message = msg; fireTableDataChanged();
        }

        void setRowsFromCourseSections(List<CourseSectionInfo> list, String msg) {
            List<CourseRow> out = new ArrayList<>();
            for (CourseSectionInfo s : list)
                out.add(new CourseRow(
                        s.sectionId, s.courseCode, s.title,
                        s.instructorName == null ? "TBD" : s.instructorName,
                        s.currEnrollment, s.capacity,
                        s.sectionLetter, s.semester, s.year
                ));
            setRows(out, msg);
        }

        CourseRow getRowAt(int r) { return rows.get(r); }
    }

    // ================= BUTTONS =================
    private class ButtonRenderer extends JButton implements TableCellRenderer {
        ButtonRenderer() {
            styleButton(this, new Color(220, 80, 80), new Color(240, 100, 100));
            setText("DROP");
        }

        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            return this;
        }
    }

    private class ButtonEditor extends AbstractCellEditor implements TableCellEditor, ActionListener {
        private final JButton btn = new JButton();
        private int editingRow;

        ButtonEditor() {
            styleButton(btn, new Color(220, 80, 80), new Color(240, 100, 100));
            btn.setText("DROP");
            btn.addActionListener(this);
        }

        public Component getTableCellEditorComponent(JTable t, Object v, boolean s, int r, int c) {
            editingRow = r;
            return btn;
        }

        public Object getCellEditorValue() { return "DROP"; }

        public void actionPerformed(ActionEvent e) {
            CourseTableModel.CourseRow row = tableModel.getRowAt(editingRow);
            int confirm = JOptionPane.showConfirmDialog(null,
                    "Drop " + row.courseCode + " (Section " + row.sectionLetter + ")?",
                    "Confirm Drop", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                fireEditingCanceled();
                return;
            }
            new SwingWorker<Boolean, Void>() {
                protected Boolean doInBackground() {
                    return StudentController.dropEnrollment(studentId, row.sectionId);
                }

                protected void done() {
                    loadData();
                    fireEditingStopped();
                }
            }.execute();
        }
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
