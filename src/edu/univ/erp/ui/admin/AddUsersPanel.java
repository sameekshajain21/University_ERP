package edu.univ.erp.ui.admin;

import edu.univ.erp.ui.common.UITheme;
import edu.univ.erp.ui.common.UITheme.Palette;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class AddUsersPanel extends JPanel {

    private final int adminId;
    private final Palette palette = UITheme.palette();

    public AddUsersPanel(Frame owner, Integer adminId) {
        this.adminId = adminId;
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(32, 32, 32, 32));
        initUI();
    }

    private void initUI() {
        JLabel heading = new JLabel("Add Users", SwingConstants.CENTER);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 30));
        heading.setForeground(palette.textPrimary);
        heading.setBorder(new EmptyBorder(0, 0, 24, 0));
        add(heading, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        add(content, BorderLayout.CENTER);

        content.add(listItem("Add Students", "Create a new student account", this::openAddStudents));
        content.add(Box.createVerticalStrut(16));
        content.add(listItem("Add Instructors", "Create a new instructor account", this::openAddInstructors));
        content.add(Box.createVerticalStrut(16));
        content.add(listItem("Add Admin", "Create a new admin account", this::openAddAdmin));
    }

    private JPanel listItem(String title, String subtitle, Runnable action) {
        JPanel row = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 18, 18));
                g2.setColor(palette.cardBorder);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 18, 18));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        row.setOpaque(false);
        row.setBackground(palette.cardBg);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        row.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(palette.textPrimary);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subLabel.setForeground(palette.textMuted);

        JPanel textWrap = new JPanel();
        textWrap.setOpaque(false);
        textWrap.setLayout(new BoxLayout(textWrap, BoxLayout.Y_AXIS));
        textWrap.add(titleLabel);
        textWrap.add(Box.createVerticalStrut(4));
        textWrap.add(subLabel);

        JLabel arrow = new JLabel(">");
        arrow.setFont(new Font("Segoe UI", Font.BOLD, 22));
        arrow.setForeground(palette.textPrimary);

        row.add(textWrap, BorderLayout.WEST);
        row.add(arrow, BorderLayout.EAST);

        row.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                row.setBackground(palette.cardBorder);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                row.setBackground(palette.cardBg);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }
        });
        return row;
    }

    private void openAddStudents() {
        new AddStudentDialougeBox(this, adminId).setVisible(true);
    }

    private void openAddInstructors() {
        new AddInstructorDialogueBox(this, adminId).setVisible(true);
    }

    private void openAddAdmin() {
        new AddAdminDialogueBox(this, adminId).setVisible(true);
    }
}
