package edu.univ.erp.ui.student;

import edu.univ.erp.service.student.StudentGetTranscript;
import edu.univ.erp.model.TranscriptEntry;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.util.List;

public class TranscriptPanel extends JPanel {

    private final int studentId;
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> list = new JList<>(listModel);

    // Consistent Color Palette
    private final Color accentColor = new Color(0, 150, 255);
    private final Color textColor = Color.WHITE;
    private final Color borderColor = new Color(255, 255, 255, 50);


    public TranscriptPanel(int studentId) {
        this.studentId = studentId;
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(40, 40, 40, 40));
        initUI();
        loadData();
    }

    private void initUI() {

        /* ===== ROOT WRAPPER (Frosted Glass) ===== */
        JPanel root = new JPanel(new BorderLayout(20, 20)) {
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
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(30, 30, 30, 30));
        add(root, BorderLayout.CENTER);

        /* ===== HEADER ===== */
        JLabel title = new JLabel("TRANSCRIPT", SwingConstants.CENTER);
        title.setFont(new Font("Poppins", Font.BOLD, 32));
        title.setForeground(textColor);
        root.add(title, BorderLayout.NORTH);

        /* ===== LIST ===== */
        list.setFont(new Font("Monospaced", Font.PLAIN, 14));
        list.setOpaque(false);
        list.setBackground(new Color(0,0,0,0));
        list.setForeground(textColor);
        list.setSelectionBackground(accentColor.darker());
        list.setSelectionForeground(textColor);
        list.setBorder(new EmptyBorder(10, 10, 10, 10));


        JScrollPane scroll = new JScrollPane(list);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createLineBorder(borderColor));
        root.add(scroll, BorderLayout.CENTER);

        /* ===== BOTTOM BUTTONS ===== */
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(20, 0, 0, 0));


        JButton btnRefresh = createButton("REFRESH", accentColor, accentColor.brighter());
        JButton btnCsv = createButton("EXPORT CSV", new Color(255, 255, 255, 50), new Color(255, 255, 255, 75));
        JButton btnPdf = createButton("EXPORT PDF", new Color(255, 255, 255, 50), new Color(255, 255, 255, 75));


        btnRefresh.addActionListener(e -> loadData());
        btnCsv.addActionListener(e -> exportCsv());
        btnPdf.addActionListener(e -> exportPdf());

        bottom.add(btnRefresh);
        bottom.add(btnCsv);
        bottom.add(btnPdf);

        root.add(bottom, BorderLayout.SOUTH);
    }

    private JButton createButton(String text, Color bgColor, Color hoverColor) {
        JButton b = new JButton(text);
        b.setFont(new Font("Poppins", Font.BOLD, 14));
        b.setBackground(bgColor);
        b.setForeground(textColor);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(12, 28, 12, 28));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addHoverEffect(b, bgColor, hoverColor);
        return b;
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


    /* ===== DATA ===== */
    private void loadData() {
        listModel.clear();
        try {
            List<TranscriptEntry> rows =
                    StudentGetTranscript.getCompletedCoursesForStudent(studentId);

            if (rows.isEmpty()) {
                listModel.addElement("No completed courses found.");
                return;
            }

            int totalCredits = 0;

            listModel.addElement(String.format("%-10s | %-40s | %-10s | %-7s | %-7s",
                    "CODE", "TITLE", "MARKS", "GRADE", "CREDITS"));
            listModel.addElement("-".repeat(90));


            for (TranscriptEntry r : rows) {
                listModel.addElement(
                        String.format("%-10s | %-40s | %-10.2f | %-7s | %-7d",
                                r.courseCode,
                                r.courseTitle == null ? "-" : r.courseTitle,
                                r.finalMarks,
                                r.finalGrade,
                                r.credits)
                );
                totalCredits += r.credits;
            }

            listModel.addElement(" ".repeat(90));
            listModel.addElement("-".repeat(90));
            listModel.addElement("TOTAL COMPLETED COURSES: " + rows.size());
            listModel.addElement("TOTAL CREDITS EARNED: " + totalCredits);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to load transcript: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void exportCsv() {
        try {
            List<TranscriptEntry> rows =
                    StudentGetTranscript.getCompletedCoursesForStudent(studentId);

            if (rows.isEmpty()) {
                JOptionPane.showMessageDialog(this, "NO COMPLETED COURSES TO EXPORT");
                return;
            }

            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("transcript_" + studentId + ".csv"));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

            StudentGetTranscript.exportCsv(rows, fc.getSelectedFile());
            JOptionPane.showMessageDialog(this, "CSV EXPORTED SUCCESSFULLY");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "EXPORT FAILED: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportPdf() {
        try {
            List<TranscriptEntry> rows =
                    StudentGetTranscript.getCompletedCoursesForStudent(studentId);

            if (rows.isEmpty()) {
                JOptionPane.showMessageDialog(this, "NO COMPLETED COURSES TO EXPORT");
                return;
            }

            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("transcript_" + studentId + ".pdf"));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

            StudentGetTranscript.exportPdf(rows, fc.getSelectedFile(), studentId);
            JOptionPane.showMessageDialog(this, "PDF EXPORTED SUCCESSFULLY");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "EXPORT FAILED: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
