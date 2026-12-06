package edu.univ.erp.ui.student;

import edu.univ.erp.model.CourseSectionInfo;
import edu.univ.erp.model.StudentComponentScore;
import edu.univ.erp.controller.StudentController;
import edu.univ.erp.service.student.StudentChecksGrades;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

public class ScoresDialogueBox extends JPanel {

    private final int studentId;

    private JTable sectionsTable;
    private JTable componentsTable;
    private JLabel finalGradeLabel;
    private JButton fetchBtn;
    private JComboBox<Integer> yearBox;
    private JComboBox<String> semBox;

    private SectionTableModel sectionTableModel;
    private DefaultTableModel componentsTableModel;

    // Consistent Color Palette
    private final Color accentColor = new Color(0, 150, 255);
    private final Color textColor = Color.WHITE;
    private final Color tableHeaderColor = new Color(255, 255, 255, 50);
    private final Color tableStripeColor = new Color(255, 255, 255, 20);
    private final Color borderColor = new Color(255, 255, 255, 50);
    private final Color fieldBgColor = new Color(255, 255, 255, 50);


    public ScoresDialogueBox(int studentId) {
        this.studentId = studentId;
        setOpaque(false);
        initUI();
        fetchSections();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(40, 40, 40, 40));

        /* ================= MAIN CARD (Frosted Glass) ================= */
        JPanel card = new JPanel(new BorderLayout(20, 20)) {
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

        /* ================= TITLE & FILTERS ================= */
        JLabel title = new JLabel("MY SCORES");
        title.setFont(new Font("Poppins", Font.BOLD, 32));
        title.setForeground(textColor);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filters.setOpaque(false);

        yearBox = new JComboBox<>();
        int now = java.time.LocalDate.now().getYear();
        for (int y = now; y >= now - 5; y--) yearBox.addItem(y);
        styleCombo(yearBox);

        semBox = new JComboBox<>(new String[]{"Monsoon", "Winter", "Summer"});
        styleCombo(semBox);

        fetchBtn = new JButton("Fetch");
        styleButton(fetchBtn, accentColor, accentColor.brighter());

        filters.add(new JLabel("Year:") {{ setForeground(textColor); setFont(new Font("Poppins", Font.PLAIN, 14)); }});
        filters.add(yearBox);
        filters.add(new JLabel("Semester:") {{ setForeground(textColor); setFont(new Font("Poppins", Font.PLAIN, 14)); }});
        filters.add(semBox);
        filters.add(fetchBtn);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(0, 0, 20, 0));
        top.add(title, BorderLayout.WEST);
        top.add(filters, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);


        /* ================= TABLE AREA ================= */
        JPanel tableArea = new JPanel(new GridLayout(1, 2, 20, 0));
        tableArea.setOpaque(false);
        card.add(tableArea, BorderLayout.CENTER);

        sectionTableModel = new SectionTableModel();
        sectionsTable = new JTable(sectionTableModel);
        styleTable(sectionsTable);

        JScrollPane leftScroll = new JScrollPane(sectionsTable);
        leftScroll.setOpaque(false);
        leftScroll.getViewport().setOpaque(false);
        leftScroll.setBorder(BorderFactory.createLineBorder(borderColor));

        componentsTableModel = new DefaultTableModel(new String[]{"Component", "Weight", "Score"}, 0);
        componentsTable = new JTable(componentsTableModel);
        styleTable(componentsTable);

        JScrollPane rightScroll = new JScrollPane(componentsTable);
        rightScroll.setOpaque(false);
        rightScroll.getViewport().setOpaque(false);
        rightScroll.setBorder(BorderFactory.createLineBorder(borderColor));

        tableArea.add(leftScroll);
        tableArea.add(rightScroll);

