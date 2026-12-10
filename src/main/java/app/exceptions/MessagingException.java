package app.exceptions;

public class MessagingException extends RuntimeException {

    public MessagingException(String userMessage) {
        super(userMessage);
    }

}
