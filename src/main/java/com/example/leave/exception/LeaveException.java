package main.java.com.example.leave.exception;

public class LeaveException extends Exception {
    public LeaveException(String message) {
        super(message);
    }

    public LeaveException(String message, Throwable cause) {
        super(message, cause);
    }
}
