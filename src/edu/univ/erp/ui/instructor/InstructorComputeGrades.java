package edu.univ.erp.ui.instructor;

import edu.univ.erp.controller.InstructorController;
import edu.univ.erp.model.CourseSectionInfo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.sql.SQLException;
import java.util.List;

public class InstructorComputeGrades extends JPanel {

    private final int userId;

    private DefaultListModel<CourseSectionInfo> sectionModel;
    private JList<CourseSectionInfo> sectionList;
    private JTextArea infoArea;

    private JButton computeBtn;
    private JButton exportBtn;

    private JComboBox<Integer> yearBox;
    private JComboBox<String> semBox;

    // Consistent Color Palette
    private final Color accentColor = new Color(0, 150, 255);
    private final Color textColor = Color.WHITE;
    private final Color borderColor = new Color(255, 255, 255, 50);
    private final Color fieldBgColor = new Color(255, 255, 255, 50);

    public InstructorComputeGrades(int userId) {
        this.userId = userId;

        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(40, 40, 40, 40));

        initUI();
        fetchSections();
    }

    /* ============================================================
     *                          UI LAYOUT
     * ============================================================ */
    private void initUI() {

        /* ---------------- HEADER ---------------- */
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel title = new JLabel("COMPUTE GRADES");
        title.setFont(new Font("Poppins", Font.BOLD, 32));
        title.setForeground(textColor);
        header.add(title, BorderLayout.WEST);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filters.setOpaque(false);

        filters.add(createLabel("Year:"));
        yearBox = new JComboBox<>();
        int now = java.time.Year.now().getValue();
        for (int y = now; y >= now - 5; y--) yearBox.addItem(y);
        styleCombo(yearBox);
        filters.add(yearBox);

        filters.add(createLabel("Semester:"));
        semBox = new JComboBox<>(new String[]{"Monsoon", "Winter", "Summer"});
        styleCombo(semBox);
        filters.add(semBox);

        JButton fetchBtn = new JButton("Fetch");
        styleButton(fetchBtn, accentColor, accentColor.brighter());
        fetchBtn.addActionListener(e -> fetchSections());
        filters.add(fetchBtn);

        header.add(filters, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        /* ---------------- MAIN CONTENT (TWO PANELS) ---------------- */
        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 40, 0));
        mainPanel.setOpaque(false);
        add(mainPanel, BorderLayout.CENTER);

        /* ---------------- LEFT PANEL (SECTION LIST) ---------------- */
        sectionModel = new DefaultListModel<>();
        sectionList = new JList<>(sectionModel);
        styleList(sectionList);

        JScrollPane sectionScroll = new JScrollPane(sectionList);
        sectionScroll.setOpaque(false);
        sectionScroll.getViewport().setOpaque(false);
        sectionScroll.setBorder(BorderFactory.createLineBorder(borderColor));

        mainPanel.add(createGlassPanel("YOUR SECTIONS", sectionScroll));


        /* ---------------- RIGHT PANEL (INFO & BUTTONS) ---------------- */
        infoArea = new JTextArea();
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Poppins", Font.PLAIN, 14));
        infoArea.setOpaque(false);
        infoArea.setForeground(textColor);
        infoArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane infoScroll = new JScrollPane(infoArea);
        infoScroll.setOpaque(false);
        infoScroll.getViewport().setOpaque(false);
        infoScroll.setBorder(BorderFactory.createLineBorder(borderColor));

        JPanel rightWrap = new JPanel(new BorderLayout(0, 15));
        rightWrap.setOpaque(false);
        rightWrap.add(createGlassPanel("SECTION INFO / MESSAGES", infoScroll), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        actions.setOpaque(false);

        exportBtn = new JButton("Download CSV");
        computeBtn = new JButton("Compute Final Grades");

        styleButton(exportBtn, new Color(255, 255, 255, 50), new Color(255, 255, 255, 75));
        styleButton(computeBtn, accentColor, accentColor.brighter());

        exportBtn.setEnabled(false);
        computeBtn.setEnabled(false);

        actions.add(exportBtn);
        actions.add(computeBtn);

        rightWrap.add(actions, BorderLayout.SOUTH);

        mainPanel.add(rightWrap);

        /* ---------------- ACTIONS ---------------- */
        fetchBtn.addActionListener(e -> fetchSections());
        sectionList.addListSelectionListener(e -> onSectionSelect());
        computeBtn.addActionListener(e -> computeGrades());
        exportBtn.addActionListener(e -> exportCsv());
    }

    /* ============================================================
     *                      DATA HANDLERS
     * ============================================================ */

    private void fetchSections() {
        sectionModel.clear();
        infoArea.setText("");
        computeBtn.setEnabled(false);
        exportBtn.setEnabled(false);

        int year = (Integer) yearBox.getSelectedItem();
        String sem = (String) semBox.getSelectedItem();

        new SwingWorker<List<CourseSectionInfo>, Void>() {
            Exception ex;

            @Override
            protected List<CourseSectionInfo> doInBackground() {
                try {
                    return InstructorController.getSectionsForInstructor(userId, sem, year);
                } catch (SQLException | RuntimeException e) {
                    ex = e;
                    return null;
                }
            }

            @Override
            protected void done() {
                if (ex != null) {
                    warn("Error fetching sections: " + ex.getMessage());
                    return;
                }
                try {
                    List<CourseSectionInfo> list = get();
                    if (list == null || list.isEmpty()) {
                        info("No sections found.");
                        return;
                    }
                    list.forEach(sectionModel::addElement);
                } catch (Exception e) {
                    warn("Unexpected error: " + e.getMessage());
                }
            }
        }.execute();
    }

    private void onSectionSelect() {
        CourseSectionInfo s = sectionList.getSelectedValue();
        boolean ok = (s != null);

        computeBtn.setEnabled(ok);
        exportBtn.setEnabled(ok);

        if (s == null) {
            infoArea.setText("");
            return;
        }

        infoArea.setText(
                "Section ID: " + s.sectionId +
                        "\nCourse Code: " + s.courseCode +
                        "\nTitle: " + s.title +
                        "\nInstructor: " + s.instructorName
        );
    }

    private void computeGrades() {
        CourseSectionInfo s = sectionList.getSelectedValue();
        if (s == null) return;

        computeBtn.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() {
                return InstructorController.computeFinalGrade(s.sectionId);
            }

            @Override protected void done() {
                setCursor(Cursor.getDefaultCursor());
                computeBtn.setEnabled(true);

                try {
                    boolean ok = get();
                    String msg = InstructorController.getCourseGradeLastError();
                    if (ok) info(msg == null || msg.isEmpty() ? "Final grades computed successfully." : msg);
                    else warn(msg == null ? "Failed to compute grades." : msg);
                } catch (Exception e) {
                    warn("Error: " + e.getMessage());
                }
            }
        }.execute();
    }

    private void exportCsv() {
        CourseSectionInfo s = sectionList.getSelectedValue();
        if (s == null) return;

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("section_" + s.sectionId + "_grades.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File out = fc.getSelectedFile();
        exportBtn.setEnabled(false);

        new SwingWorker<Boolean, Void>() {
            Exception ex;

            @Override protected Boolean doInBackground() {
                try {
                    boolean ok = InstructorController.exportGradesCsvForSection(s.sectionId, out);
                    if (!ok) {
                        ex = new Exception(InstructorController.getCourseGradeLastError());
                        return false;
                    }
                    return true;
                } catch (Exception e) {
                    ex = e;
                    return false;
                }
            }

            @Override protected void done() {
                exportBtn.setEnabled(true);
                try {
                    if (get()) info("CSV exported:\n" + out.getAbsolutePath());
                    else warn(ex != null ? ex.getMessage() : "CSV export failed.");
                } catch (Exception e) {
                    warn("Export error: " + e.getMessage());
                }
            }
        }.execute();
    }

    /* ============================================================
     *                      UI HELPERS (STYLING)
     * ============================================================ */

    private JPanel createGlassPanel(String title, JComponent body) {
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

        panel.add(body, BorderLayout.CENTER);
        return panel;
    }


    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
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

    private void styleList(JList<?> l) {
        l.setFont(new Font("Poppins", Font.PLAIN, 14));
        l.setFixedCellHeight(40);
        l.setOpaque(false);
        l.setBackground(new Color(0,0,0,0));
        l.setForeground(textColor);
        l.setSelectionBackground(accentColor.darker());
        l.setSelectionForeground(textColor);

        l.setCellRenderer((list, value, index, isSel, hasFocus) -> {
            JLabel lbl = new JLabel(value == null ? "" : value.toString());
            lbl.setOpaque(false);
            lbl.setFont(l.getFont());
            lbl.setBorder(new EmptyBorder(5, 10, 5, 10));
            lbl.setForeground(textColor);
            if (isSel) {
                lbl.setOpaque(true);
                lbl.setBackground(accentColor.darker());
            }
            return lbl;
        });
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

    private void warn(String m) { JOptionPane.showMessageDialog(this, m, "Warning", JOptionPane.WARNING_MESSAGE); }
    private void info(String m) { JOptionPane.showMessageDialog(this, m, "Info", JOptionPane.INFORMATION_MESSAGE); }
}
