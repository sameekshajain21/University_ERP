package edu.univ.erp.controller;

/*
The login function returns the datatype AuthResult.
It is called by the frontend.
It calls IdentifyUser and checks if the selected role is matches the role that the username actually has.
It also verifies makes sure that the username and password is valid using LoginVerification and PasswordHashing.
The AuthResult gives the basic info like role, userId etc. to the frontend
*/

import edu.univ.erp.security.LoginVerification;
import edu.univ.erp.security.IdentifyUser;
import edu.univ.erp.security.IdentifyUser.*;
import edu.univ.erp.security.VerifyAdmin;
import edu.univ.erp.security.VerifyAdmin.*;
import edu.univ.erp.model.AddOperationResult;
import edu.univ.erp.model.AuthResult;

public class AuthController {
    public static AuthResult login(String selectedRole, String username, String password) {
        if (username == null || username.trim().isEmpty())
            return new AuthResult(false, "Username cannot be empty");

        if (password == null || password.isEmpty())
            return new AuthResult(false, "Password cannot be empty");

        try {
            LoginVerification.UserAuthInfo info = IdentifyUser.getAuthInfo(username);

            if (info == null) {
                return new AuthResult(false, "Unknown username");
            }

            if (!"ACTIVE".equalsIgnoreCase(info.status)) {
                return new AuthResult(false, "Account is " + info.status);
            }

            // Verify entered password against stored hash
            boolean ok = LoginVerification.verifyCredentials(username, password);
            if (!ok) {
                return new AuthResult(false, "Incorrect Password");
            }

            // Validate role selection
            String actualRole = IdentifyUser.getRoleForUsername(username);
            String currSelectedRole = selectedRole == null ? "" : selectedRole.trim().toUpperCase();
            String currActualRole = actualRole.trim().toUpperCase();

            if (!currActualRole.equals(currSelectedRole)) {
                return new AuthResult(false,
                        "Role mismatch. You chose '" + selectedRole +
                                "' but this username is '" + actualRole + "'");
            }

            // Update last login time
            IdentifyUser.updateLastLogin(username);

            // Successful login
            return new AuthResult(true, "Login successful", actualRole, info.userId);

        } catch (Exception ex) {
            return new AuthResult(false, "Login failed: " + ex.getMessage());
        }
    }
}
