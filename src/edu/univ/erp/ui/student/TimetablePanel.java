package edu.univ.erp.ui.student;

import edu.univ.erp.controller.StudentController;
import edu.univ.erp.model.ClassTiming;
import edu.univ.erp.ui.common.UITheme;
import edu.univ.erp.ui.common.UITheme.Palette;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ExecutionException;

public class TimetablePanel extends JPanel {

    private final int studentUserId;
    private final LocalTime dayStart = LocalTime.of(9, 0);
    private final LocalTime dayEnd = LocalTime.of(17, 0);
    private final int slotMinutes = 30;
    private final List<LocalTime> slotStarts;
    private final int LEFT_LABEL_WIDTH = 110;
    private final int SLOT_WIDTH = 70;
    private final int ROW_HEIGHT = 70;
    private final JLayeredPane gridPane = new JLayeredPane();
    private final JPanel headerPanel = new JPanel(null);
    private static final List<String> DAYS = List.of("Monday", "Tuesday", "Wednesday", "Thursday", "Friday");
    private final Palette palette = UITheme.palette();
    private final Color textColor = palette.textPrimary;
    private final Color borderColor = palette.cardBorder;

    public TimetablePanel(int studentUserId) {
        this.studentUserId = studentUserId;
        this.slotStarts = computeSlots(dayStart, dayEnd, slotMinutes);
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 24, 24, 24));
        initUI();
        loadTimetable();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(palette.cardBg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 22, 22));
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 22, 22));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(20, 20, 20, 20));
        add(root, BorderLayout.CENTER);

        JLabel title = new JLabel("Timetable", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(textColor);
        title.setBorder(new EmptyBorder(0, 0, 12, 0));
        root.add(title, BorderLayout.NORTH);

        headerPanel.setPreferredSize(new Dimension(LEFT_LABEL_WIDTH + slotStarts.size() * SLOT_WIDTH, 36));
        headerPanel.setOpaque(false);
        for (int i = 0; i < slotStarts.size(); i++) {
            JLabel l = new JLabel(slotStarts.get(i).toString(), SwingConstants.CENTER);
            l.setFont(new Font("Segoe UI", Font.BOLD, 12));
            l.setForeground(textColor);
            l.setBounds(LEFT_LABEL_WIDTH + i * SLOT_WIDTH, 0, SLOT_WIDTH, 36);
            headerPanel.add(l);
        }

        gridPane.setOpaque(false);
        drawGridBase();

        JScrollPane sc = new JScrollPane(gridPane);
        sc.setOpaque(false);
        sc.getViewport().setOpaque(false);
        sc.setBorder(null);
        sc.getVerticalScrollBar().setUnitIncrement(16);
        sc.getHorizontalScrollBar().setUnitIncrement(16);

        JPanel timetableContainer = new JPanel(new BorderLayout());
        timetableContainer.setOpaque(false);
        timetableContainer.add(headerPanel, BorderLayout.NORTH);
        timetableContainer.add(sc, BorderLayout.CENTER);

        root.add(timetableContainer, BorderLayout.CENTER);
    }

    private void drawGridBase() {
        gridPane.removeAll();
        int totalW = LEFT_LABEL_WIDTH + slotStarts.size() * SLOT_WIDTH;
        int totalH = ROW_HEIGHT * DAYS.size();
        gridPane.setPreferredSize(new Dimension(totalW, totalH));

        for (int r = 0; r < DAYS.size(); r++) {
            int y = r * ROW_HEIGHT;
            JLabel dayLabel = new JLabel(DAYS.get(r), SwingConstants.CENTER);
            dayLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            dayLabel.setForeground(textColor);
            dayLabel.setBounds(0, y, LEFT_LABEL_WIDTH, ROW_HEIGHT);
            gridPane.add(dayLabel, Integer.valueOf(0));

            for (int c = 0; c < slotStarts.size(); c++) {
                JPanel cell = new JPanel();
                cell.setOpaque(false);
                cell.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, borderColor));
                cell.setBounds(LEFT_LABEL_WIDTH + c * SLOT_WIDTH, y, SLOT_WIDTH, ROW_HEIGHT);
                gridPane.add(cell, Integer.valueOf(1));
            }
        }
        gridPane.revalidate();
        gridPane.repaint();
    }

    private void loadTimetable() {
        new SwingWorker<List<ClassTiming>, Void>() {
            @Override
            protected List<ClassTiming> doInBackground() throws Exception {
                return StudentController.getTimingsForStudentM(studentUserId);
            }

            @Override
            protected void done() {
                try {
                    renderTimings(get());
                } catch (InterruptedException | ExecutionException e) {
                    JOptionPane.showMessageDialog(TimetablePanel.this, "Failed to load timetable: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void renderTimings(List<ClassTiming> timings) {
        drawGridBase();
        Map<String, List<ClassTiming>> byDay = new HashMap<>();
        timings.forEach(t -> byDay.computeIfAbsent(t.day, k -> new ArrayList<>()).add(t));

        Map<String, Color> courseColor = new HashMap<>();
        Random rnd = new Random(studentUserId);

        for (int r = 0; r < DAYS.size(); r++) {
            String day = DAYS.get(r);
            for (ClassTiming st : byDay.getOrDefault(day, List.of())) {
                int start = slotIndexFor(st.start);
                int end = slotIndexForExclusive(st.end);
                if (start < 0 || end <= start) continue;

                int x = LEFT_LABEL_WIDTH + start * SLOT_WIDTH + 4;
                int y = r * ROW_HEIGHT + 6;
                int w = (end - start) * SLOT_WIDTH - 8;
                int h = ROW_HEIGHT - 12;

                Color base = courseColor.computeIfAbsent(st.courseCode, k -> Color.getHSBColor(rnd.nextFloat(), 0.65f, 0.9f));

                JPanel block = new JPanel(new BorderLayout()) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setPaint(new GradientPaint(0, 0, base.brighter(), 0, getHeight(), base));
                        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                        g2.setColor(base.darker());
                        g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));
                        g2.dispose();
                        super.paintComponent(g);
                    }
                };
                block.setOpaque(false);
                block.setBounds(x, y, w, h);

                JLabel txt = new JLabel(
                        "<html><div style='text-align: center; padding: 3px;'><b>" + st.courseCode + "</b><br/>" +
                                st.room + " • " + st.classType + "</div></html>",
                        SwingConstants.CENTER
                );
                txt.setForeground(Color.BLACK);
                txt.setFont(new Font("Segoe UI", Font.BOLD, 12));
                block.add(txt, BorderLayout.CENTER);
                gridPane.add(block, Integer.valueOf(10));
            }
        }
        gridPane.revalidate();
        gridPane.repaint();
    }

    private int slotIndexFor(LocalTime t) {
        for (int i = 0; i < slotStarts.size(); i++) {
            LocalTime s = slotStarts.get(i);
            LocalTime next = (i + 1 < slotStarts.size()) ? slotStarts.get(i + 1) : dayEnd;
            if (!t.isBefore(s) && t.isBefore(next)) return i;
        }
        return -1;
    }

    private int slotIndexForExclusive(LocalTime t) {
        for (int i = 0; i < slotStarts.size(); i++) {
            if (!slotStarts.get(i).isBefore(t)) return i;
        }
        return slotStarts.size();
    }

    private static List<LocalTime> computeSlots(LocalTime start, LocalTime end, int minutes) {
        List<LocalTime> out = new ArrayList<>();
        for (LocalTime t = start; !t.isAfter(end.minusMinutes(1)); t = t.plusMinutes(minutes)) {
            out.add(t);
        }
        return out;
    }
}
