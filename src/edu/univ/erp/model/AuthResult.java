package edu.univ.erp.model;

// Stores the result and message during the login process
public class AuthResult {
    private boolean success;
    private String message;
    private String role;
    private int userId;

    public AuthResult(boolean success, String message) {
        this(success, message, null, -1);
    }

    public AuthResult(boolean success, String message, String role, int userId) {
        this.success = success;
        this.message = message;
        this.role = role;
        this.userId = userId;
    }

    public boolean isSuccess(){
        return success;
    }

    public String getMessage(){
        return message;
    }

    public String getRole(){
        return role;
    }

    public int getUserId(){
        return userId;
    }
}

