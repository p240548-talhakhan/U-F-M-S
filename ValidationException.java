package service;

/** Thrown by the services when an input or a business rule is not satisfied. The GUI shows its message. */
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
