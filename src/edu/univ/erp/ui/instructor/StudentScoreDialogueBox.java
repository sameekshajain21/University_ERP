package edu.univ.erp.ui.instructor;

import edu.univ.erp.model.Student;
import edu.univ.erp.controller.InstructorController;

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

public class StudentScoreDialogueBox extends JPanel {

    private final int instructorId;
    private final int sectionId;
    private final Student student;
    private final Runnable onBack;

    private final ScoreTableModel model = new ScoreTableModel();
    private final JTable table = new JTable(model);

    // Consistent Color Palette
    private final Color accentColor = new Color(0, 150, 255);
    private final Color textColor = Color.WHITE;
    private final Color tableHeaderColor = new Color(255, 255, 255, 50);
    private final Color tableStripeColor = new Color(255, 255, 255, 20);
    private final Color borderColor = new Color(255, 255, 255, 50);

    public StudentScoreDialogueBox(
            int instructorId,
            int sectionId,
            Student student,
            Runnable onBack
    ) {
        this.instructorId = instructorId;
        this.sectionId = sectionId;
        this.student = student;
        this.onBack = onBack;

        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(40, 40, 40, 40));

        initUI();
        loadComponentsAndScores();
    }

    /* ========================== UI ========================== */

    private void initUI() {

        /* -------- Main glass card -------- */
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

        /* -------- Header -------- */
        JLabel title = new JLabel("ENTER SCORES");
        title.setFont(new Font("Poppins", Font.BOLD, 32));
        title.setForeground(textColor);

        JLabel subtitle = new JLabel(student.studentId + " — " + student.name);
        subtitle.setFont(new Font("Poppins", Font.PLAIN, 18));
        subtitle.setForeground(textColor.brighter());

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);

        card.add(header, BorderLayout.NORTH);

        /* -------- Table -------- */
        styleTable(table);

        JScrollPane sp = new JScrollPane(table);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(BorderFactory.createLineBorder(borderColor));

        card.add(sp, BorderLayout.CENTER);

        /* -------- Footer -------- */
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        footer.setOpaque(false);

        JButton backBtn = new JButton("Back");
        JButton saveBtn = new JButton("Save");

        styleButton(backBtn, new Color(255, 255, 255, 50), new Color(255, 255, 255, 75));
        styleButton(saveBtn, accentColor, accentColor.brighter());

        backBtn.addActionListener(e -> onBack.run());
        saveBtn.addActionListener(e -> onSave());

        footer.add(backBtn);
        footer.add(saveBtn);

        card.add(footer, BorderLayout.SOUTH);
    }

    /* ========================== DATA ========================== */

    private void loadComponentsAndScores() {
        SwingWorker<Void, Void> w = new SwingWorker<>() {

            List<edu.univ.erp.model.Component> comps;
            Map<Long, Double> scores;

            @Override
            protected Void doInBackground() {
                comps = InstructorController.getComponentsForSection(sectionId);
                scores = InstructorController.getScoresForEnrollment(student.enrollmentId);
                return null;
            }

            @Override
            protected void done() {
                model.setData(comps, scores);
            }
        };
        w.execute();
    }

    private void onSave() {
        Map<Long, Double> toSave = new LinkedHashMap<>();

        for (ScoreRow r : model.rows) {
            if (r.edited) {
                if (r.score < 0) {
                    warn("Score for " + r.name + " must be ≥ 0");
                    return;
                }
                if (r.score > r.weight) {
                    warn("Score for " + r.name + " cannot exceed " + r.weight);
                    return;
                }
                toSave.put(r.componentId, r.score);
            }
        }

        if (toSave.isEmpty()) {
            info("No changes to save.");
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        SwingWorker<Boolean, Void> w = new SwingWorker<>() {
            String err;

            @Override
            protected Boolean doInBackground() {
                for (var e : toSave.entrySet()) {
                    boolean ok = InstructorController.upsertScore(student.enrollmentId, e.getKey(), e.getValue());
                    if (!ok) {
                        err = InstructorController.getScoreLastError();
                        return false;
                    }
                }
                return true;
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try {
                    if (get()) info("Scores saved successfully.");
                    else warn("Failed: " + err);
                } catch (Exception ex) {
                    warn("Error: " + ex.getMessage());
                }
            }
        };
        w.execute();
    }

    /* ========================== TABLE MODEL ========================== */

    private static class ScoreRow {
        final long componentId;
        final String name;
        final double weight;
        double score;
        boolean edited;

        ScoreRow(long componentId, String name, double weight, double score) {
            this.componentId = componentId; this.name = name; this.weight = weight; this.score = score;
        }
    }

    private static class ScoreTableModel extends AbstractTableModel {

        private final String[] cols = {"Component", "Weight", "Score"};
        List<ScoreRow> rows = new ArrayList<>();

        void setData(List<edu.univ.erp.model.Component> comps, Map<Long, Double> scores) {
            rows.clear();
            if (comps != null) {
                for (edu.univ.erp.model.Component c : comps) {
                    double s = scores != null && scores.containsKey(c.componentId) ? scores.get(c.componentId) : 0.0;
                    rows.add(new ScoreRow(c.componentId, c.name, c.weight, s));
                }
            }
            fireTableDataChanged();
        }

        public int getRowCount() { return rows.size(); }
        public int getColumnCount() { return cols.length; }
        public String getColumnName(int c) { return cols[c]; }
        public Class<?> getColumnClass(int c) { return c == 0 ? String.class : Double.class; }
        public boolean isCellEditable(int r, int c) { return c == 2; }

        public Object getValueAt(int r, int c) {
            ScoreRow row = rows.get(r);
            return switch (c) {
                case 0 -> row.name;
                case 1 -> row.weight;
                case 2 -> row.score;
                default -> "";
            };
        }

        public void setValueAt(Object v, int r, int c) {
            if (c != 2) return;
            try {
                double val = Double.parseDouble(v.toString());
                rows.get(r).score = val;
                rows.get(r).edited = true;
                fireTableCellUpdated(r, c);
            } catch (Exception ignored) {}
        }
    }

    /* ========================== STYLING ========================== */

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

    private void warn(String m) { JOptionPane.showMessageDialog(this, m, "Warning", JOptionPane.WARNING_MESSAGE); }
    private void info(String m) { JOptionPane.showMessageDialog(this, m, "Info", JOptionPane.INFORMATION_MESSAGE); }
}
