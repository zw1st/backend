package ru.ulstu.is.server.error;

public class PasswordConfirmationException extends RuntimeException {
    public PasswordConfirmationException() {
        super("Password and password confirmation are not equals");
    }
}
