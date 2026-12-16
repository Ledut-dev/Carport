package app.exceptions;

public class AdminLoginException extends Exception {
    public AdminLoginException(String userMessage)
    {
        super(userMessage);
    }
}