        /* ================= BOTTOM ================= */
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(20, 0, 0, 0));


        finalGradeLabel = new JLabel("Select a course to see grade details.");
        finalGradeLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        finalGradeLabel.setForeground(textColor);

        bottom.add(finalGradeLabel, BorderLayout.CENTER);

        card.add(bottom, BorderLayout.SOUTH);

        /* ================= LOGIC ================= */
        fetchBtn.addActionListener(e -> fetchSections());

        sectionsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = sectionsTable.getSelectedRow();
                if (r >= 0) {
                    loadScoresForSection(sectionTableModel.getRowAt(r));
                } else {
                    componentsTableModel.setRowCount(0);
                    finalGradeLabel.setText("Select a course to see grade details.");
                }
            }
        });
    }

    /* ================= STYLING HELPERS ================= */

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

    private void styleCombo(JComboBox<?> box) {
        box.setFont(new Font("Poppins", Font.PLAIN, 14));
        box.setBackground(fieldBgColor);
        box.setForeground(textColor);
        box.setBorder(BorderFactory.createLineBorder(borderColor));
    }

    private void styleTable(JTable t) {
        t.setRowHeight(40);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFont(new Font("Poppins", Font.PLAIN, 14));
        t.setOpaque(false);
        t.setForeground(textColor);
        t.setSelectionBackground(accentColor);
        t.setSelectionForeground(Color.WHITE);


        JTableHeader h = t.getTableHeader();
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


    /* ================= DATA FETCHING ================= */

    private void fetchSections() {
        sectionTableModel.setRows(new ArrayList<>(), "Loading...");
        final int selectedYear = (int) yearBox.getSelectedItem();
        final String selectedSem = (String) semBox.getSelectedItem();

        new SwingWorker<List<CourseSectionInfo>, Void>() {
            protected List<CourseSectionInfo> doInBackground() {
                return StudentController.getEnrolledSectionsForStudentBySem(studentId, selectedYear, selectedSem);
            }

            protected void done() {
                try {
                    List<CourseSectionInfo> result = get();
                    if (result == null || result.isEmpty()) {
                        sectionTableModel.setRows(new ArrayList<>(), "No courses found.");
                    } else {
                        sectionTableModel.setRowsFromCourseSections(result, null);
                    }
                } catch (Exception ex) {
                    sectionTableModel.setRows(new ArrayList<>(), "Error fetching data.");
                }
            }
        }.execute();
    }

    private void loadScoresForSection(SectionTableModel.SectionRow r) {
        componentsTableModel.setRowCount(0);
        finalGradeLabel.setText("Loading grade...");

        new SwingWorker<Void, Void>() {
            List<StudentComponentScore> scores;
            StudentChecksGrades.FinalGradeRow finalRow;

            protected Void doInBackground() {
                scores = StudentController.getComponentScoresForStudentInSection(studentId, r.sectionId);
                Long id = StudentController.findEnrollmentId(studentId, r.sectionId);
                if (id != null)
                    finalRow = StudentController.getFinalGradeForEnrollment(id);
                return null;
            }

            protected void done() {
                if (scores != null && !scores.isEmpty()) {
                    scores.forEach(s ->
                            componentsTableModel.addRow(new Object[]{
                                    s.componentName, s.componentWeight,
                                    s.score == null ? "Not entered" : s.score
                            })
                    );
                } else {
                    componentsTableModel.addRow(new Object[]{"No components found", "", ""});
                }

                if (finalRow != null && finalRow.finalMarks != null) {
                    finalGradeLabel.setText(
                            "Final Grade: " + finalRow.finalGrade + " (" + finalRow.finalMarks + " / 100)"
                    );
                } else {
                    finalGradeLabel.setText("Final grade not yet computed.");
                }
            }
        }.execute();
    }

    /* ================= TABLE MODEL ================= */

    private static class SectionTableModel extends AbstractTableModel {
        private final String[] c = {"Course Code", "Title", "Section"};
        private List<SectionRow> rows = new ArrayList<>();
        private String msg;

        static class SectionRow {
            int sectionId;
            String code, title, section;

            SectionRow(CourseSectionInfo s) {
                sectionId = s.sectionId;
                code = s.courseCode;
                title = s.title;
                section = s.sectionLetter;
            }
        }

        void setRows(List<SectionRow> r, String m) {
            rows = r;
            msg = m;
            fireTableDataChanged();
        }

        void setRowsFromCourseSections(List<CourseSectionInfo> list, String m) {
            List<SectionRow> out = new ArrayList<>();
            list.forEach(s -> out.add(new SectionRow(s)));
            setRows(out, m);
        }

        SectionRow getRowAt(int r) {
            return rows.get(r);
        }

        public int getRowCount() {
            return rows.isEmpty() ? (msg == null ? 0 : 1) : rows.size();
        }

        public int getColumnCount() {
            return c.length;
        }

        public String getColumnName(int i) {
            return c[i];
        }

        public Object getValueAt(int r, int c) {
            if (rows.isEmpty()) {
                return c == 0 ? msg : "";
            }
            SectionRow s = rows.get(r);
            return switch (c) {
                case 0 -> s.code;
                case 1 -> s.title;
                case 2 -> s.section;
                default -> "";
            };
        }
    }
}
