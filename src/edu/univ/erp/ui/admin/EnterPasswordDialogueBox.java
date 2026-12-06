package edu.univ.erp.ui.admin;

import javax.swing.*;
import java.awt.*;

public class EnterPasswordDialogueBox extends JDialog {
    private final JPasswordField pass = new JPasswordField(20);
    private String password = null;

    public EnterPasswordDialogueBox(Window owner) {
        super(owner, "Enter Password", ModalityType.APPLICATION_MODAL);
        initUI();
        pack();
        setLocationRelativeTo(owner);
    }

    private void initUI() {
        setLayout(new BorderLayout(8,8));
        JPanel center = new JPanel(new FlowLayout(FlowLayout.LEFT));
        center.add(new JLabel("Enter admin password:"));
        center.add(pass);
        add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton ok = new JButton("OK");
        JButton cancel = new JButton("Cancel");
        bottom.add(ok);
        bottom.add(cancel);
        add(bottom, BorderLayout.SOUTH);

        ok.addActionListener(e -> {
            password = new String(pass.getPassword());
            dispose();
        });
        cancel.addActionListener(e -> {password = null; dispose(); });

        pass.addActionListener(e -> {password = new String(pass.getPassword()); dispose(); } );
    }

    public String getPassword(){
        return password;
    }
}

