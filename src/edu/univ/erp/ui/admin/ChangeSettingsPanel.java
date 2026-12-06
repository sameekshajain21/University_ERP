package edu.univ.erp.ui.admin;

import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class ChangeSettingsPanel extends JPanel {

    // Consistent Color Palette
    private final Color textColor = Color.WHITE;
    private final Color listItemColor = new Color(255, 255, 255, 30);
    private final Color listHoverColor = new Color(255, 255, 255, 50);
    private final Color borderColor = new Color(255, 255, 255, 50);

    public ChangeSettingsPanel(Frame owner, Integer adminId) {

        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(40, 40, 40, 40));


        /* ================= HEADER ================= */

        JLabel heading = new JLabel("MANAGE SETTINGS");
        heading.setFont(new Font("Poppins", Font.BOLD, 32));
        heading.setForeground(textColor);
        heading.setHorizontalAlignment(SwingConstants.CENTER);
        heading.setBorder(new EmptyBorder(0, 0, 30, 0));
        add(heading, BorderLayout.NORTH);


        /* ================= CENTER ================= */

        JPanel card = new JPanel(new MigLayout(
                "wrap 1, insets 0, gapy 20",
                "[grow,fill]"
        ));
        card.setOpaque(false);


        card.add(settingItem(
                "CHANGE CURRENT SEMESTER",
                "Update the university's current semester.",
                () -> new ChangeSemDialogueBox(this, adminId).setVisible(true)
        ));

        card.add(settingItem(
                "CHANGE ADD COURSE DEADLINE",
                "Modify the deadline for adding courses.",
                () -> new AddCourseDeadlineDialogueBox(this, adminId).setVisible(true)
        ));

        card.add(settingItem(
                "CHANGE DROP COURSE DEADLINE",
                "Modify the deadline for dropping courses.",
                () -> new DropCourseDeadlineDialogueBox(this, adminId).setVisible(true)
        ));

        card.add(settingItem(
                "TOGGLE MAINTENANCE",
                "Enable or disable maintenance mode.",
                () -> new MaintenanceToggleDialogueBox(this, adminId).setVisible(true)
        ));

        add(card, BorderLayout.CENTER);
    }

    /* ================= LIST ITEM (Frosted Glass) ================= */

    private JPanel settingItem(String title, String subtitle, Runnable onClick) {

        JPanel item = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 25, 25));
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 25, 25));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        item.setOpaque(false);
        item.setBackground(listItemColor);
        item.setBorder(new EmptyBorder(20, 25, 20, 25));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));


        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        titleLabel.setForeground(textColor);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(new Font("Poppins", Font.PLAIN, 14));
        subLabel.setForeground(textColor.brighter());

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(subLabel);

        JLabel arrow = new JLabel("→");
        arrow.setFont(new Font("Poppins", Font.BOLD, 28));
        arrow.setForeground(textColor);

        item.add(textPanel, BorderLayout.CENTER);
        item.add(arrow, BorderLayout.EAST);

        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                item.setBackground(listHoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                item.setBackground(listItemColor);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                onClick.run();
            }
        });

        return item;
    }
}
