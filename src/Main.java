import java.sql.SQLException;

import edu.univ.erp.ui.login.RoleSelectionPage;

import javax.swing.*;

public class Main {
    public static void main(String[] args) throws SQLException {
        SwingUtilities.invokeLater(() -> new RoleSelectionPage().setVisible(true));
    }
}
