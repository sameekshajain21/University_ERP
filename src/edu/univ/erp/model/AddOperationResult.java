package edu.univ.erp.model;

// Used in the middle to return message to the UI if a particular operation was successful or not

public class AddOperationResult {
    private final boolean success;
    private final String message;
    private final int createdId;

    public AddOperationResult(boolean success, String message, int createdId) {
        this.success = success;
        this.message = message == null ? "" : message;
        this.createdId = createdId;
    }
    public AddOperationResult(boolean success, String message) { this(success, message, -1); }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public int getCreatedId() { return createdId; }

    @Override public String toString() {
        return "OperationResult {staus: " + success + ", message: '" + message + "', createdId: " + createdId + "}";
    }
}
