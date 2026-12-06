package edu.univ.erp.ui.student;

import edu.univ.erp.controller.StudentController;

import javax.swing.*;
import java.awt.*;

public class SGPAViewDialogueBox extends JDialog {
    private final int studentId;

    public SGPAViewDialogueBox(Frame owner, int studentId) {
        super(owner, "Your SGPA", true);
        this.studentId = studentId;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(8,8));
        setSize(360,160);
        setLocationRelativeTo(getOwner());
        JLabel msg = new JLabel("Computing SGPA...", SwingConstants.CENTER);
        msg.setFont(msg.getFont().deriveFont(Font.BOLD, 18f));
        add(msg, BorderLayout.CENTER);

        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());
        foot.add(close);
        add(foot, BorderLayout.SOUTH);

        // compute SGPA in background
        new SwingWorker<Double,Void>() {
            Exception err;
            @Override protected Double doInBackground() {
                try {
                    return StudentController.computeSGPA(studentId);
                } catch (Exception e) { err = e; return null; }
            }
            @Override protected void done() {
                if (err != null) {
                    msg.setText("Error computing SGPA");
                    JOptionPane.showMessageDialog(SGPAViewDialogueBox.this, "Error: " + err.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                try {
                    Double sgpa = get();
                    if (sgpa == null) {
                        String be = StudentController.getLastBackendError();
                        msg.setText(be != null ? be : "SGPA not available");
                    } else {
                        msg.setText("Your SGPA: " + String.format("%.2f", sgpa));
                    }
                } catch (Exception ex) {
                    msg.setText("Error");
                }
            }
        }.execute();
    }
}
